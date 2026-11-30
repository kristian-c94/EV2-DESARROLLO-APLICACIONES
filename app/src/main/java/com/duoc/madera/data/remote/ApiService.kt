package com.duoc.madera.data.remote

import com.duoc.madera.data.model.Post
import retrofit2.http.GET

// Esta interfaz define los endpoints HTTP de la API externa
interface ApiService {

    // Define una solicitud GET al endpoint /posts
    @GET("/posts")
    suspend fun getPosts(): List<Post>
}
