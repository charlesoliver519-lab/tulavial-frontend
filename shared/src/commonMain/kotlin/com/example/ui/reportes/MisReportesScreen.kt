@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.reportes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Inbox
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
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
    val pendientes by cola.pendientes.collectAsStateWithLifecycle()

    LaunchedEffect(usuario.id) { viewModel.cargar(usuario.id) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text("Mis reportes") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.cargar(usuario.id) }, enabled = !state.cargando) {
                        Icon(Icons.Default.Refresh, contentDescription = "Actualizar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            // Barra de progreso fina cuando se actualiza una lista que ya existe
            if (state.cargando && state.reportes.isNotEmpty()) {
                LinearProgressIndicator(Modifier.fillMaxWidth())
            }

            when {
                state.cargando && state.reportes.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                else -> LazyVerticalGrid(
                    // 1 columna en teléfono, 2–3 en tableta/escritorio
                    columns = GridCells.Adaptive(minSize = 340.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (pendientes.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            BannerAviso(
                                Icons.Default.CloudOff,
                                "${pendientes.size} reporte(s) pendiente(s) de envío. Se enviarán cuando haya internet.",
                                fondo = MaterialTheme.colorScheme.secondaryContainer,
                                contenido = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                    state.error?.let { mensaje ->
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            BannerAviso(
                                Icons.Default.ErrorOutline, mensaje,
                                fondo = MaterialTheme.colorScheme.errorContainer,
                                contenido = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }

                    if (state.reportes.isEmpty() && state.error == null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(Modifier.fillMaxWidth().padding(top = 48.dp), contentAlignment = Alignment.Center) {
                                EstadoVacio(
                                    Icons.Default.Inbox,
                                    "Aún no tienes reportes",
                                    "Cuando reportes un bache o una lámpara, aparecerá aquí con su estatus."
                                )
                            }
                        }
                    } else if (state.reportes.isNotEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            ResumenEstatus(state.reportes, Modifier.widthIn(max = 720.dp))
                        }
                        items(state.reportes, key = { it.id }) { ReporteCard(it) }
                    }
                }
            }
        }
    }
}
