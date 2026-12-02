package com.duoc.madera.navigation

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.duoc.madera.data.model.Madera
import com.duoc.madera.ui.screens.*
import com.duoc.madera.viewmodels.MaderasViewModel
import com.duoc.madera.viewmodels.MainViewModel
import com.duoc.madera.viewmodels.SesionViewModel
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppNavigation(modifier: Modifier = Modifier) {
    val navController = rememberNavController()

    // ViewModels instanciados una sola vez y compartidos por todas las pantallas (Guía 11)
    val mainViewModel: MainViewModel = viewModel()
    val sesionViewModel: SesionViewModel = viewModel()
    val maderasViewModel: MaderasViewModel = viewModel()

    val destinoInicial by sesionViewModel.destinoInicial.collectAsState()

    // Android 17 (API 37) pide permiso para conectarse a la red local, donde corren los
    // microservicios. Se pide al abrir la app, antes del login, que ya usa usuarios-api.
    val context = LocalContext.current
    val permiso = Manifest.permission.ACCESS_LOCAL_NETWORK
    var permisoResuelto by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < 37 ||
                ContextCompat.checkSelfPermission(context, permiso) == PackageManager.PERMISSION_GRANTED
        )
    }
    val solicitarPermisoRedLocal = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { permisoResuelto = true }
    LaunchedEffect(Unit) {
        if (!permisoResuelto) solicitarPermisoRedLocal.launch(permiso)
    }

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
    if (inicio == null || !permisoResuelto) {
        // Carga inicial de datos desde DataStore (Guía 12) y espera del permiso de red local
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
            CatalogoScreen(mainViewModel = mainViewModel, sesionViewModel = sesionViewModel, viewModel = maderasViewModel)
        }
        composable(route = Screen.Posts.route) {
            PostScreen(onBack = mainViewModel::navigateBack)
        }
        composable(route = Screen.Calculadora.route) {
            CalculadoraScreen(onBack = mainViewModel::navigateBack)
        }
        composable(route = Screen.Cotizacion.route) {
            val cotizacion by maderasViewModel.cotizacion.collectAsState()
            CotizacionScreen(
                itemsCotizacion = cotizacion,
                onEliminarItem = maderasViewModel::eliminarDeCotizacion,
                onBack = mainViewModel::navigateBack
            )
        }
        composable(route = Screen.Proveedores.route) {
            ProveedoresScreen(onBack = mainViewModel::navigateBack)
        }
        composable(route = Screen.DetalleMadera.route) { backStackEntry ->
            val maderaId = backStackEntry.arguments?.getString("maderaId")?.toLongOrNull() ?: 0L
            val maderas by maderasViewModel.maderas.collectAsState()
            val madera = maderas.find { it.id == maderaId } ?: maderas.firstOrNull() ?: Madera(maderaId, "Madera", "Tipo", "Descripción")
            MaderaDetailScreen(
                madera = madera,
                onBack = mainViewModel::navigateBack,
                onAgregarCotizacion = { maderasViewModel.agregarACotizacion(it) }
            )
        }
    }
}
