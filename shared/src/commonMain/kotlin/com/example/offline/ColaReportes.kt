package com.example.offline

import com.example.data.model.ReporteRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.io.encoding.Base64
import kotlin.io.encoding.ExperimentalEncodingApi

@Serializable
data class ReportePendiente(
    val idLocal: Long,
    val solicitud: ReporteRequest,
    val fotoBase64: String? = null
)

@OptIn(ExperimentalEncodingApi::class)
class ColaReportes(private val almacen: AlmacenLocal) {

    private val json = Json { ignoreUnknownKeys = true }
    private val _pendientes = MutableStateFlow(leer())
    val pendientes: StateFlow<List<ReportePendiente>> = _pendientes.asStateFlow()

    private fun leer(): List<ReportePendiente> =
        almacen.leer(CLAVE)
            ?.let { runCatching { json.decodeFromString<List<ReportePendiente>>(it) }.getOrNull() }
            ?: emptyList()

    private fun guardar(lista: List<ReportePendiente>) {
        almacen.guardar(CLAVE, json.encodeToString(lista))
        _pendientes.value = lista
    }

    fun agregar(solicitud: ReporteRequest, foto: ByteArray?) {
        val actual = _pendientes.value
        val nuevo = ReportePendiente(
            idLocal = (actual.maxOfOrNull { it.idLocal } ?: 0L) + 1,
            solicitud = solicitud,
            fotoBase64 = foto?.let { Base64.encode(it) }
        )
        guardar(actual + nuevo)
    }

    fun quitar(idLocal: Long) = guardar(_pendientes.value.filter { it.idLocal != idLocal })

    fun foto(pendiente: ReportePendiente): ByteArray? = pendiente.fotoBase64?.let { Base64.decode(it) }

    private companion object {
        const val CLAVE = "reportes_pendientes"
    }
}