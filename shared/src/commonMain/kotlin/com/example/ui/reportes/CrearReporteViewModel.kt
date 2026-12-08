package com.example.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ReporteRequest
import com.example.data.remote.ApiException
import com.example.data.repository.ReporteRepository
import com.example.offline.ColaReportes
import com.example.sensors.location.Ubicacion
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CrearReporteUiState(
    val categoria: String = "BACHE",
    val descripcion: String = "",
    val ubicacion: Ubicacion? = null,
    val foto: ByteArray? = null,
    val enviando: Boolean = false,
    val error: String? = null,
    val mensajeExito: String? = null
)

class CrearReporteViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(CrearReporteUiState())
    val state: StateFlow<CrearReporteUiState> = _state.asStateFlow()

    fun onCategoria(valor: String) =
        _state.update { it.copy(categoria = valor, error = null, mensajeExito = null) }

    fun onDescripcion(valor: String) =
        _state.update { it.copy(descripcion = valor.take(500), error = null, mensajeExito = null) }

    fun onUbicacion(ubicacion: Ubicacion) =
        _state.update { it.copy(ubicacion = ubicacion, error = null) }

    fun onErrorUbicacion(mensaje: String) =
        _state.update { it.copy(error = mensaje) }

    fun onFoto(bytes: ByteArray) =
        _state.update { it.copy(foto = bytes, error = null, mensajeExito = null) }

    fun quitarFoto() = _state.update { it.copy(foto = null) }

    fun onErrorFoto(mensaje: String) =
        _state.update { it.copy(error = mensaje) }

    fun enviar(usuarioId: Int, cola: ColaReportes) {
        val actual = _state.value
        val ubicacion = actual.ubicacion
        if (actual.descripcion.isBlank()) {
            _state.update { it.copy(error = "Escribe una descripción") }
            return
        }
        if (ubicacion == null) {
            _state.update { it.copy(error = "Obtén tu ubicación antes de enviar") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(enviando = true, error = null, mensajeExito = null) }

            val solicitud = ReporteRequest(
                usuarioId = usuarioId,
                categoria = actual.categoria,
                descripcion = actual.descripcion.trim(),
                latitud = ubicacion.latitud,
                longitud = ubicacion.longitud
            )
            val creado = repository.crear(solicitud).getOrElse { e ->
                if (e is ApiException) {
                    _state.update { it.copy(enviando = false, error = e.message) }
                } else {
                    // Sin conexión: se guarda en el teléfono y se envía después
                    cola.agregar(solicitud, actual.foto)
                    _state.value = CrearReporteUiState(
                        mensajeExito = "Sin conexión: el reporte se guardó y se enviará cuando haya internet"
                    )
                }
                return@launch
            }

            // La foto se sube después, con el id que devolvió el servidor
            val foto = actual.foto
            var aviso = ""
            if (foto != null && repository.subirImagen(creado.id, "foto", foto).isFailure) {
                aviso = " (la foto no se pudo subir)"
            }
            _state.value = CrearReporteUiState(mensajeExito = "Reporte #${creado.id} enviado$aviso")
        }
    }
}