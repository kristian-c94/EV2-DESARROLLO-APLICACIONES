package com.duoc.madera.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.data.model.Madera
import com.duoc.madera.models.MaderaErrores
import com.duoc.madera.models.MaderaFormUiState
import com.duoc.madera.repository.MaderaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ViewModel del catálogo: obtiene las maderas del microservicio y permite
// crear, editar y eliminar (persistencia remota)
open class MaderasViewModel(
    private val repository: MaderaRepository = MaderaRepository()
) : ViewModel() {

    // Lista de maderas que viene de la base de datos del microservicio
    private val _maderas = MutableStateFlow<List<Madera>>(emptyList())
    val maderas: StateFlow<List<Madera>> = _maderas.asStateFlow()

    // Lista de cotización / favoritos
    private val _cotizacion = MutableStateFlow<List<Madera>>(emptyList())
    val cotizacion: StateFlow<List<Madera>> = _cotizacion.asStateFlow()

    fun agregarACotizacion(madera: Madera) {
        if (!_cotizacion.value.contains(madera)) {
            _cotizacion.update { it + madera }
        }
    }

    fun eliminarDeCotizacion(madera: Madera) {
        _cotizacion.update { it - madera }
    }

    // Estado de carga para mejorar la experiencia de usuario (UX)
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // Formulario de agregar/editar: null = formulario cerrado
    private val _formulario = MutableStateFlow<MaderaFormUiState?>(null)
    val formulario: StateFlow<MaderaFormUiState?> = _formulario.asStateFlow()

    init {
        cargarMaderas()
    }

    // GET /api/maderas
    fun cargarMaderas() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _maderas.value = repository.listar()
            } catch (e: Exception) {
                println("Error al obtener maderas: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }

    fun abrirNueva() {
        _formulario.value = MaderaFormUiState()
    }

    fun abrirEdicion(madera: Madera) {
        _formulario.value = MaderaFormUiState(
            id = madera.id,
            nombre = madera.nombre,
            tipo = madera.tipo,
            descripcion = madera.descripcion
        )
    }

    fun cerrarFormulario() {
        _formulario.value = null
    }

    // Cada cambio actualiza su campo y limpia su error
    fun onNombreChange(valor: String) {
        _formulario.update { it?.copy(nombre = valor, errores = it.errores.copy(nombre = null)) }
    }

    fun onTipoChange(valor: String) {
        _formulario.update { it?.copy(tipo = valor, errores = it.errores.copy(tipo = null)) }
    }

    fun onDescripcionChange(valor: String) {
        _formulario.update { it?.copy(descripcion = valor, errores = it.errores.copy(descripcion = null)) }
    }

    // Validación del formulario: retorna true si no hay errores
    fun validarFormulario(): Boolean {
        val form = _formulario.value ?: return false
        val errores = MaderaErrores(
            nombre = when {
                form.nombre.isBlank() -> "El nombre es obligatorio"
                form.nombre.trim().length < 3 -> "El nombre debe tener al menos 3 caracteres"
                else -> null
            },
            tipo = if (form.tipo.isBlank()) "El tipo es obligatorio" else null,
            descripcion = if (form.descripcion.isBlank()) "La descripción es obligatoria" else null
        )
        _formulario.update { it?.copy(errores = errores) }
        return errores.nombre == null && errores.tipo == null && errores.descripcion == null
    }

    // Manejo de errores para retroalimentación en la UI
    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    fun limpiarError() {
        _errorMessage.value = null
    }

    // POST si es nueva, PUT si tiene id
    fun guardar() {
        if (!validarFormulario()) return
        val form = _formulario.value ?: return
        val madera = Madera(
            id = form.id,
            nombre = form.nombre.trim(),
            tipo = form.tipo.trim(),
            descripcion = form.descripcion.trim()
        )
        viewModelScope.launch {
            _isLoading.value = true
            try {
                if (form.id == null) {
                    repository.crear(madera)
                } else {
                    repository.actualizar(form.id, madera)
                }
                _formulario.value = null
                _maderas.value = repository.listar()
            } catch (e: Exception) {
                _errorMessage.value = "No se pudo guardar. Verifica que el backend (maderas-api) esté encendido (${e.localizedMessage})"
            } finally {
                _isLoading.value = false
            }
        }
    }

    // DELETE /api/maderas/{id}
    fun eliminar(madera: Madera) {
        val id = madera.id ?: return
        viewModelScope.launch {
            try {
                repository.eliminar(id)
                _maderas.value = repository.listar()
            } catch (e: Exception) {
                println("Error al eliminar madera: ${e.localizedMessage}")
            }
        }
    }
}
