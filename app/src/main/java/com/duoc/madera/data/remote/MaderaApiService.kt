package com.duoc.madera.data.remote

import com.duoc.madera.data.model.Madera
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio propio maderas-api (los 4 métodos HTTP)
interface MaderaApiService {

    @GET("api/maderas")
    suspend fun listar(): List<Madera>

    @POST("api/maderas")
    suspend fun crear(@Body madera: Madera): Madera

    @PUT("api/maderas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body madera: Madera): Madera

    // DELETE responde 204 sin cuerpo, por eso se usa Response<Unit>
    @DELETE("api/maderas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
