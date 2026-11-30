package com.duoc.madera.models

// Estado completo del formulario de login (Guía 11)
data class LoginUiState(
    val user: String = "",
    val password: String = "",
    val errores: LoginErrores = LoginErrores(),
    val errorGeneral: String? = null
)

// Errores individuales de cada campo: null = sin error
data class LoginErrores(
    val user: String? = null,
    val password: String? = null
)
