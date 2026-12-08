package com.example.ui.mapa

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun MapaReportesScreen(
    usuarioId: Int?,
    estatusVisibles: Set<String>?,
    onVolver: () -> Unit,
    viewModel: MapaViewModel = viewModel { MapaViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    LaunchedEffect(usuarioId) { viewModel.cargar(usuarioId, estatusVisibles) }

    Column(Modifier.fillMaxSize().statusBarsPadding()) {
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Mapa de reportes", style = MaterialTheme.typography.titleLarge)
            Row {
                TextButton(onClick = { viewModel.cargar(usuarioId, estatusVisibles) }) { Text("Actualizar") }
                TextButton(onClick = onVolver) { Text("Volver") }
            }
        }
        Text(
            "Rojo: pendiente · Naranja: en revisión · Azul: en reparación · Verde: resuelto",
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        Text(
            "Mapa © OpenStreetMap contributors",
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 16.dp)
        )

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(16.dp)) }
        if (state.cargando) {
            CircularProgressIndicator(Modifier.padding(16.dp))
        }
        MapaReportes(reportes = state.reportes, modifier = Modifier.fillMaxSize())
    }
}