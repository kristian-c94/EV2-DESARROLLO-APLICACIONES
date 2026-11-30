package com.duoc.madera.viewmodels

import android.app.Application
import android.graphics.Bitmap
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.navigation.Screen
import com.duoc.madera.repository.UserRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ViewModel compartido por todas las pantallas (Guía 11) que maneja la sesión
// guardada en DataStore. Extiende AndroidViewModel porque necesita el contexto (Guía 12).
class SesionViewModel(application: Application) : AndroidViewModel(application) {

    // Pantalla inicial: null mientras se cargan los datos (se muestra el loader)
    private val _destinoInicial = MutableStateFlow<Screen?>(null)
    val destinoInicial: StateFlow<Screen?> = _destinoInicial.asStateFlow()

    private val _usuarioSesion = MutableStateFlow<String?>(null)
    val usuarioSesion: StateFlow<String?> = _usuarioSesion.asStateFlow()

    private val _fotoSesion = MutableStateFlow<Bitmap?>(null)
    val fotoSesion: StateFlow<Bitmap?> = _fotoSesion.asStateFlow()

    // Mensaje que el registro deja para mostrarlo en el login
    private val _mensajeExito = MutableStateFlow<String?>(null)
    val mensajeExito: StateFlow<String?> = _mensajeExito.asStateFlow()

    init {
        UserRepository.init(application)
        cargarDatos()
    }

    private fun cargarDatos() {
        viewModelScope.launch {
            // Simula una carga para mostrar el CircularProgressIndicator (Guía 12)
            delay(1000)
            UserRepository.cargarUsuarios()

            // Si quedó una sesión abierta, se entra directo al catálogo
            val usuarioGuardado = UserRepository.obtenerUsuarioSesion()
            if (usuarioGuardado != null && UserRepository.existeUsuario(usuarioGuardado)) {
                cargarUsuario(usuarioGuardado)
                _destinoInicial.value = Screen.Catalogo
            } else {
                _destinoInicial.value = Screen.Login
            }
        }
    }

    fun iniciarSesion(usuario: String) {
        viewModelScope.launch {
            UserRepository.guardarSesion(usuario)
            cargarUsuario(usuario)
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            UserRepository.cerrarSesion()
            _usuarioSesion.value = null
            _fotoSesion.value = null
        }
    }

    fun mostrarMensajeExito(mensaje: String) {
        _mensajeExito.value = mensaje
    }

    fun limpiarMensajeExito() {
        _mensajeExito.value = null
    }

    private suspend fun cargarUsuario(usuario: String) {
        _usuarioSesion.value = usuario
        _fotoSesion.value = UserRepository.buscarUsuario(usuario)?.let { UserRepository.cargarFoto(it) }
    }
}
