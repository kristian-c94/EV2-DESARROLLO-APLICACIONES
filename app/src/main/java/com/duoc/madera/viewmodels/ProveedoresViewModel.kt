package com.duoc.madera.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.data.model.Proveedor
import com.duoc.madera.models.ProveedorErrores
import com.duoc.madera.models.ProveedorFormUiState
import com.duoc.madera.repository.ProveedorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel de proveedores: mismo patrón que MaderasViewModel, contra el microservicio proveedores-api
open class ProveedoresViewModel(
    private val repository: ProveedorRepository = ProveedorRepository()
) : ViewModel() {

    private val _proveedores = MutableStateFlow<List<Proveedor>>(emptyList())
    val proveedores: StateFlow<List<Proveedor>> = _proveedores.asStateFlow()

    // Formulario de agregar/editar: null = formulario cerrado
    private val _formulario = MutableStateFlow<ProveedorFormUiState?>(null)
    val formulario: StateFlow<ProveedorFormUiState?> = _formulario.asStateFlow()

    init {
        cargarProveedores()
    }

    // GET /api/proveedores
    fun cargarProveedores() {
        viewModelScope.launch {
            try {
                _proveedores.value = repository.listar()
            } catch (e: Exception) {
                println("Error al obtener proveedores: ${e.localizedMessage}")
            }
        }
    }

    fun abrirNuevo() {
        _formulario.value = ProveedorFormUiState()
    }

    fun abrirEdicion(proveedor: Proveedor) {
        _formulario.value = ProveedorFormUiState(
            id = proveedor.id,
            nombre = proveedor.nombre,
            ciudad = proveedor.ciudad,
            telefono = proveedor.telefono
        )
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    fun onNombreChange(valor: String) {
        _formulario.update { it?.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onCiudadChange(valor: String) {
        _formulario.update { it?.copy(ciudad = valor, errores = it.errores.copy(ciudad = null)) }
    }

    fun onTelefonoChange(valor: String) {
        _formulario.update { it?.copy(telefono = valor, errores = it.errores.copy(telefono = null)) }
    }

    // Validación del formulario: retorna true si no hay errores
    fun validarFormulario(): Boolean {
        val form = _formulario.value ?: return false
        val errores = ProveedorErrores(
            nombre = when {
                form.nombre.isBlank() -> "El nombre es obligatorio"
                form.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
                else -> null
            },
            ciudad = if (form.ciudad.isBlank()) "La ciudad es obligatoria" else null,
            telefono = if (form.telefono.isBlank()) "El teléfono es obligatorio" else null
        )
        _formulario.update { it?.copy(errores = errores) }
        return errores.nombre == null && errores.ciudad == null && errores.telefono == null
    }

    // POST si es nuevo, PUT si tiene id
    fun guardar() {
        if (!validarFormulario()) return
        val form = _formulario.value ?: return
        val proveedor = Proveedor(
            id = form.id,
            nombre = form.nombre.trim(),
            ciudad = form.ciudad.trim(),
            telefono = form.telefono.trim()
        )
        viewModelScope.launch {
            try {
                if (form.id == null) {
                    repository.crear(proveedor)
                } else {
                    repository.actualizar(form.id, proveedor)
                }
                _formulario.value = null
                _proveedores.value = repository.listar()
            } catch (e: Exception) {
                println("Error al guardar proveedor: ${e.localizedMessage}")
            }
        }
    }

    // DELETE /api/proveedores/{id}
    fun eliminar(proveedor: Proveedor) {
        val id = proveedor.id ?: return
        viewModelScope.launch {
            try {
                repository.eliminar(id)
                _proveedores.value = repository.listar()
            } catch (e: Exception) {
                println("Error al eliminar proveedor: ${e.localizedMessage}")
            }
        }
    }
}
