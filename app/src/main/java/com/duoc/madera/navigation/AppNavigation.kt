package com.duoc.madera.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duoc.madera.ui.screens.CatalogoScreen
import com.duoc.madera.ui.screens.LoginScreen
import com.duoc.madera.ui.screens.PostScreen
import com.duoc.madera.ui.screens.RegistroScreen
import com.duoc.madera.viewmodels.MainViewModel
import com.duoc.madera.viewmodels.SesionViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // ViewModels instanciados una sola vez y compartidos por todas las pantallas (Guía 11)
    val mainViewModel: MainViewModel = viewModel()
    val sesionViewModel: SesionViewModel = viewModel()

    val destinoInicial by sesionViewModel.destinoInicial.collectAsState()

    // Escuchar eventos de navegación emitidos por el MainViewModel (Guía 10)
    LaunchedEffect(Unit) {
        mainViewModel.navigationEvents.collectLatest { event ->
            when (event) {
                is NavigationEvent.NavigateTo -> {
                    navController.navigate(event.route.route) {
                        event.popupToRoute?.let { popup ->
                            popUpTo(popup.route) {
                                inclusive = event.inclusive
                            }
                        }
                        launchSingleTop = event.singleTop
                        restoreState = true
                    }
                }
                is NavigationEvent.PopBackStack -> navController.popBackStack()
                is NavigationEvent.NavigateUp -> navController.navigateUp()
            }
        }
    }

    val inicio = destinoInicial
    if (inicio == null) {
        // Carga inicial de datos desde DataStore (Guía 12)
        Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    NavHost(
        navController = navController,
        startDestination = inicio.route,
        modifier = modifier,
        // Transiciones animadas entre pantallas: deslizamiento + desvanecido
        enterTransition = { slideIntoContainer(SlideDirection.Start) + fadeIn() },
        exitTransition = { slideOutOfContainer(SlideDirection.Start) + fadeOut() },
        popEnterTransition = { slideIntoContainer(SlideDirection.End) + fadeIn() },
        popExitTransition = { slideOutOfContainer(SlideDirection.End) + fadeOut() }
    ) {
        composable(route = Screen.Login.route) {
            LoginScreen(mainViewModel = mainViewModel, sesionViewModel = sesionViewModel)
        }
        composable(route = Screen.Registro.route) {
            RegistroScreen(mainViewModel = mainViewModel, sesionViewModel = sesionViewModel)
        }
        composable(route = Screen.Catalogo.route) {
            CatalogoScreen(mainViewModel = mainViewModel, sesionViewModel = sesionViewModel)
        }
        composable(route = Screen.Posts.route) {
            PostScreen(onBack = mainViewModel::navigateBack)
        }
    }
}
