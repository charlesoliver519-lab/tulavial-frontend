package com.example.ui.mapa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ReporteDto
import com.example.data.repository.ReporteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MapaUiState(
    val cargando: Boolean = true,
    val reportes: List<ReporteDto> = emptyList(),
    val error: String? = null
)

class MapaViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(MapaUiState())
    val state: StateFlow<MapaUiState> = _state.asStateFlow()

    /** usuarioId = null → todos los reportes. estatusVisibles = null → sin filtro. */
    fun cargar(usuarioId: Int?, estatusVisibles: Set<String>?) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            val resultado = if (usuarioId != null) repository.misReportes(usuarioId) else repository.todos()
            resultado
                .onSuccess { lista ->
                    val filtrada = if (estatusVisibles == null) lista else lista.filter { it.estatus in estatusVisibles }
                    _state.update { it.copy(cargando = false, reportes = filtrada) }
                }
                .onFailure { e -> _state.update { it.copy(cargando = false, error = e.message) } }
        }
    }
}