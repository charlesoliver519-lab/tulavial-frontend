@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.reportes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrokenImage
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ReporteDto
import com.example.data.repository.ReporteRepository
import org.jetbrains.compose.resources.decodeToImageBitmap

/**
 * Muestra una imagen a partir de bytes.
 * Firma original intacta; [contentScale] y [alturaMaxima] son opcionales y nuevos.
 */
@Composable
fun ImagenDeBytes(
    bytes: ByteArray,
    descripcion: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Fit,
    alturaMaxima: Dp = 240.dp
) {
    val imagen = remember(bytes) { runCatching { bytes.decodeToImageBitmap() }.getOrNull() }
    if (imagen != null) {
        Image(
            bitmap = imagen,
            contentDescription = descripcion,
            contentScale = contentScale,
            modifier = modifier
                .fillMaxWidth()
                .heightIn(max = alturaMaxima)
                .clip(RoundedCornerShape(16.dp))
        )
    } else {
        Row(
            modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.errorContainer)
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.BrokenImage, null, tint = MaterialTheme.colorScheme.onErrorContainer)
            Text("No se pudo mostrar la imagen", color = MaterialTheme.colorScheme.onErrorContainer)
        }
    }
}

/** Descarga y muestra la imagen de un reporte. Misma lógica de carga que antes. */
@Composable
fun ImagenRemota(
    idReporte: Int,
    tipo: String,
    modifier: Modifier = Modifier,
    alturaMaxima: Dp = 240.dp
) {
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
        actual != null -> ImagenDeBytes(actual, "Imagen del reporte $idReporte", modifier, alturaMaxima = alturaMaxima)
        mensaje != null -> Text(mensaje, color = MaterialTheme.colorScheme.error, modifier = modifier)
        else -> Box(
            modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(Modifier.size(28.dp), strokeWidth = 3.dp)
        }
    }
}

/**
 * Chips "Foto" y "Evidencia" (si existen). Al tocarlos se abre la imagen a pantalla completa.
 * Igual que antes, la imagen solo se descarga cuando el usuario la pide.
 */
@Composable
fun FotosDelReporte(reporte: ReporteDto) {
    var abierta by remember(reporte.id) { mutableStateOf<String?>(null) }

    if (reporte.tieneFoto || reporte.tieneEvidencia) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (reporte.tieneFoto) {
                AssistChip(
                    onClick = { abierta = "foto" },
                    label = { Text("Ver foto") },
                    leadingIcon = { Icon(Icons.Default.Image, null, Modifier.size(AssistChipDefaults.IconSize)) }
                )
            }
            if (reporte.tieneEvidencia) {
                AssistChip(
                    onClick = { abierta = "evidencia" },
                    label = { Text("Evidencia de reparación") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Verified, null,
                            Modifier.size(AssistChipDefaults.IconSize),
                            tint = MaterialTheme.colorScheme.tertiary
                        )
                    }
                )
            }
        }
    }

    abierta?.let { tipo ->
        VisorImagen(
            titulo = if (tipo == "foto") "Foto del reporte #${reporte.id}" else "Evidencia · reporte #${reporte.id}",
            onCerrar = { abierta = null }
        ) {
            ImagenRemota(reporte.id, tipo, alturaMaxima = Dp.Unspecified)
        }
    }
}

/** Diálogo a pantalla completa con fondo oscuro para ver una imagen. */
@Composable
private fun VisorImagen(titulo: String, onCerrar: () -> Unit, contenido: @Composable () -> Unit) {
    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.92f)).safeDrawingPadding()) {
            Column(Modifier.fillMaxSize()) {
                Row(
                    Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        titulo,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.weight(1f).padding(start = 12.dp)
                    )
                    IconButton(onClick = onCerrar) {
                        Icon(Icons.Default.Close, contentDescription = "Cerrar", tint = Color.White)
                    }
                }
                Box(Modifier.fillMaxSize().padding(16.dp), contentAlignment = Alignment.Center) {
                    contenido()
                }
            }
        }
    }
}
