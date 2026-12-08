@file:OptIn(ExperimentalLayoutApi::class)

package com.example.ui.reportes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Construction
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Report
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.ReporteDto
import com.example.ui.theme.OrdenEstatus
import com.example.ui.theme.colorEstatus
import kotlin.math.round

/* Componentes visuales compartidos por MisReportes y GestionReportes. Sin lógica de negocio. */

// ---------- Estatus ----------

/** Chip con punto de color y la etiqueta del estatus. */
@Composable
fun EstatusChip(estatus: String, modifier: Modifier = Modifier) {
    val c = colorEstatus(estatus)
    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(c.fondo)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c.principal))
        Text(
            etiquetaEstatus(estatus),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = c.texto
        )
    }
}

/** Punto de color de un estatus (leyendas y menús). */
@Composable
fun PuntoEstatus(estatus: String, tamano: Dp = 12.dp) {
    Box(Modifier.size(tamano).clip(CircleShape).background(colorEstatus(estatus).principal))
}

/** Fila de mini tarjetas con el conteo de reportes por estatus. */
@Composable
fun ResumenEstatus(reportes: List<ReporteDto>, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OrdenEstatus.forEach { estatus ->
            val c = colorEstatus(estatus)
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(16.dp))
                    .background(c.fondo)
                    .padding(horizontal = 10.dp, vertical = 12.dp)
            ) {
                Text(
                    reportes.count { it.estatus == estatus }.toString(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = c.texto
                )
                Text(
                    etiquetaEstatus(estatus),
                    style = MaterialTheme.typography.labelSmall,
                    color = c.texto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

// ---------- Categoría ----------

fun iconoCategoria(categoria: String): ImageVector = when (categoria) {
    "BACHE" -> Icons.Default.Construction
    "ALUMBRADO" -> Icons.Default.Lightbulb
    else -> Icons.Default.Report
}

/** Cuadro redondeado de color con el ícono de la categoría. */
@Composable
fun IconoCategoria(categoria: String, modifier: Modifier = Modifier, tamano: Dp = 48.dp) {
    val esquema = MaterialTheme.colorScheme
    val (fondo, tinta) = when (categoria) {
        "ALUMBRADO" -> esquema.secondaryContainer to esquema.onSecondaryContainer
        else -> esquema.primaryContainer to esquema.onPrimaryContainer
    }
    Box(
        modifier.size(tamano).clip(RoundedCornerShape(tamano / 3.5f)).background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(iconoCategoria(categoria), contentDescription = null, tint = tinta, modifier = Modifier.size(tamano / 2))
    }
}

// ---------- Tarjeta de reporte ----------

/**
 * Tarjeta única para mostrar un reporte.
 * [acciones] se dibuja al pie (p. ej. el botón "Cambiar estatus" en GestionReportes).
 */
@Composable
fun ReporteCard(
    reporte: ReporteDto,
    modifier: Modifier = Modifier,
    mostrarUsuario: Boolean = false,
    acciones: (@Composable RowScope.() -> Unit)? = null
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        // Franja superior con el color del estatus
        Box(Modifier.fillMaxWidth().height(4.dp).background(colorEstatus(reporte.estatus).principal))

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCategoria(reporte.categoria)
                Spacer(Modifier.size(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(etiquetaCategoria(reporte.categoria), style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Reporte #${reporte.id}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                EstatusChip(reporte.estatus)
            }

            Text(
                reporte.descripcion,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                DatoMeta(Icons.Default.CalendarToday, fechaLegible(reporte.creadoEn))
                DatoMeta(Icons.Default.Place, "${formatoCoordenada(reporte.latitud)}, ${formatoCoordenada(reporte.longitud)}")
                if (mostrarUsuario) DatoMeta(Icons.Default.Person, "Usuario #${reporte.usuarioId}")
            }

            FotosDelReporte(reporte)

            if (acciones != null) {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically,
                    content = acciones
                )
            }
        }
    }
}

@Composable
private fun DatoMeta(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Icon(icono, null, Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(texto, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

// ---------- Avisos y estados ----------

/** Banner de aviso con ícono (errores, reportes pendientes de envío, etc.). */
@Composable
fun BannerAviso(
    icono: ImageVector,
    texto: String,
    fondo: Color,
    contenido: Color,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(fondo)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Icon(icono, contentDescription = null, tint = contenido)
        Text(texto, style = MaterialTheme.typography.bodyMedium, color = contenido)
    }
}

/** Estado vacío centrado con ícono grande. */
@Composable
fun EstadoVacio(icono: ImageVector, titulo: String, mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier.widthIn(max = 360.dp).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier.size(96.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(icono, null, Modifier.size(44.dp), tint = MaterialTheme.colorScheme.onPrimaryContainer)
        }
        Spacer(Modifier.height(8.dp))
        Text(titulo, style = MaterialTheme.typography.titleLarge, textAlign = TextAlign.Center)
        Text(
            mensaje,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

// ---------- Formato (solo presentación) ----------

private val MESES = listOf("ene", "feb", "mar", "abr", "may", "jun", "jul", "ago", "sep", "oct", "nov", "dic")

/** "2026-12-08T10:15:00" → "8 dic 2026". Si no reconoce el formato, devuelve los primeros 10 caracteres. */
fun fechaLegible(iso: String): String {
    val corta = iso.take(10)
    val partes = corta.split("-")
    if (partes.size != 3) return corta
    val mes = partes[1].toIntOrNull()?.let { MESES.getOrNull(it - 1) } ?: return corta
    val dia = partes[2].toIntOrNull() ?: return corta
    return "$dia $mes ${partes[0]}"
}

/** Redondea una coordenada a 5 decimales (≈1 m) para mostrarla. */
fun formatoCoordenada(valor: Double): String = (round(valor * 100_000) / 100_000).toString()
