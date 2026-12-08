package com.example.data.remote

import com.example.data.model.ReporteDto
import com.example.data.model.ReporteRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.http.isSuccess
import com.example.data.model.EstatusRequest
import io.ktor.client.request.put

class ApiException(mensaje: String) : Exception(mensaje)

class ReporteApi(private val client: HttpClient = ApiClient.http) {

    suspend fun crear(request: ReporteRequest): ReporteDto {
        val respuesta = client.post("${baseUrl()}/reportes") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        if (!respuesta.status.isSuccess()) {
            throw ApiException("El servidor rechazó el reporte (${respuesta.status.value})")
        }
        return respuesta.body()
    }

    suspend fun misReportes(usuarioId: Int): List<ReporteDto> {
        val respuesta = client.get("${baseUrl()}/reportes") {
            parameter("usuarioId", usuarioId)
        }
        if (!respuesta.status.isSuccess()) {
            throw ApiException("No se pudieron cargar los reportes (${respuesta.status.value})")
        }
        return respuesta.body()
    }

    suspend fun todos(): List<ReporteDto> {
        val respuesta = client.get("${baseUrl()}/reportes")
        if (!respuesta.status.isSuccess()) {
            throw ApiException("No se pudieron cargar los reportes (${respuesta.status.value})")
        }
        return respuesta.body()
    }

    suspend fun cambiarEstatus(id: Int, estatus: String) {
        val respuesta = client.put("${baseUrl()}/reportes/$id/estatus") {
            contentType(ContentType.Application.Json)
            setBody(EstatusRequest(estatus))
        }
        if (!respuesta.status.isSuccess()) {
            throw ApiException("No se pudo cambiar el estatus (${respuesta.status.value})")
        }
    }

    suspend fun subirImagen(id: Int, tipo: String, bytes: ByteArray) {
        val respuesta = client.post("${baseUrl()}/reportes/$id/$tipo") {
            contentType(ContentType.Image.JPEG)
            setBody(bytes)
        }
        if (!respuesta.status.isSuccess()) {
            throw ApiException("No se pudo subir la imagen (${respuesta.status.value})")
        }
    }

    suspend fun imagen(id: Int, tipo: String): ByteArray {
        val respuesta = client.get("${baseUrl()}/reportes/$id/$tipo")
        if (!respuesta.status.isSuccess()) {
            throw ApiException("No se pudo cargar la imagen (${respuesta.status.value})")
        }
        return respuesta.body()
    }
}