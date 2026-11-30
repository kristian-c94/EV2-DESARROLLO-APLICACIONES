package com.duoc.madera.data.model

// Madera tal como la entrega el microservicio maderas-api (mismos campos que la entidad JPA)
data class Madera(
    val id: Long? = null, // null al crear: el id lo asigna la base de datos
    val nombre: String,
    val tipo: String,
    val descripcion: String
)
