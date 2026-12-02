package com.duoc.madera.viewmodels

import android.graphics.Bitmap
import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.data.model.Usuario
import com.duoc.madera.models.Registro
import com.duoc.madera.models.RegistroErrores
import com.duoc.madera.models.RegistroUiState
import com.duoc.madera.repository.UserRepository
import com.duoc.madera.repository.UsuarioApiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class RegistroViewModel(
    private val usuarioApi: UsuarioApiRepository = UsuarioApiRepository()
) : ViewModel() {

    // Estado interno mutable
    private val _estado = MutableStateFlow(RegistroUiState())

    // Estado expuesto a la UI (solo lectura)
    val estado: StateFlow<RegistroUiState> = _estado.asStateFlow()

    // Cada función actualiza su campo y limpia el error correspondiente
    fun onNombreChanged(valor: String) {
        _estado.update { it.copy(nombre = valor, errores = it.errores.copy(nombre = null), errorGeneral = null) }
    }

    fun onApellidoChanged(valor: String) {
        _estado.update { it.copy(apellido = valor, errores = it.errores.copy(apellido = null), errorGeneral = null) }
    }

    fun onCorreoChanged(valor: String) {
        _estado.update { it.copy(correo = valor, errores = it.errores.copy(correo = null), errorGeneral = null) }
    }

    fun onUserChanged(valor: String) {
        _estado.update { it.copy(user = valor, errores = it.errores.copy(user = null), errorGeneral = null) }
    }

    fun onContraseniaChanged(valor: String) {
        _estado.update {
            it.copy(contrasenia = valor, errores = it.errores.copy(contrasenia = null), errorGeneral = null)
        }
    }

    fun onAceptaTerminosChanged(valor: Boolean) {
        _estado.update { it.copy(aceptaTerminos = valor, errores = it.errores.copy(terminos = null)) }
    }

    fun onFotoCapturada(imagen: Bitmap?) {
        // Si el usuario cancela la cámara llega null: se conserva la foto anterior (Guía 13)
        if (imagen != null) _estado.update { it.copy(foto = imagen) }
    }

    fun eliminarFoto() {
        _estado.update { it.copy(foto = null) }
    }

    // Validación global del formulario: retorna true si no hay errores
    private fun validarFormulario(): Boolean {
        val estadoActual = _estado.value
        val nombre = estadoActual.nombre.trim()
        val apellido = estadoActual.apellido.trim()
        val correo = estadoActual.correo.trim()
        val user = estadoActual.user.trim()
        val contrasenia = estadoActual.contrasenia.trim()

        val errores = RegistroErrores(
            nombre = when {
                nombre.isEmpty() -> "El nombre es obligatorio"
                nombre.length < 2 -> "El nombre debe tener al menos 2 caracteres"
                else -> null
            },
            apellido = when {
                apellido.isEmpty() -> "El apellido es obligatorio"
                apellido.length < 2 -> "El apellido debe tener al menos 2 caracteres"
                else -> null
            },
            correo = when {
                correo.isEmpty() -> "El correo electrónico es obligatorio"
                !Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                    "Formato de correo inválido (ej. usuario@dominio.com)"
                else -> null
            },
            user = when {
                user.isEmpty() -> "El nombre de usuario es obligatorio"
                user.contains(" ") -> "El usuario no debe contener espacios"
                user.length < 3 -> "El usuario debe tener al menos 3 caracteres"
                UserRepository.existeUsuario(user) -> "El usuario ya está registrado"
                else -> null
            },
            contrasenia = when {
                contrasenia.isEmpty() -> "La contraseña es obligatoria"
                contrasenia.length < 6 -> "La contraseña debe tener al menos 6 caracteres"
                else -> null
            },
            terminos = if (!estadoActual.aceptaTerminos) "Debes aceptar los términos y condiciones" else null
        )

        val hayErrores = listOfNotNull(
            errores.nombre,
            errores.apellido,
            errores.correo,
            errores.user,
            errores.contrasenia,
            errores.terminos
        ).isNotEmpty()

        _estado.update {
            it.copy(
                errores = errores,
                errorGeneral = if (hayErrores) "Por favor corrige los campos con errores" else null
            )
        }
        return !hayErrores
    }

    fun registrar(onSuccess: (Registro) -> Unit) {
        if (!validarFormulario()) return

        val estadoActual = _estado.value
        val nuevoRegistro = Registro(
            nombre = estadoActual.nombre.trim(),
            apellido = estadoActual.apellido.trim(),
            correo = estadoActual.correo.trim(),
            contrasenia = estadoActual.contrasenia.trim(),
            user = estadoActual.user.trim()
        )

        viewModelScope.launch {
            try {
                // 1. Se registra en el microservicio usuarios-api (POST /api/usuarios)
                val registrado = usuarioApi.registrar(
                    Usuario(
                        nombre = nuevoRegistro.nombre,
                        apellido = nuevoRegistro.apellido,
                        correo = nuevoRegistro.correo,
                        user = nuevoRegistro.user,
                        contrasenia = nuevoRegistro.contrasenia
                    )
                )
                if (!registrado) {
                    _estado.update {
                        it.copy(
                            errores = it.errores.copy(user = "El usuario ya existe"),
                            errorGeneral = "No se pudo completar el registro"
                        )
                    }
                    return@launch
                }
                // 2. Se guarda también en el teléfono (DataStore + foto), para la sesión y la foto de perfil
                UserRepository.agregarUsuario(nuevoRegistro, estadoActual.foto)
                onSuccess(nuevoRegistro)
            } catch (e: Exception) {
                _estado.update { it.copy(errorGeneral = "No se pudo conectar con el servidor de usuarios") }
            }
        }
    }
}
