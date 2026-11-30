package com.duoc.madera.models

// Estado del formulario para agregar o editar una madera (mismo patrón de la Guía 11)
data class MaderaFormUiState(
    val id: Long? = null, // null = madera nueva, con valor = edición
    val nombre: String = "",
    val tipo: String = "",
    val descripcion: String = "",
    val errores: MaderaErrores = MaderaErrores()
)

// Errores de cada campo: null = sin error
data class MaderaErrores(
    val nombre: String? = null,
    val tipo: String? = null,
    val descripcion: String? = null
)
