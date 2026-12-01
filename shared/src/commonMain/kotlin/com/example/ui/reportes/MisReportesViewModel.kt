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

data class MisReportesUiState(
    val cargando: Boolean = false,
    val reportes: List<ReporteDto> = emptyList(),
    val error: String? = null
)

class MisReportesViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private val _state = MutableStateFlow(MisReportesUiState())
    val state: StateFlow<MisReportesUiState> = _state.asStateFlow()

    fun cargar(usuarioId: Int) {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            repository.misReportes(usuarioId)
                .onSuccess { lista -> _state.update { it.copy(cargando = false, reportes = lista) } }
                .onFailure { e -> _state.update { it.copy(cargando = false, error = e.message) } }
        }
    }
}