package com.duoc.madera.data.remote

import com.duoc.madera.models.post
import retrofit2.http.GET

interface ApiService {
    @GET("/posts")
    suspend fun getPost(): List<post>
}