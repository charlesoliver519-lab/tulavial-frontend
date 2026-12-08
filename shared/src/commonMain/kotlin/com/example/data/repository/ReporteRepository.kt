package com.example.data.repository

import com.example.data.model.ReporteRequest
import com.example.data.remote.ApiException
import com.example.data.remote.ReporteApi

class ReporteRepository(private val api: ReporteApi = ReporteApi()) {

    private suspend inline fun <T> llamar(bloque: () -> T): Result<T> = try {
        Result.success(bloque())
    } catch (e: ApiException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(Exception("No se pudo conectar con el servidor"))
    }

    suspend fun crear(request: ReporteRequest) = llamar { api.crear(request) }
    suspend fun misReportes(usuarioId: Int) = llamar { api.misReportes(usuarioId) }
    suspend fun todos() = llamar { api.todos() }
    suspend fun cambiarEstatus(id: Int, estatus: String) = llamar { api.cambiarEstatus(id, estatus) }

    suspend fun subirImagen(id: Int, tipo: String, bytes: ByteArray) = llamar { api.subirImagen(id, tipo, bytes) }

    suspend fun imagen(id: Int, tipo: String) = llamar { api.imagen(id, tipo) }
}