package com.example.sensors.camera

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import java.io.ByteArrayOutputStream

@Composable
actual fun rememberTomarFoto(onEstado: (FotoEstado) -> Unit): () -> Unit {
    val context = LocalContext.current
    val estadoActual by rememberUpdatedState(onEstado)

    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bitmap ->
        // Si el usuario cancela, el bitmap llega nulo y no se hace nada
        if (bitmap != null) estadoActual(FotoEstado.Tomada(bitmapAJpeg(bitmap)))
    }
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) camara.launch(null) else estadoActual(FotoEstado.PermisoDenegado)
    }

    return remember(context) {
        {
            val concedido = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
            if (concedido) camara.launch(null) else permiso.launch(Manifest.permission.CAMERA)
        }
    }
}

private fun bitmapAJpeg(original: Bitmap): ByteArray {
    val maxLado = 1024
    val escala = minOf(1f, maxLado.toFloat() / maxOf(original.width, original.height))
    val bitmap = if (escala < 1f) {
        Bitmap.createScaledBitmap(
            original, (original.width * escala).toInt(), (original.height * escala).toInt(), true
        )
    } else original
    val salida = ByteArrayOutputStream()
    bitmap.compress(Bitmap.CompressFormat.JPEG, 80, salida)
    return salida.toByteArray()
}