package com.example.ui.reportes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ReporteDto
import com.example.data.model.UsuarioDto
import com.example.offline.ColaReportes

@Composable
fun MisReportesScreen(
    usuario: UsuarioDto,
    onVolver: () -> Unit,
    cola: ColaReportes,
    viewModel: MisReportesViewModel = viewModel { MisReportesViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(usuario.id) { viewModel.cargar(usuario.id) }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Mis reportes", style = MaterialTheme.typography.headlineMedium)

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = onVolver) { Text("Volver") }
            Button(onClick = { viewModel.cargar(usuario.id) }, enabled = !state.cargando) {
                Text("Actualizar")
            }
        }

        val pendientes by cola.pendientes.collectAsStateWithLifecycle()
        if (pendientes.isNotEmpty()) {
            Text(
                "${pendientes.size} reporte(s) pendiente(s) de envío (se enviarán cuando haya internet)",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        if (state.cargando && state.reportes.isEmpty()) {
            CircularProgressIndicator()
        } else if (state.reportes.isEmpty() && state.error == null) {
            Text("Aún no tienes reportes.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(state.reportes, key = { it.id }) { ReporteCard(it) }
            }
        }
    }
}

@Composable
private fun ReporteCard(reporte: ReporteDto) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "#${reporte.id} · ${etiquetaCategoria(reporte.categoria)}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(reporte.descripcion)
            Text("Estatus: ${etiquetaEstatus(reporte.estatus)}")
            Text("Ubicación: ${reporte.latitud}, ${reporte.longitud}", style = MaterialTheme.typography.bodySmall)
            Text("Fecha: ${reporte.creadoEn.take(10)}", style = MaterialTheme.typography.bodySmall)
            FotosDelReporte(reporte)
        }
    }
}