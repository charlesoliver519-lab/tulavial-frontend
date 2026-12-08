package com.example.ui.reportes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ReporteDto
import com.example.data.repository.ReporteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GestionUiState(
    val cargando: Boolean = false,
    val reportes: List<ReporteDto> = emptyList(),
    val error: String? = null,
    val actualizandoId: Int? = null
)

class GestionReportesViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(GestionUiState())
    val state: StateFlow<GestionUiState> = _state.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            repository.todos()
                .onSuccess { lista -> _state.update { it.copy(cargando = false, reportes = lista) } }
                .onFailure { e -> _state.update { it.copy(cargando = false, error = e.message) } }
        }
    }

    fun mostrarError(mensaje: String) = _state.update { it.copy(error = mensaje) }

    fun cambiarEstatus(id: Int, nuevo: String, evidencia: ByteArray? = null) {
        viewModelScope.launch {
            _state.update { it.copy(actualizandoId = id, error = null) }

            // Primero se sube la evidencia; si falla, el estatus no cambia
            if (evidencia != null) {
                val subida = repository.subirImagen(id, "evidencia", evidencia)
                if (subida.isFailure) {
                    _state.update { it.copy(actualizandoId = null, error = subida.exceptionOrNull()?.message) }
                    return@launch
                }
            }

            repository.cambiarEstatus(id, nuevo)
                .onSuccess {
                    _state.update { s ->
                        s.copy(
                            actualizandoId = null,
                            reportes = s.reportes.map { r ->
                                if (r.id == id) {
                                    r.copy(estatus = nuevo, tieneEvidencia = r.tieneEvidencia || evidencia != null)
                                } else r
                            }
                        )
                    }
                }
                .onFailure { e -> _state.update { it.copy(actualizandoId = null, error = e.message) } }
        }
    }
}