package com.example.ui.mapa

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.ReporteDto

@Composable
actual fun MapaReportes(reportes: List<ReporteDto>, modifier: Modifier) {
    Column(modifier.padding(16.dp)) {
        Text("El mapa solo está disponible en la app Android por ahora.")
        reportes.forEach { Text("#${it.id} · ${it.latitud}, ${it.longitud}") }
    }
}