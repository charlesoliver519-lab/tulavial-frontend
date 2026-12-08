package com.example.navigation

import com.example.data.model.UsuarioDto

sealed interface Screen {
    data object Login : Screen
    data class Ciudadano(val usuario: UsuarioDto) : Screen
    data class Administrador(val usuario: UsuarioDto) : Screen
    data class Supervisor(val usuario: UsuarioDto) : Screen

    data class CrearReporte(val usuario: UsuarioDto) : Screen

    data class MisReportes(val usuario: UsuarioDto) : Screen

    data class Mapa(
        val usuarioId: Int?,
        val estatusVisibles: Set<String>?,
        val volverA: Screen
    ) : Screen
}