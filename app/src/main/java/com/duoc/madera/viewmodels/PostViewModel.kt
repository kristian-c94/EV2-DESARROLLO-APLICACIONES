package com.duoc.madera.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.madera.repository.PostRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.duoc.madera.models.post


class PostViewModel : ViewModel() {
    private val repository = PostRepository()
    private val _postList = MutableStateFlow<List<post>>(emptyList())
    val postList : StateFlow<List<post>> = _postList
    init {
        fetchPosts()
    }
    private fun fetchPosts(){
        viewModelScope.launch {
            try{
                _postList.value = repository.getpost()
            }catch (e: Exception){
                println("error al obtener datos: ${e.localizedMessage}")
            }
        }
    }
}