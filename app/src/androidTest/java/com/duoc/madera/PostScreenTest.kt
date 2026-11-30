package com.duoc.madera

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.duoc.madera.data.model.Post
import com.duoc.madera.ui.screens.PostScreen
import com.duoc.madera.viewmodels.PostViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.Rule
import org.junit.Test

// Prueba de UI de PostScreen con Compose (Guía 15)
class PostScreenTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun el_titulo_de_post_debe_aparecer_en_pantalla() {
        // Simulamos los datos que el ViewModel entregaría
        val fakePosts = listOf(
            Post(userId = 1, id = 1, title = "Título 1", body = "Contenido 1"),
            Post(userId = 2, id = 2, title = "Título 2", body = "Contenido 2")
        )

        // Subclase falsa de PostViewModel con StateFlow simulado (sin llamar a internet)
        val fakeViewModel = object : PostViewModel() {
            override val postList = MutableStateFlow(fakePosts)
            override fun fetchPosts() {}
        }

        // Renderizamos el PostScreen con el ViewModel falso
        composeRule.setContent {
            PostScreen(viewModel = fakeViewModel)
        }

        // Validamos que los títulos se muestran correctamente en la UI
        composeRule.onNodeWithText("Título: Título 1").assertIsDisplayed()
        composeRule.onNodeWithText("Título: Título 2").assertIsDisplayed()
    }
}
