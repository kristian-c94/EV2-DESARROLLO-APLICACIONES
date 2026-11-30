package com.duoc.madera.repository

import android.content.Context
import android.graphics.Bitmap
import com.duoc.madera.models.Registro
import kotlinx.coroutines.flow.first

object UserRepository {
    private var preferencesRepository: UserPreferencesRepository? = null
    private var fotoRepository: FotoRepository? = null
    private val usuarios = mutableListOf<Registro>()

    fun init(context: Context) {
        if (preferencesRepository == null) {
            preferencesRepository = UserPreferencesRepository(context.applicationContext)
            fotoRepository = FotoRepository(context.applicationContext)
        }
    }

    suspend fun cargarUsuarios(): List<Registro> {
        val prefRepo = preferencesRepository ?: return usuarios.toList()
        val listaGuardada = prefRepo.usuariosFlow.first()
        usuarios.clear()
        usuarios.addAll(listaGuardada)
        return usuarios.toList()
    }

    fun getUsuarios(): List<Registro> = usuarios.toList()

    // Guarda la foto como archivo (si hay) y luego el usuario en DataStore
    suspend fun agregarUsuario(registro: Registro, foto: Bitmap?): Boolean {
        if (usuarios.any { it.user.equals(registro.user, ignoreCase = true) }) {
            return false
        }
        val fotoRuta = foto?.let { fotoRepository?.guardarFoto(registro.user.lowercase(), it) }
        usuarios.add(registro.copy(fotoRuta = fotoRuta))
        preferencesRepository?.guardarUsuarios(usuarios)
        return true
    }

    fun existeUsuario(user: String): Boolean {
        return usuarios.any { it.user.equals(user, ignoreCase = true) }
    }

    fun buscarUsuario(user: String): Registro? {
        return usuarios.find { it.user.equals(user, ignoreCase = true) }
    }

    fun estaVacio(): Boolean = usuarios.isEmpty()

    suspend fun cargarFoto(registro: Registro): Bitmap? {
        val ruta = registro.fotoRuta ?: return null
        return fotoRepository?.cargarFoto(ruta)
    }

    suspend fun guardarSesion(usuario: String) {
        preferencesRepository?.guardarUsuarioConectado(usuario)
    }

    suspend fun cerrarSesion() {
        preferencesRepository?.cerrarSesion()
    }

    suspend fun obtenerUsuarioSesion(): String? {
        return preferencesRepository?.lastLoggedUserFlow?.first()
    }
}
