package com.example.ui.reportes

fun etiquetaEstatus(estatus: String) = when (estatus) {
    "PENDIENTE" -> "Pendiente"
    "EN_REVISION" -> "En revisión"
    "EN_REPARACION" -> "En reparación"
    "RESUELTO" -> "Resuelto"
    else -> estatus
}

fun etiquetaCategoria(categoria: String) = when (categoria) {
    "BACHE" -> "Bache"
    "ALUMBRADO" -> "Alumbrado"
    else -> categoria
}