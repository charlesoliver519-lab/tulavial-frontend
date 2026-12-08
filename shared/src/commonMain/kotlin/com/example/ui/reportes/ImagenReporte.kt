package com.example.ui.reportes

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.example.data.model.ReporteDto
import com.example.data.repository.ReporteRepository
import org.jetbrains.compose.resources.decodeToImageBitmap

@Composable
fun ImagenDeBytes(bytes: ByteArray, descripcion: String, modifier: Modifier = Modifier) {
    val imagen = remember(bytes) { runCatching { bytes.decodeToImageBitmap() }.getOrNull() }
    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = descripcion,
            contentScale = ContentScale.Fit,
            modifier = modifier.fillMaxWidth().heightIn(max = 240.dp)
        )
    } else {
        Text("No se pudo mostrar la imagen", color = MaterialTheme.colorScheme.error)
    }
}

@Composable
fun ImagenRemota(idReporte: Int, tipo: String) {
    val repositorio = remember { ReporteRepository() }
    var bytes by remember(idReporte, tipo) { mutableStateOf<ByteArray?>(null) }
    var error by remember(idReporte, tipo) { mutableStateOf<String?>(null) }

    LaunchedEffect(idReporte, tipo) {
        repositorio.imagen(idReporte, tipo)
            .onSuccess { bytes = it }
            .onFailure { error = it.message }
    }

    val actual = bytes
    val mensaje = error
    when {
        actual != null -> ImagenDeBytes(actual, "Imagen del reporte $idReporte")
        mensaje != null -> Text(mensaje, color = MaterialTheme.colorScheme.error)
        else -> CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
    }
}

/** Botones para ver la foto del reporte y la evidencia de reparación, si existen. */
@Composable
fun FotosDelReporte(reporte: ReporteDto) {
    var verFoto by remember(reporte.id) { mutableStateOf(false) }
    var verEvidencia by remember(reporte.id) { mutableStateOf(false) }

    if (reporte.tieneFoto) {
        TextButton(onClick = { verFoto = !verFoto }) {
            Text(if (verFoto) "Ocultar foto del reporte" else "Ver foto del reporte")
        }
        if (verFoto) ImagenRemota(reporte.id, "foto")
    }
    if (reporte.tieneEvidencia) {
        TextButton(onClick = { verEvidencia = !verEvidencia }) {
            Text(if (verEvidencia) "Ocultar evidencia de reparación" else "Ver evidencia de reparación")
        }
        if (verEvidencia) ImagenRemota(reporte.id, "evidencia")
    }
}