package com.example.ui.mapa

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.model.ReporteDto
import com.example.ui.reportes.etiquetaCategoria
import com.example.ui.reportes.etiquetaEstatus
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

private val TULANCINGO = GeoPoint(20.0833, -98.3667)

private fun colorPorEstatus(estatus: String): Int = when (estatus) {
    "PENDIENTE" -> Color.rgb(211, 47, 47)
    "EN_REVISION" -> Color.rgb(245, 124, 0)
    "EN_REPARACION" -> Color.rgb(25, 118, 210)
    "RESUELTO" -> Color.rgb(56, 142, 60)
    else -> Color.GRAY
}

@Composable
actual fun MapaReportes(reportes: List<ReporteDto>, modifier: Modifier) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val mapView = remember {
        // OpenStreetMap exige identificar la app al pedir los mosaicos del mapa
        Configuration.getInstance().userAgentValue = context.packageName
        MapView(context).apply {
            setTileSource(TileSourceFactory.MAPNIK)
            setMultiTouchControls(true)
            controller.setZoom(13.0)
            controller.setCenter(TULANCINGO)
        }
    }

    DisposableEffect(lifecycleOwner, mapView) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observador)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observador)
            mapView.onDetach()
        }
    }

    // Al llegar los reportes, el mapa se centra en el más reciente
    LaunchedEffect(reportes) {
        reportes.firstOrNull()?.let {
            mapView.controller.setZoom(15.0)
            mapView.controller.animateTo(GeoPoint(it.latitud, it.longitud))
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier,
        update = { mapa ->
            mapa.overlays.clear()
            reportes.forEach { r ->
                val punto = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(colorPorEstatus(r.estatus))
                    setStroke(4, Color.WHITE)
                    setSize(48, 48)
                }
                val marcador = Marker(mapa).apply {
                    position = GeoPoint(r.latitud, r.longitud)
                    title = "#${r.id} · ${etiquetaCategoria(r.categoria)}"
                    snippet = "${etiquetaEstatus(r.estatus)} — ${r.descripcion.take(60)}"
                    icon = punto
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_CENTER)
                }
                mapa.overlays.add(marcador)
            }
            mapa.invalidate()
        }
    )
}