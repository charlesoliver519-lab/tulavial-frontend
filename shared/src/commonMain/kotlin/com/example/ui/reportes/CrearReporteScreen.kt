@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.reportes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.LocationOff
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UsuarioDto
import com.example.offline.ColaReportes
import com.example.sensors.camera.FotoEstado
import com.example.sensors.camera.rememberTomarFoto
import com.example.sensors.location.UbicacionEstado
import com.example.sensors.location.rememberSolicitarUbicacion
import com.example.ui.theme.colorEstatus

@Composable
fun CrearReporteScreen(
    usuario: UsuarioDto,
    onVolver: () -> Unit,
    cola: ColaReportes,
    viewModel: CrearReporteViewModel = viewModel { CrearReporteViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var buscando by remember { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }

    // --- Lógica original sin cambios ---
    val solicitarUbicacion = rememberSolicitarUbicacion { estado ->
        buscando = estado == UbicacionEstado.Buscando
        when (estado) {
            is UbicacionEstado.Obtenida -> viewModel.onUbicacion(estado.ubicacion)
            UbicacionEstado.PermisoDenegado ->
                viewModel.onErrorUbicacion("Permiso de ubicación denegado. Actívalo en Ajustes del teléfono.")
            is UbicacionEstado.Error -> viewModel.onErrorUbicacion(estado.mensaje)
            else -> Unit
        }
    }

    val tomarFoto = rememberTomarFoto { estado ->
        when (estado) {
            is FotoEstado.Tomada -> viewModel.onFoto(estado.bytes)
            FotoEstado.PermisoDenegado ->
                viewModel.onErrorFoto("Permiso de cámara denegado. Actívalo en Ajustes del teléfono.")
            is FotoEstado.Error -> viewModel.onErrorFoto(estado.mensaje)
        }
    }
    // -----------------------------------

    // El mensaje de éxito se muestra como Snackbar
    LaunchedEffect(state.mensajeExito) {
        state.mensajeExito?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Nuevo reporte") },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        bottomBar = {
            Surface(shadowElevation = 12.dp, color = MaterialTheme.colorScheme.surface) {
                Box(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Button(
                        onClick = { viewModel.enviar(usuario.id, cola) },
                        enabled = !state.enviando,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.widthIn(max = 640.dp).fillMaxWidth().height(56.dp)
                    ) {
                        if (state.enviando) {
                            CircularProgressIndicator(
                                Modifier.size(22.dp), strokeWidth = 2.5.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        } else {
                            Icon(Icons.AutoMirrored.Filled.Send, null, Modifier.size(20.dp))
                            Spacer(Modifier.size(10.dp))
                            Text("Enviar reporte", style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
            }
        }
    ) { padding ->
        Box(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                Modifier.widthIn(max = 640.dp).fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // 1. Categoría
                Seccion(numero = 1, titulo = "¿Qué quieres reportar?") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        OpcionCategoria(
                            valor = "BACHE",
                            subtitulo = "Hoyos o daños en el pavimento",
                            seleccionada = state.categoria == "BACHE",
                            onClick = { viewModel.onCategoria("BACHE") },
                            modifier = Modifier.weight(1f)
                        )
                        OpcionCategoria(
                            valor = "ALUMBRADO",
                            subtitulo = "Lámparas apagadas o dañadas",
                            seleccionada = state.categoria == "ALUMBRADO",
                            onClick = { viewModel.onCategoria("ALUMBRADO") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // 2. Descripción
                Seccion(numero = 2, titulo = "Descríbelo") {
                    OutlinedTextField(
                        value = state.descripcion,
                        onValueChange = viewModel::onDescripcion,
                        placeholder = { Text("Ej. Bache grande frente a la escuela, en el carril derecho") },
                        minLines = 3,
                        shape = MaterialTheme.shapes.medium,
                        supportingText = { Text("${state.descripcion.length}/500") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // 3. Ubicación
                Seccion(numero = 3, titulo = "Ubicación") {
                    val ubicacion = state.ubicacion
                    val verde = colorEstatus("RESUELTO")
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape).background(
                                if (ubicacion != null) verde.fondo else MaterialTheme.colorScheme.surfaceVariant
                            ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (ubicacion != null) Icons.Default.Place else Icons.Default.LocationOff,
                                null,
                                tint = if (ubicacion != null) verde.principal else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(Modifier.size(12.dp))
                        Column(Modifier.weight(1f)) {
                            if (ubicacion != null) {
                                Text("Ubicación obtenida", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "${formatoCoordenada(ubicacion.latitud)}, ${formatoCoordenada(ubicacion.longitud)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                Text("Aún no has obtenido tu ubicación", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Usaremos el GPS para ubicar el reporte en el mapa",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    FilledTonalButton(
                        onClick = solicitarUbicacion,
                        enabled = !buscando,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth().height(48.dp)
                    ) {
                        if (buscando) {
                            CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                            Spacer(Modifier.size(10.dp))
                            Text("Buscando tu ubicación…")
                        } else {
                            Icon(if (ubicacion != null) Icons.Default.Refresh else Icons.Default.MyLocation, null, Modifier.size(18.dp))
                            Spacer(Modifier.size(8.dp))
                            Text(if (ubicacion != null) "Actualizar ubicación" else "Obtener mi ubicación")
                        }
                    }
                }

                // 4. Foto
                Seccion(numero = 4, titulo = "Foto", opcional = true) {
                    val foto = state.foto
                    if (foto != null) {
                        ImagenDeBytes(
                            foto, "Foto del reporte",
                            contentScale = ContentScale.Crop,
                            alturaMaxima = 220.dp,
                            modifier = Modifier.height(220.dp)
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = tomarFoto, modifier = Modifier.weight(1f), shape = MaterialTheme.shapes.medium) {
                                Icon(Icons.Default.AddAPhoto, null, Modifier.size(18.dp))
                                Spacer(Modifier.size(8.dp))
                                Text("Repetir foto")
                            }
                            OutlinedButton(
                                onClick = { viewModel.quitarFoto() },
                                modifier = Modifier.weight(1f),
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f))
                            ) {
                                Icon(Icons.Default.Delete, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.error)
                                Spacer(Modifier.size(8.dp))
                                Text("Quitar", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    } else {
                        // Zona grande para tomar la foto
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.medium)
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.5.dp, MaterialTheme.colorScheme.outline, MaterialTheme.shapes.medium)
                                .clickable(onClick = tomarFoto)
                                .padding(vertical = 28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.AddAPhoto, null, Modifier.size(36.dp), tint = MaterialTheme.colorScheme.primary)
                            Text("Toca para tomar una foto", style = MaterialTheme.typography.titleSmall)
                            Text(
                                "Ayuda a la cuadrilla a encontrar el problema",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                state.error?.let {
                    BannerAviso(
                        Icons.Default.ErrorOutline, it,
                        fondo = MaterialTheme.colorScheme.errorContainer,
                        contenido = MaterialTheme.colorScheme.onErrorContainer
                    )
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

/** Tarjeta de sección numerada del formulario. */
@Composable
private fun Seccion(
    numero: Int,
    titulo: String,
    opcional: Boolean = false,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary),
                    contentAlignment = Alignment.Center
                ) {
                    Text("$numero", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                }
                Spacer(Modifier.size(10.dp))
                Text(titulo, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (opcional) {
                    Text(
                        "Opcional",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            contenido()
        }
    }
}

/** Tarjeta seleccionable grande para elegir la categoría. */
@Composable
private fun OpcionCategoria(
    valor: String,
    subtitulo: String,
    seleccionada: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esquema = MaterialTheme.colorScheme
    Column(
        modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (seleccionada) esquema.primaryContainer else esquema.surface)
            .border(
                width = if (seleccionada) 2.dp else 1.dp,
                color = if (seleccionada) esquema.primary else esquema.outlineVariant,
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(verticalAlignment = Alignment.Top) {
            IconoCategoria(valor, tamano = 44.dp)
            Spacer(Modifier.weight(1f))
            if (seleccionada) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Seleccionada", tint = esquema.primary)
            }
        }
        Text(etiquetaCategoria(valor), style = MaterialTheme.typography.titleMedium)
        Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = esquema.onSurfaceVariant)
    }
}
