package com.example.notifications

import androidx.compose.runtime.Composable

@Composable
actual fun rememberNotificador(): Notificador =
    Notificador(mostrar = { _, _, _ -> }, pedirPermiso = { })