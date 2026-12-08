package com.example.offline

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberAlmacenLocal(): AlmacenLocal {
    val app = LocalContext.current.applicationContext
    return remember(app) {
        val prefs = app.getSharedPreferences("tulavial_local", Context.MODE_PRIVATE)
        object : AlmacenLocal {
            override fun leer(clave: String): String? = prefs.getString(clave, null)
            override fun guardar(clave: String, valor: String) {
                prefs.edit().putString(clave, valor).apply()
            }
        }
    }
}