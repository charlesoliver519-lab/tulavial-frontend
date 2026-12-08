package com.example.notifications

import androidx.compose.runtime.Composable

/** mostrar(id, título, texto) lanza la notificación; pedirPermiso() solicita el permiso si hace falta. */
class Notificador(
    val mostrar: (Int, String, String) -> Unit,
    val pedirPermiso: () -> Unit
)

@Composable
expect fun rememberNotificador(): Notificador