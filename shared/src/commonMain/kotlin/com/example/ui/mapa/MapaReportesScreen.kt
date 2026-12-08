@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.mapa

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ReporteDto
import com.example.ui.reportes.etiquetaEstatus
import com.example.ui.theme.OrdenEstatus
import com.example.ui.theme.colorEstatus

@Composable
fun MapaReportesScreen(
    usuarioId: Int?,
    estatusVisibles: Set<String>?,
    onVolver: () -> Unit,
    viewModel: MapaViewModel = viewModel { MapaViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(usuarioId) { viewModel.cargar(usuarioId, estatusVisibles) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Mapa de reportes", style = MaterialTheme.typography.titleLarge)
                        if (!state.cargando) {
                            Text(
                                "${state.reportes.size} reporte(s)",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargar(usuarioId, estatusVisibles) }, enabled = !state.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                }
            )
        }
    ) { padding ->
        BoxWithConstraints(Modifier.fillMaxSize().padding(padding)) {
            // Pantalla ancha (tableta/escritorio): leyenda en panel lateral, fuera del mapa.
            // Pantalla angosta (teléfono): leyenda flotando sobre el mapa.
            val ancho = maxWidth >= 840.dp

            Row(Modifier.fillMaxSize()) {
                Box(Modifier.weight(1f).fillMaxHeight()) {
                    MapaReportes(reportes = state.reportes, modifier = Modifier.fillMaxSize())

                    if (state.cargando) {
                        LinearProgressIndicator(Modifier.fillMaxWidth().align(Alignment.TopCenter))
                    }

                    state.error?.let { mensaje ->
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            shadowElevation = 4.dp,
                            modifier = Modifier.align(Alignment.TopCenter).padding(12.dp)
                        ) {
                            Row(
                                Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, null, tint = MaterialTheme.colorScheme.onErrorContainer)
                                Text(mensaje, color = MaterialTheme.colorScheme.onErrorContainer)
                            }
                        }
                    }

                    if (!ancho) {
                        LeyendaFlotante(
                            state.reportes,
                            Modifier.align(Alignment.BottomStart).padding(12.dp)
                        )
                    }

                    // Atribución obligatoria de OpenStreetMap
                    Text(
                        "© OpenStreetMap contributors",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)

                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }

                if (ancho) {
                    Surface(
                        tonalElevation = 1.dp,
                        modifier = Modifier.width(280.dp).fillMaxHeight()
                    ) {
                        Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Estatus", style = MaterialTheme.typography.titleMedium)
                            FilasLeyenda(state.reportes)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeyendaFlotante(reportes: List<ReporteDto>, modifier: Modifier = Modifier) {
    var abierta by remember { mutableStateOf(true) }
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Column(Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                Modifier.clickable { abierta = !abierta },
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Estatus", style = MaterialTheme.typography.titleSmall)
                Spacer(Modifier.size(8.dp))
                Icon(
                    if (abierta) Icons.Default.ExpandMore else Icons.Default.ExpandLess,
                    contentDescription = if (abierta) "Ocultar leyenda" else "Mostrar leyenda",
                    modifier = Modifier.size(18.dp)
                )
            }
            if (abierta) FilasLeyenda(reportes)
        }
    }
}

@Composable
private fun FilasLeyenda(reportes: List<ReporteDto>) {
    OrdenEstatus.forEach { estatus ->
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(12.dp).clip(CircleShape).background(colorEstatus(estatus).principal))
            Spacer(Modifier.size(10.dp))
            Text(etiquetaEstatus(estatus), style = MaterialTheme.typography.bodyMedium, modifier = Modifier.width(110.dp))
            Text(
                reportes.count { it.estatus == estatus }.toString(),
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
