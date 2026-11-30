package com.duoc.madera.models

data class Registro(
    val nombre: String,
    val apellido: String,
    val correo: String,
    val contrasenia: String,
    val user: String,
    // Ruta del archivo de la foto en el almacenamiento interno.
    // No se guarda el Bitmap directamente: Gson no sabe serializar imágenes.
    val fotoRuta: String? = null
)
