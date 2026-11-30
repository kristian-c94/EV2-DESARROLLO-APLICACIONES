package com.duoc.madera.data.model

// Proveedor tal como lo entrega el microservicio proveedores-api
data class Proveedor(
    val id: Long? = null,
    val nombre: String,
    val ciudad: String,
    val telefono: String
)
