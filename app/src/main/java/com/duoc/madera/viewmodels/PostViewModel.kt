package com.duoc.madera.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.data.model.Post
import com.duoc.madera.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// ViewModel de la pantalla de posts. Es "open" para poder crear
// una versión falsa en las pruebas (Guía 15).
open class PostViewModel : ViewModel() {

    private val repository = PostRepository()

    // Flujo mutable interno con la lista de posts
    protected val _postList = MutableStateFlow<List<Post>>(emptyList())

    // Flujo público de solo lectura que observa la UI
    open val postList: StateFlow<List<Post>> = _postList

    private val _isLoading = MutableStateFlow(false)
    open val isLoading: StateFlow<Boolean> = _isLoading

    // Se llama automáticamente al crear el ViewModel
    init {
        fetchPosts()
    }

    // Función que obtiene los datos en segundo plano
    open fun fetchPosts() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                _postList.value = repository.getPosts()
            } catch (e: Exception) {
                println("Error al obtener datos: ${e.localizedMessage}")
            } finally {
                _isLoading.value = false
            }
        }
    }
}
