package com.example.ui.mapa

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.data.model.ReporteDto

@Composable
expect fun MapaReportes(reportes: List<ReporteDto>, modifier: Modifier = Modifier)