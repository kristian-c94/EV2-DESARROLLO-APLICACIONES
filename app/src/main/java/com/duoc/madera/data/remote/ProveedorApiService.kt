package com.duoc.madera.data.remote

import com.duoc.madera.data.model.Proveedor
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio proveedores-api (los 4 métodos HTTP)
interface ProveedorApiService {

    @GET("api/proveedores")
    suspend fun listar(): List<Proveedor>

    @POST("api/proveedores")
    suspend fun crear(@Body proveedor: Proveedor): Proveedor

    @PUT("api/proveedores/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body proveedor: Proveedor): Proveedor

    @DELETE("api/proveedores/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
