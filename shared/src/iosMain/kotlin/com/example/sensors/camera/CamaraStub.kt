package com.example.sensors.camera

import androidx.compose.runtime.Composable

@Composable
actual fun rememberTomarFoto(onEstado: (FotoEstado) -> Unit): () -> Unit = {
    onEstado(FotoEstado.Error("La cámara solo está disponible en la app Android por ahora"))
}