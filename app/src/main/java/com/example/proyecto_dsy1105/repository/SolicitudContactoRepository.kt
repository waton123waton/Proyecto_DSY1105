package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.SolicitudContacto
import com.example.proyecto_dsy1105.network.ActualizarEstadoApi
import com.example.proyecto_dsy1105.network.ClienteSolicitudes
import com.example.proyecto_dsy1105.network.NuevaSolicitudApi
import com.example.proyecto_dsy1105.network.ServicioSolicitudesApi
import com.example.proyecto_dsy1105.network.SolicitudRespuestaApi
import retrofit2.HttpException
import java.time.LocalDateTime
import java.time.ZoneId

class SolicitudContactoRepository(
    private val servicio: ServicioSolicitudesApi = ClienteSolicitudes.servicio
) {

    fun guardarSolicitud(solicitud: SolicitudContacto): Boolean {
        return servicio.crear(
            NuevaSolicitudApi(
                nombre = solicitud.nombre,
                correo = solicitud.correo,
                tipoColaboracion = solicitud.tipoColaboracion,
                mensaje = solicitud.mensaje
            )
        ).execute().isSuccessful
    }

    fun obtenerSolicitudes(): List<SolicitudContacto> {
        val respuesta = servicio.listar().execute()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body().orEmpty().map { it.aSolicitudLocal() }
            .sortedByDescending { it.fechaCreacion }
    }

    fun actualizarEstado(id: String, nuevoEstado: String): Boolean {
        if (nuevoEstado !in listOf("Pendiente", "En revisión", "Resuelta")) {
            return false
        }
        val numeroId = id.toLongOrNull() ?: return false
        return servicio.cambiarEstado(
            numeroId,
            ActualizarEstadoApi(nuevoEstado)
        ).execute().isSuccessful
    }

    fun eliminarSolicitud(id: String): Boolean {
        val numeroId = id.toLongOrNull() ?: return false
        return servicio.eliminar(numeroId).execute().isSuccessful
    }

    private fun SolicitudRespuestaApi.aSolicitudLocal(): SolicitudContacto {
        val fecha = runCatching {
            LocalDateTime.parse(fechaCreacion)
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()
        }.getOrDefault(0L)

        return SolicitudContacto(
            id = id.toString(),
            nombre = nombre,
            correo = correo,
            tipoColaboracion = tipoColaboracion,
            mensaje = mensaje,
            fechaCreacion = fecha,
            estado = estado ?: "Pendiente"
        )
    }
}
