package com.duoc.madera.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Retrofit para los microservicios propios. Cada microservicio corre en su propio puerto.
// 10.0.2.2 es la dirección que usa el emulador para llegar al "localhost" del PC.
object MicroservicioRetrofit {

    private fun crear(puerto: Int): Retrofit = Retrofit.Builder()
        .baseUrl("http://10.0.2.2:$puerto/")
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    // maderas-api (puerto 8090)
    val api: MaderaApiService by lazy { crear(8090).create(MaderaApiService::class.java) }

    // usuarios-api (puerto 8091)
    val usuariosApi: UsuarioApiService by lazy { crear(8091).create(UsuarioApiService::class.java) }

    // proveedores-api (puerto 8092)
    val proveedoresApi: ProveedorApiService by lazy { crear(8092).create(ProveedorApiService::class.java) }
}
