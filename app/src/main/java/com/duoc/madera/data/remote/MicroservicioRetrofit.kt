package com.duoc.madera.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Retrofit apuntando al microservicio propio.
// 10.0.2.2 es la dirección que usa el emulador para llegar al "localhost" del PC.
object MicroservicioRetrofit {

    val api: MaderaApiService by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8090/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(MaderaApiService::class.java)
    }
}
