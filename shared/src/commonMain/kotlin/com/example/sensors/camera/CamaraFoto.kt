package com.example.sensors.camera

import androidx.compose.runtime.Composable

sealed interface FotoEstado {
    class Tomada(val bytes: ByteArray) : FotoEstado
    data object PermisoDenegado : FotoEstado
    data class Error(val mensaje: String) : FotoEstado
}

/** Devuelve una función que pide el permiso de cámara (si falta) y abre la cámara. */
@Composable
expect fun rememberTomarFoto(onEstado: (FotoEstado) -> Unit): () -> Unit