package com.example.ui.reportes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.UsuarioDto
import com.example.sensors.location.UbicacionEstado
import com.example.sensors.location.rememberSolicitarUbicacion

@Composable
fun CrearReporteScreen(
    usuario: UsuarioDto,
    onVolver: () -> Unit,
    viewModel: CrearReporteViewModel = viewModel { CrearReporteViewModel() }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var buscando by remember { mutableStateOf(false) }

    val solicitarUbicacion = rememberSolicitarUbicacion { estado ->
        buscando = estado == UbicacionEstado.Buscando
        when (estado) {
            is UbicacionEstado.Obtenida -> viewModel.onUbicacion(estado.ubicacion)
            UbicacionEstado.PermisoDenegado ->
                viewModel.onErrorUbicacion("Permiso de ubicación denegado. Actívalo en Ajustes del teléfono.")
            is UbicacionEstado.Error -> viewModel.onErrorUbicacion(estado.mensaje)
            else -> Unit
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Nuevo reporte", style = MaterialTheme.typography.headlineMedium)

        Text("Categoría", style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("BACHE", "ALUMBRADO").forEach { valor ->
                if (state.categoria == valor) {
                    Button(onClick = { viewModel.onCategoria(valor) }) { Text(etiquetaCategoria(valor)) }
                } else {
                    OutlinedButton(onClick = { viewModel.onCategoria(valor) }) { Text(etiquetaCategoria(valor)) }
                }
            }
        }

        OutlinedTextField(
            value = state.descripcion,
            onValueChange = viewModel::onDescripcion,
            label = { Text("Descripción") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        Text("Ubicación", style = MaterialTheme.typography.titleMedium)
        val ubicacion = state.ubicacion
        if (ubicacion != null) {
            Text("Latitud: ${ubicacion.latitud}")
            Text("Longitud: ${ubicacion.longitud}")
        } else {
            Text("Aún no has obtenido tu ubicación.")
        }
        OutlinedButton(onClick = solicitarUbicacion, enabled = !buscando) {
            if (buscando) {
                CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
            } else {
                Text("Obtener mi ubicación")
            }
        }

        state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        state.mensajeExito?.let { Text(it, color = MaterialTheme.colorScheme.primary) }

        Button(
            onClick = { viewModel.enviar(usuario.id) },
            enabled = !state.enviando,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.enviando) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
            } else {
                Text("Enviar reporte")
            }
        }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}