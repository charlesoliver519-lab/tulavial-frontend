package com.example.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.UsuarioDto
import com.example.sensors.location.UbicacionCard

@Composable
private fun RoleScaffold(
    titulo: String,
    usuario: UsuarioDto,
    funciones: List<String>,
    onLogout: () -> Unit,
    extra: @Composable ColumnScope.() -> Unit = {}
) {
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(titulo, style = MaterialTheme.typography.headlineMedium)
        Text("Sesión: ${usuario.nombre} (${usuario.rol})")
        HorizontalDivider()
        funciones.forEach { Text("• $it") }
        extra()
        Spacer(Modifier.weight(1f))
        OutlinedButton(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Cerrar sesión") }
    }
}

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
    funciones = listOf("Reportar bache o falla de alumbrado", "Ver mis reportes", "Consultar estatus"),
    onLogout = onLogout,
    extra = {
        Button(onClick = onCrearReporte, modifier = Modifier.fillMaxWidth()) {
            Text("Reportar bache o falla de alumbrado")
        }
        OutlinedButton(onClick = onMisReportes, modifier = Modifier.fillMaxWidth()) {
            Text("Mis reportes")
        }
        OutlinedButton(onClick = onMapa, modifier = Modifier.fillMaxWidth()) {
            Text("Ver mapa")
        }
    }
)

@Composable
fun AdministradorScreen(
    usuario: UsuarioDto,
    onLogout: () -> Unit,
    onMapa: (() -> Unit)? = null
) = RoleScaffold(
    titulo = "Panel administrativo",
    usuario = usuario,
    funciones = listOf("Mapa de calor de reportes", "Priorización de reportes", "Cambiar estatus"),
    onLogout = onLogout,
    extra = {
        if (onMapa != null) {
            OutlinedButton(onClick = onMapa, modifier = Modifier.fillMaxWidth()) {
                Text("Ver mapa")
            }
        }
    }
)

@Composable
fun SupervisorScreen(
    usuario: UsuarioDto,
    onLogout: () -> Unit,
    onMapa: (() -> Unit)? = null
) = RoleScaffold(
    titulo = "Vista del supervisor",
    usuario = usuario,
    funciones = listOf("Reportes asignados a la cuadrilla", "Subir evidencia de reparación"),
    onLogout = onLogout,
    extra = {
        if (onMapa != null) {
            OutlinedButton(onClick = onMapa, modifier = Modifier.fillMaxWidth()) {
                Text("Ver mapa")
            }
        }
    }
)