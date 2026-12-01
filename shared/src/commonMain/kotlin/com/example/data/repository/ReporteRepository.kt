package com.example.data.repository

import com.example.data.model.ReporteDto
import com.example.data.model.ReporteRequest
import com.example.data.remote.ApiException
import com.example.data.remote.ReporteApi

class ReporteRepository(private val api: ReporteApi = ReporteApi()) {

    suspend fun crear(request: ReporteRequest): Result<ReporteDto> = try {
        Result.success(api.crear(request))
    } catch (e: ApiException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(Exception("No se pudo conectar con el servidor"))
    }

    suspend fun misReportes(usuarioId: Int): Result<List<ReporteDto>> = try {
        Result.success(api.misReportes(usuarioId))
    } catch (e: ApiException) {
        Result.failure(e)
    } catch (e: Exception) {
        Result.failure(Exception("No se pudo conectar con el servidor"))
    }
}