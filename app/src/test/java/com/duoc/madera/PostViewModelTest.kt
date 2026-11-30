package com.duoc.madera

import com.duoc.madera.data.model.Post
import com.duoc.madera.viewmodels.PostViewModel
import io.kotest.core.spec.style.StringSpec
import io.kotest.matchers.collections.shouldContainExactly
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest

// Prueba del PostViewModel sin llamar a internet (Guía 15)
@OptIn(ExperimentalCoroutinesApi::class)
class PostViewModelTest : StringSpec({

    "postList debe contener los datos esperados después de fetchPosts()" {
        // Datos falsos que reemplazan la respuesta de la API
        val fakePosts = listOf(
            Post(userId = 1, id = 1, title = "Título 1", body = "Contenido 1"),
            Post(userId = 2, id = 2, title = "Título 2", body = "Contenido 2")
        )

        // Subclase falsa de PostViewModel que sobrescribe fetchPosts()
        val testViewModel = object : PostViewModel() {
            override fun fetchPosts() {
                _postList.value = fakePosts
            }
        }

        runTest {
            testViewModel.fetchPosts()
            testViewModel.postList.value shouldContainExactly fakePosts
        }
    }
})
