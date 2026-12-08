@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.reportes

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.ReporteDto
import com.example.data.model.UsuarioDto
import com.example.sensors.camera.FotoEstado
import com.example.sensors.camera.rememberTomarFoto
import com.example.ui.theme.OrdenEstatus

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

    // --- Lógica original sin cambios ---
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
    // -----------------------------------

    // Filtro visual por estatus (solo afecta lo que se ve en pantalla)
    var filtro by remember { mutableStateOf<String?>(null) }
    val mostrados = if (filtro == null) visibles else visibles.filter { it.estatus == filtro }
    val estatusEnLista = OrdenEstatus.filter { e -> visibles.any { it.estatus == e } }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(titulo, style = MaterialTheme.typography.titleLarge)
                        Text(
                            "${usuario.nombre} · ${usuario.rol}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargar() }, enabled = !state.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                    IconButton(onClick = onMapa) {
                        Icon(Icons.Default.Map, contentDescription = "Ver mapa")
                    }
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.PowerSettingsNew, contentDescription = "Cerrar sesión")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            if (state.cargando && state.reportes.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            if (state.cargando && state.reportes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator() }
            } else LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 360.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                state.error?.let { mensaje ->
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        BannerAviso(
                            Icons.Default.ErrorOutline, mensaje,
                            fondo = MaterialTheme.colorScheme.errorContainer,
                            contenido = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }

                if (visibles.isEmpty() && state.error == null) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                            EstadoVacio(Icons.Default.TaskAlt, "Todo al día", "No hay reportes para atender.")
                        }
                    }
                } else if (visibles.isNotEmpty()) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            ResumenEstatus(visibles, Modifier.widthIn(max = 720.dp))
                            Row(
                                Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilterChip(
                                    selected = filtro == null,
                                    onClick = { filtro = null },
                                    label = { Text("Todos (${visibles.size})") }
                                )
                                estatusEnLista.forEach { e ->
                                    FilterChip(
                                        selected = filtro == e,
                                        onClick = { filtro = if (filtro == e) null else e },
                                        label = { Text("${etiquetaEstatus(e)} (${visibles.count { it.estatus == e }})") },
                                        leadingIcon = { PuntoEstatus(e, 10.dp) }
                                    )
                                }
                            }
                        }
                    }

                    items(mostrados, key = { it.id }) { reporte ->
                        ReporteCard(
                            reporte = reporte,
                            mostrarUsuario = true,
                            acciones = {
                                if (state.actualizandoId == reporte.id) {
                                    CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                                    Text("Actualizando…", style = MaterialTheme.typography.labelLarge)
                                } else {
                                    CambiarEstatusBoton(
                                        reporte = reporte,
                                        estatusPermitidos = estatusPermitidos,
                                        estatusConEvidencia = estatusConEvidencia,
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
                        )
                    }
                }
            }
        }
    }
}

/** Botón "Cambiar estatus" con menú desplegable de opciones (con punto de color y aviso de foto). */
@Composable
private fun CambiarEstatusBoton(
    reporte: ReporteDto,
    estatusPermitidos: List<String>,
    estatusConEvidencia: Set<String>,
    onCambiar: (String) -> Unit
) {
    val opciones = estatusPermitidos.filter { it != reporte.estatus }
    if (opciones.isEmpty()) return
    var abierto by remember { mutableStateOf(false) }

    Box {
        FilledTonalButton(onClick = { abierto = true }, shape = MaterialTheme.shapes.medium) {
            Icon(Icons.Default.Sync, null, Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text("Cambiar estatus")
            Icon(Icons.Default.ArrowDropDown, null)
        }
        DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
            opciones.forEach { estatus ->
                val conFoto = estatus in estatusConEvidencia
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(etiquetaEstatus(estatus))
                            if (conFoto) {
                                Text(
                                    "Requiere foto de evidencia",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    },
                    leadingIcon = { PuntoEstatus(estatus) },
                    trailingIcon = if (conFoto) {
                        { Icon(Icons.Default.PhotoCamera, contentDescription = "Con foto") }
                    } else null,
                    onClick = {
                        abierto = false
                        onCambiar(estatus)
                    }
                )
            }
        }
    }
}
