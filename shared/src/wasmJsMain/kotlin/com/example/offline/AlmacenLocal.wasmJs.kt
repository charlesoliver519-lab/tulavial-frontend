package com.example.offline

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberAlmacenLocal(): AlmacenLocal = remember {
    val datos = mutableMapOf<String, String>()
    object : AlmacenLocal {
        override fun leer(clave: String): String? = datos[clave]
        override fun guardar(clave: String, valor: String) { datos[clave] = valor }
    }
}