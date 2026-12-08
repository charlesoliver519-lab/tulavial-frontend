package com.example.ui.reportes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ReporteDto
import com.example.data.model.UsuarioDto
import com.example.sensors.camera.FotoEstado
import com.example.sensors.camera.rememberTomarFoto

@Composable
fun GestionReportesScreen(
    titulo: String,
    usuario: UsuarioDto,
    estatusVisibles: Set<String>?,
    estatusPermitidos: List<String>,
    estatusConEvidencia: Set<String> = emptySet(),
    onMapa: () -> Unit,
    onLogout: () -> Unit,
    viewModel: GestionReportesViewModel = viewModel { GestionReportesViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.cargar() }

    var pendiente by remember { mutableStateOf<Pair<Int, String>?>(null) }
    val tomarFoto = rememberTomarFoto { estado ->
        when (estado) {
            is FotoEstado.Tomada -> {
                val accion = pendiente
                if (accion != null) viewModel.cambiarEstatus(accion.first, accion.second, estado.bytes)
                pendiente = null
            }
            FotoEstado.PermisoDenegado ->
                viewModel.mostrarError("Permiso de cámara denegado. Actívalo en Ajustes del teléfono.")
            is FotoEstado.Error -> viewModel.mostrarError(estado.mensaje)
        }
    }

    val visibles = state.reportes.filter { estatusVisibles == null || it.estatus in estatusVisibles }

    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        Text("Sesión: ${usuario.nombre} (${usuario.rol})")

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { viewModel.cargar() }, enabled = !state.cargando) { Text("Actualizar") }
            OutlinedButton(onClick = onMapa) { Text("Ver mapa") }
            OutlinedButton(onClick = onLogout) { Text("Cerrar sesión") }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        Text("Reportes: ${visibles.size}", style = MaterialTheme.typography.titleMedium)

        if (state.cargando && state.reportes.isEmpty()) {
            CircularProgressIndicator()
        } else if (visibles.isEmpty() && state.error == null) {
            Text("No hay reportes para atender.")
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(visibles, key = { it.id }) { reporte ->
                    GestionCard(
                        reporte = reporte,
                        estatusPermitidos = estatusPermitidos,
                        estatusConEvidencia = estatusConEvidencia,
                        actualizando = state.actualizandoId == reporte.id,
                        onCambiar = { nuevo ->
                            if (nuevo in estatusConEvidencia) {
                                pendiente = reporte.id to nuevo
                                tomarFoto()
                            } else {
                                viewModel.cambiarEstatus(reporte.id, nuevo)
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun GestionCard(
    reporte: ReporteDto,
    estatusPermitidos: List<String>,
    estatusConEvidencia: Set<String>,
    actualizando: Boolean,
    onCambiar: (String) -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                "#${reporte.id} · ${etiquetaCategoria(reporte.categoria)}",
                style = MaterialTheme.typography.titleMedium
            )
            Text(reporte.descripcion)
            Text("Estatus actual: ${etiquetaEstatus(reporte.estatus)}")
            Text("Ubicación: ${reporte.latitud}, ${reporte.longitud}", style = MaterialTheme.typography.bodySmall)
            Text(
                "Fecha: ${reporte.creadoEn.take(10)} · Usuario #${reporte.usuarioId}",
                style = MaterialTheme.typography.bodySmall
            )
            FotosDelReporte(reporte)
            Spacer(Modifier.height(4.dp))
            if (actualizando) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    estatusPermitidos.filter { it != reporte.estatus }.forEach { estatus ->
                        val etiqueta = etiquetaEstatus(estatus) + if (estatus in estatusConEvidencia) " + foto" else ""
                        OutlinedButton(
                            onClick = { onCambiar(estatus) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(etiqueta, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }
        }
    }
}