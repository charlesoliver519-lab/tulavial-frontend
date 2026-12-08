@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.TrackChanges
import androidx.compose.material.icons.filled.Whatshot
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.model.UsuarioDto
import com.example.ui.theme.DegradadoMarca

/** Acción navegable que se muestra como tarjeta grande. */
private class Accion(
    val titulo: String,
    val descripcion: String,
    val icono: ImageVector,
    val destacada: Boolean = false,
    val onClick: () -> Unit
)

/** Función del rol (informativa, no navegable). */
private class Funcion(val icono: ImageVector, val texto: String)

@Composable
private fun RoleScaffold(
    titulo: String,
    usuario: UsuarioDto,
    iconoRol: ImageVector,
    acciones: List<Accion>,
    funciones: List<Funcion>,
    onLogout: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
    ) {
        Cabecera(titulo, usuario, iconoRol, onLogout)

        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                Modifier
                    .widthIn(max = 720.dp)
                    .fillMaxWidth()
                    .padding(20.dp)
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (acciones.isNotEmpty()) {
                    Text("¿Qué quieres hacer hoy?", style = MaterialTheme.typography.titleLarge)
                    acciones.forEach { TarjetaAccion(it) }
                    Spacer(Modifier.height(8.dp))
                }

                Text("Tus herramientas", style = MaterialTheme.typography.titleMedium)
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                ) {
                    funciones.forEachIndexed { i, f ->
                        if (i > 0) HorizontalDivider(Modifier.padding(start = 64.dp), color = MaterialTheme.colorScheme.outlineVariant)
                        Row(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Box(
                                Modifier.size(32.dp).clip(RoundedCornerShape(10.dp))
                                    .background(MaterialTheme.colorScheme.tertiaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(f.icono, null, Modifier.size(18.dp), tint = MaterialTheme.colorScheme.onTertiaryContainer)
                            }
                            Text(f.texto, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }

                Spacer(Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onLogout,
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Icon(Icons.Default.PowerSettingsNew, null, Modifier.size(18.dp))
                    Spacer(Modifier.size(8.dp))
                    Text("Cerrar sesión")
                }
            }
        }
    }
}

@Composable
private fun Cabecera(titulo: String, usuario: UsuarioDto, iconoRol: ImageVector, onLogout: () -> Unit) {
    val nombre = usuario.nombre.trim()
    val primerNombre = nombre.substringBefore(' ').ifBlank { nombre }
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(DegradadoMarca),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .widthIn(max = 720.dp)
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(start = 20.dp, end = 8.dp, top = 12.dp, bottom = 28.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.22f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        (nombre.firstOrNull() ?: '?').uppercase(),
                        style = MaterialTheme.typography.titleLarge,
                        color = Color.White
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onLogout) {
                    Icon(Icons.Default.PowerSettingsNew, contentDescription = "Cerrar sesión", tint = Color.White)
                }
            }
            Spacer(Modifier.height(16.dp))
            Text("Hola, $primerNombre", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(titulo, style = MaterialTheme.typography.bodyLarge, color = Color.White.copy(alpha = 0.85f))
            Spacer(Modifier.height(12.dp))
            Row(
                Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.18f))
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(iconoRol, null, Modifier.size(16.dp), tint = Color.White)
                Text(usuario.rol, style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
        }
    }
}

@Composable
private fun TarjetaAccion(accion: Accion) {
    val destacada = accion.destacada
    Card(
        onClick = accion.onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = if (destacada) Color.Transparent else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (destacada) 6.dp else 1.dp)
    ) {
        val textoColor = if (destacada) Color.White else MaterialTheme.colorScheme.onSurface
        val secundario = if (destacada) Color.White.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
        Row(
            Modifier
                .fillMaxWidth()
                .then(if (destacada) Modifier.background(DegradadoMarca) else Modifier)
                .padding(horizontal = 18.dp, vertical = if (destacada) 24.dp else 18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                Modifier
                    .size(if (destacada) 56.dp else 48.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        if (destacada) Color.White.copy(alpha = 0.2f) else MaterialTheme.colorScheme.primaryContainer
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    accion.icono, null,
                    Modifier.size(28.dp),
                    tint = if (destacada) Color.White else MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Column(Modifier.weight(1f)) {
                Text(
                    accion.titulo,
                    style = if (destacada) MaterialTheme.typography.titleLarge else MaterialTheme.typography.titleMedium,
                    color = textoColor
                )
                Text(accion.descripcion, style = MaterialTheme.typography.bodyMedium, color = secundario)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = secundario)
        }
    }
}

// ---------- Pantallas por rol (firmas sin cambios) ----------

@Composable
fun CiudadanoScreen(
    usuario: UsuarioDto,
    onLogout: () -> Unit,
    onCrearReporte: () -> Unit,
    onMisReportes: () -> Unit,
    onMapa: () -> Unit
) = RoleScaffold(
    titulo = "Inicio del ciudadano",
    usuario = usuario,
    iconoRol = Icons.Default.Person,
    acciones = listOf(
        Accion(
            "Reportar un problema", "Bache o falla de alumbrado en 30 segundos",
            Icons.Default.AddLocationAlt, destacada = true, onClick = onCrearReporte
        ),
        Accion("Mis reportes", "Consulta el estatus de lo que reportaste", Icons.Default.Description, onClick = onMisReportes),
        Accion("Ver mapa", "Reportes cerca de ti", Icons.Default.Map, onClick = onMapa)
    ),
    funciones = listOf(
        Funcion(Icons.Default.AddLocationAlt, "Reportar bache o falla de alumbrado"),
        Funcion(Icons.Default.Description, "Ver mis reportes"),
        Funcion(Icons.Default.TrackChanges, "Consultar estatus")
    ),
    onLogout = onLogout
)

@Composable
fun AdministradorScreen(
    usuario: UsuarioDto,
    onLogout: () -> Unit,
    onMapa: (() -> Unit)? = null
) = RoleScaffold(
    titulo = "Panel administrativo",
    usuario = usuario,
    iconoRol = Icons.Default.AdminPanelSettings,
    acciones = listOfNotNull(
        onMapa?.let { Accion("Ver mapa", "Todos los reportes de la ciudad", Icons.Default.Map, destacada = true, onClick = it) }
    ),
    funciones = listOf(
        Funcion(Icons.Default.Whatshot, "Mapa de calor de reportes"),
        Funcion(Icons.Default.PriorityHigh, "Priorización de reportes"),
        Funcion(Icons.Default.Sync, "Cambiar estatus")
    ),
    onLogout = onLogout
)

@Composable
fun SupervisorScreen(
    usuario: UsuarioDto,
    onLogout: () -> Unit,
    onMapa: (() -> Unit)? = null
) = RoleScaffold(
    titulo = "Vista del supervisor",
    usuario = usuario,
    iconoRol = Icons.Default.Engineering,
    acciones = listOfNotNull(
        onMapa?.let { Accion("Ver mapa", "Reportes asignados a tu cuadrilla", Icons.Default.Map, destacada = true, onClick = it) }
    ),
    funciones = listOf(
        Funcion(Icons.Default.Groups, "Reportes asignados a la cuadrilla"),
        Funcion(Icons.Default.CloudUpload, "Subir evidencia de reparación")
    ),
    onLogout = onLogout
)
