package com.duoc.madera.data.model

// Usuario tal como lo guarda el microservicio usuarios-api
data class Usuario(
    val id: Long? = null,
    val nombre: String,
    val apellido: String,
    val correo: String,
    val user: String,
    val contrasenia: String
)

// Datos que se envían al endpoint POST /api/usuarios/login
data class LoginRequest(
    val user: String,
    val contrasenia: String
)
