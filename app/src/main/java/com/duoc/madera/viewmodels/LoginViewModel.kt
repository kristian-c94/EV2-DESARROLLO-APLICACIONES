package com.duoc.madera.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.models.Login
import com.duoc.madera.models.LoginErrores
import com.duoc.madera.models.LoginUiState
import com.duoc.madera.repository.UsuarioApiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LoginViewModel(
    private val usuarioApi: UsuarioApiRepository = UsuarioApiRepository()
) : ViewModel() {

    // Estado interno mutable
    private val _estado = MutableStateFlow(LoginUiState())

    // Estado expuesto a la UI (solo lectura)
    val estado: StateFlow<LoginUiState> = _estado.asStateFlow()

    // Actualiza el campo y limpia su error
    fun onUserChanged(valor: String) {
        _estado.update {
            it.copy(user = valor, errores = it.errores.copy(user = null), errorGeneral = null)
        }
    }

    fun onPasswordChanged(valor: String) {
        _estado.update {
            it.copy(password = valor, errores = it.errores.copy(password = null), errorGeneral = null)
        }
    }

    fun login(onSuccess: (Login) -> Unit) {
        val estadoActual = _estado.value
        val user = estadoActual.user.trim()
        val password = estadoActual.password.trim()

        val errores = LoginErrores(
            user = when {
                user.isEmpty() -> "El usuario no puede estar vacío"
                user.length < 3 -> "El usuario debe tener al menos 3 caracteres"
                else -> null
            },
            password = when {
                password.isEmpty() -> "La contraseña no puede estar vacía"
                password.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
                else -> null
            }
        )

        if (errores.user != null || errores.password != null) {
            _estado.update { it.copy(errores = errores, errorGeneral = "Por favor corrige los campos indicados") }
            return
        }

        // El usuario y la contraseña se verifican en el microservicio usuarios-api
        // (POST /api/usuarios/login): 200 = correcto, 401 = incorrecto
        viewModelScope.launch {
            try {
                if (usuarioApi.login(user, password)) {
                    _estado.update { it.copy(errores = LoginErrores(), errorGeneral = null) }
                    onSuccess(Login(user = user, password = password))
                } else {
                    _estado.update {
                        it.copy(
                            errores = LoginErrores(password = "Usuario o contraseña incorrectos"),
                            errorGeneral = "Usuario o contraseña incorrectos"
                        )
                    }
                }
            } catch (e: Exception) {
                _estado.update { it.copy(errorGeneral = "No se pudo conectar con el servidor de usuarios") }
            }
        }
    }
}
