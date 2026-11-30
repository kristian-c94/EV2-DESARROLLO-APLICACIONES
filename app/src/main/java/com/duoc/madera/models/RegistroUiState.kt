package com.duoc.madera.models

import android.graphics.Bitmap

// Estado completo del formulario de registro (Guía 11)
data class RegistroUiState(
    val nombre: String = "",
    val apellido: String = "",
    val correo: String = "",
    val user: String = "",
    val contrasenia: String = "",
    val aceptaTerminos: Boolean = false,
    val foto: Bitmap? = null,
    val errores: RegistroErrores = RegistroErrores(),
    val errorGeneral: String? = null
)

// Errores individuales de cada campo: null = sin error
data class RegistroErrores(
    val nombre: String? = null,
    val apellido: String? = null,
    val correo: String? = null,
    val user: String? = null,
    val contrasenia: String? = null,
    val terminos: String? = null
)
