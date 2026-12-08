package com.example.offline

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.remote.ApiException
import com.example.data.repository.ReporteRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class SincronizadorViewModel(
    private val cola: ColaReportes,
    private val repository: ReporteRepository = ReporteRepository()
) : ViewModel() {

    private var job: Job? = null

    /** Cada 10 s intenta enviar los reportes guardados. alEnviar recibe el id asignado por el servidor. */
    fun iniciar(alEnviar: (Int) -> Unit) {
        if (job?.isActive == true) return
        job = viewModelScope.launch {
            while (isActive) {
                enviarPendientes(alEnviar)
                delay(10_000)
            }
        }
    }

    private suspend fun enviarPendientes(alEnviar: (Int) -> Unit) {
        while (true) {
            val siguiente = cola.pendientes.value.firstOrNull() ?: return
            val resultado = repository.crear(siguiente.solicitud)
            val creado = resultado.getOrNull()
            if (creado != null) {
                cola.foto(siguiente)?.let { repository.subirImagen(creado.id, "foto", it) }
                cola.quitar(siguiente.idLocal)
                alEnviar(creado.id)
            } else if (resultado.exceptionOrNull() is ApiException) {
                // El servidor lo rechazó: reintentar no ayuda y bloquearía a los demás
                cola.quitar(siguiente.idLocal)
            } else {
                return  // sin conexión: se reintenta en la siguiente vuelta
            }
        }
    }
}