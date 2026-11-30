package com.duoc.madera.data.remote

import com.duoc.madera.data.model.LoginRequest
import com.duoc.madera.data.model.Usuario
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

// Endpoints del microservicio usuarios-api.
// Se usa Response<> para poder leer el código HTTP (409 usuario repetido, 401 datos incorrectos).
interface UsuarioApiService {

    @POST("api/usuarios")
    suspend fun registrar(@Body usuario: Usuario): Response<Usuario>

    @POST("api/usuarios/login")
    suspend fun login(@Body request: LoginRequest): Response<Usuario>
}
