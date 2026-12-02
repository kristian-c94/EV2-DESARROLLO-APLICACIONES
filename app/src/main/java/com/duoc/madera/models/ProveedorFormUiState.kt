package com.duoc.madera.models

// Estado del formulario para agregar o editar un proveedor (patrón de la Guía 11)
data class ProveedorFormUiState(
    val id: Long? = null, // null = proveedor nuevo, con valor = edición
    val nombre: String = "",
    val ciudad: String = "",
    val telefono: String = "",
    val errores: ProveedorErrores = ProveedorErrores()
)

// Errores de cada campo: null = sin error
data class ProveedorErrores(
    val nombre: String? = null,
    val ciudad: String? = null,
    val telefono: String? = null
)
