package com.example

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.domain.Rol
import com.example.navigation.Screen
import com.example.notifications.VigilanteEstatusViewModel
import com.example.notifications.rememberNotificador
import com.example.offline.*
import com.example.ui.home.*
import com.example.ui.login.LoginScreen
import com.example.ui.mapa.MapaReportesScreen
import com.example.ui.reportes.CrearReporteScreen
import com.example.ui.reportes.GestionReportesScreen
import com.example.ui.reportes.MisReportesScreen
import com.example.ui.reportes.etiquetaEstatus
import com.example.ui.theme.TulaVialTheme

@Composable
fun App() {
    TulaVialTheme {
        Surface {
            var screen by remember { mutableStateOf<Screen>(Screen.Login) }
            val notificador = rememberNotificador()
            val vigilante = viewModel { VigilanteEstatusViewModel() }
            val almacen = rememberAlmacenLocal()
            val cola = remember { ColaReportes(almacen) }
            val sincronizador = viewModel { SincronizadorViewModel(cola) }

            val logout = {
                vigilante.detener()
                screen = Screen.Login
            }

            when (val s = screen) {
                Screen.Login -> LoginScreen(onLoginExitoso = { usuario ->
                    screen = when (Rol.from(usuario.rol)) {
                        Rol.ADMINISTRADOR -> Screen.Administrador(usuario)
                        Rol.SUPERVISOR -> Screen.Supervisor(usuario)
                        else -> Screen.Ciudadano(usuario)
                    }
                })
                is Screen.Ciudadano -> {
                    LaunchedEffect(s.usuario.id) {
                        notificador.pedirPermiso()
                        vigilante.iniciar(s.usuario.id) { reporte ->
                            val texto = if (reporte.estatus == "RESUELTO") {
                                "¡Tu reporte #${reporte.id} fue resuelto!"
                            } else {
                                "Tu reporte #${reporte.id} pasó a: ${etiquetaEstatus(reporte.estatus)}"
                            }
                            notificador.mostrar(reporte.id, "TulaVial", texto)
                        }
                        sincronizador.iniciar { idServidor ->
                            notificador.mostrar(
                                100000 + idServidor,
                                "TulaVial",
                                "Tu reporte #$idServidor guardado sin conexión ya se envió."
                            )
                        }
                    }

                    CiudadanoScreen(
                        usuario = s.usuario,
                        onLogout = logout,
                        onCrearReporte = { screen = Screen.CrearReporte(s.usuario) },
                        onMisReportes = { screen = Screen.MisReportes(s.usuario) },
                        onMapa = {
                            screen = Screen.Mapa(
                                usuarioId = s.usuario.id,
                                estatusVisibles = null,
                                volverA = s
                            )
                        }
                    )
                }
                is Screen.CrearReporte -> CrearReporteScreen(
                    usuario = s.usuario,
                    cola = cola,
                    onVolver = { screen = Screen.Ciudadano(s.usuario) }
                )
                is Screen.MisReportes -> MisReportesScreen(
                    usuario = s.usuario,
                    cola = cola,
                    onVolver = { screen = Screen.Ciudadano(s.usuario) }
                )
                is Screen.Administrador -> GestionReportesScreen(
                    titulo = "Panel de administración",
                    usuario = s.usuario,
                    estatusVisibles = null,
                    estatusPermitidos = listOf("EN_REVISION", "EN_REPARACION", "RESUELTO"),
                    estatusConEvidencia = emptySet(),
                    onMapa = {
                        screen = Screen.Mapa(
                            usuarioId = null,
                            estatusVisibles = null,
                            volverA = s
                        )
                    },
                    onLogout = logout
                )
                is Screen.Supervisor -> GestionReportesScreen(
                    titulo = "Vista del supervisor",
                    usuario = s.usuario,
                    estatusVisibles = setOf("EN_REPARACION"),
                    estatusPermitidos = listOf("RESUELTO"),
                    estatusConEvidencia = setOf("RESUELTO"),
                    onMapa = {
                        screen = Screen.Mapa(
                            usuarioId = null,
                            estatusVisibles = setOf("EN_REPARACION"),
                            volverA = s
                        )
                    },
                    onLogout = logout
                )
                is Screen.Mapa -> MapaReportesScreen(
                    usuarioId = s.usuarioId,
                    estatusVisibles = s.estatusVisibles,
                    onVolver = { screen = s.volverA }
                )
            }
        }
    }
}