package com.example.my_app.network

data class SolicitudDto(
    val id: Long? = null,
    val nombreSolicitante: String,
    val correo: String,
    val proyectoInteres: String,
    val estado: String = "Pendiente"
)

data class MindicadorResponse(
    val uf: IndicadorDetalle
)

data class IndicadorDetalle(
    val valor: Double,
    val fecha: String
)