package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import com.example.domain.Rol
import com.example.navigation.Screen
import com.example.ui.home.*
import com.example.ui.login.LoginScreen
import com.example.ui.reportes.CrearReporteScreen
import com.example.ui.reportes.GestionReportesScreen
import com.example.ui.reportes.MisReportesScreen

@Composable
fun App() {
    MaterialTheme {
        Surface {
            var screen by remember { mutableStateOf<Screen>(Screen.Login) }
            val logout = { screen = Screen.Login }

            when (val s = screen) {
                Screen.Login -> LoginScreen(onLoginExitoso = { usuario ->
                    screen = when (Rol.from(usuario.rol)) {
                        Rol.ADMINISTRADOR -> Screen.Administrador(usuario)
                        Rol.SUPERVISOR -> Screen.Supervisor(usuario)
                        else -> Screen.Ciudadano(usuario)
                    }
                })
                is Screen.Ciudadano -> CiudadanoScreen(
                    usuario = s.usuario,
                    onLogout = logout,
                    onCrearReporte = { screen = Screen.CrearReporte(s.usuario) },
                    onMisReportes = { screen = Screen.MisReportes(s.usuario) }
                )
                is Screen.CrearReporte -> CrearReporteScreen(
                    usuario = s.usuario,
                    onVolver = { screen = Screen.Ciudadano(s.usuario) }
                )
                is Screen.MisReportes -> MisReportesScreen(
                    usuario = s.usuario,
                    onVolver = { screen = Screen.Ciudadano(s.usuario) }
                )
                is Screen.Administrador -> GestionReportesScreen(
                    titulo = "Panel de administración",
                    usuario = s.usuario,
                    estatusVisibles = null,
                    estatusPermitidos = listOf("EN_REVISION", "EN_REPARACION", "RESUELTO"),
                    onLogout = logout
                )
                is Screen.Supervisor -> GestionReportesScreen(
                    titulo = "Vista del supervisor",
                    usuario = s.usuario,
                    estatusVisibles = setOf("EN_REPARACION"),
                    estatusPermitidos = listOf("RESUELTO"),
                    onLogout = logout
                )
            }
        }
    }
}