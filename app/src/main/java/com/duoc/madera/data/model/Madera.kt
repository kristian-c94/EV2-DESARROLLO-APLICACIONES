package com.duoc.madera.data.model

// Madera con datos técnicos y ficha completa para la enciclopedia
data class Madera(
    val id: Long? = null,
    val nombre: String,
    val tipo: String,
    val descripcion: String,
    val densidad: String = "650 kg/m³",
    val dureza: String = "Media - Alta",
    val durabilidad: String = "Excelente ante la intemperie",
    val resistenciaHumedad: String = "Alta (tratada en autoclave)",
    val origen: String = "Plantación sustentable local",
    val precioReferencial: String = "$12.500 / pie maderero"
)
