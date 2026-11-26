package com.duoc.madera.repository

import com.duoc.madera.data.remote.Retrofitinstance
import com.duoc.madera.models.post

class PostRepository {
    suspend fun  getpost(): List<post>{
        return Retrofitinstance.api.getPost()
    }
}