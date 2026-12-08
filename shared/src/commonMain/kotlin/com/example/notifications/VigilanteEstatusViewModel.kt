package com.example.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ReporteDto
import com.example.data.repository.ReporteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class VigilanteEstatusViewModel(
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private var job: Job? = null
    private var usuarioActual: Int? = null

    /** Consulta los reportes del usuario cada 15 s y avisa cuando cambia el estatus de alguno. */
    fun iniciar(usuarioId: Int, alCambiar: (ReporteDto) -> Unit) {
        if (usuarioActual == usuarioId && job?.isActive == true) return  // ya está vigilando
        detener()
        usuarioActual = usuarioId

        job = viewModelScope.launch {
            var conocidos: Map<Int, String>? = null
            while (isActive) {
                repository.misReportes(usuarioId).onSuccess { lista ->
                    val previos = conocidos
                    if (previos != null) {
                        lista.forEach { r ->
                            val antes = previos[r.id]
                            if (antes != null && antes != r.estatus) alCambiar(r)
                        }
                    }
                    conocidos = lista.associate { it.id to it.estatus }
                }
                delay(15_000)
            }
        }
    }

    fun detener() {
        job?.cancel()
        job = null
        usuarioActual = null
    }
}