package com.duoc.madera.repository

import com.duoc.madera.data.model.LoginRequest
import com.duoc.madera.data.model.Usuario
import com.duoc.madera.data.remote.MicroservicioRetrofit
import com.duoc.madera.data.remote.UsuarioApiService

// Repositorio que registra e inicia sesión usando el microservicio usuarios-api
open class UsuarioApiRepository(
    private val api: UsuarioApiService = MicroservicioRetrofit.usuariosApi
) {
    // true si se registró, false si el nombre de usuario ya existe (409)
    open suspend fun registrar(usuario: Usuario): Boolean = api.registrar(usuario).isSuccessful

    // true si el usuario y la contraseña son correctos (200), false si no (401)
    open suspend fun login(user: String, contrasenia: String): Boolean =
        api.login(LoginRequest(user, contrasenia)).isSuccessful
}
