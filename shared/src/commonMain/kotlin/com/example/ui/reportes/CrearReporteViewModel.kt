package com.example.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ReporteRequest
import com.example.data.repository.ReporteRepository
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

    fun enviar(usuarioId: Int) {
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
            repository.crear(
                ReporteRequest(
                    usuarioId = usuarioId,
                    categoria = actual.categoria,
                    descripcion = actual.descripcion.trim(),
                    latitud = ubicacion.latitud,
                    longitud = ubicacion.longitud
                )
            )
                .onSuccess { creado ->
                    _state.value = CrearReporteUiState(mensajeExito = "Reporte #${creado.id} enviado")
                }
                .onFailure { e ->
                    _state.update { it.copy(enviando = false, error = e.message) }
                }
        }
    }
}