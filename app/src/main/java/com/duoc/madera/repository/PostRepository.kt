package com.duoc.madera.repository

import com.duoc.madera.data.model.Post
import com.duoc.madera.data.remote.RetrofitInstance

// Este repositorio se encarga de acceder a los datos usando Retrofit.
// Es "open" para poder crear una versión de prueba (Guía 15).
open class PostRepository {

    // Función que obtiene los posts desde la API
    open suspend fun getPosts(): List<Post> {
        return RetrofitInstance.api.getPosts()
    }
}
