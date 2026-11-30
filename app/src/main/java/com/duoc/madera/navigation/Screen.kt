package com.duoc.madera.navigation

// Sealed class para definir las rutas de la app de forma segura (Guía 10)
sealed class Screen(val route: String) {
    data object Login : Screen(route = "login_page")
    data object Registro : Screen(route = "registro_page")
    data object Catalogo : Screen(route = "catalogo_page")
    data object Posts : Screen(route = "posts_page")
    data object Proveedores : Screen(route = "proveedores_page")
}
