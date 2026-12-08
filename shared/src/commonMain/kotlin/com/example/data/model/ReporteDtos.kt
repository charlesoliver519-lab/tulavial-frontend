package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class ReporteRequest(
    val usuarioId: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double
)

@Serializable
data class ReporteDto(
    val id: Int,
    val usuarioId: Int,
    val categoria: String,
    val descripcion: String,
    val latitud: Double,
    val longitud: Double,
    val estatus: String,
    val creadoEn: String,
    val tieneFoto: Boolean = false,
    val tieneEvidencia: Boolean = false
)

@Serializable
data class EstatusRequest(val estatus: String)