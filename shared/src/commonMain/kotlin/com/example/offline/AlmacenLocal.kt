package com.example.offline

import androidx.compose.runtime.Composable

/** Almacenamiento clave-valor persistente en el dispositivo. */
interface AlmacenLocal {
    fun leer(clave: String): String?
    fun guardar(clave: String, valor: String)
}

@Composable
expect fun rememberAlmacenLocal(): AlmacenLocal