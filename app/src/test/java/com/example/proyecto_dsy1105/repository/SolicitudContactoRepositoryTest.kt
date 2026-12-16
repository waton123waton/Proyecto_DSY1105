package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.SolicitudContacto
import com.example.proyecto_dsy1105.network.ServicioSolicitudesApi
import com.example.proyecto_dsy1105.network.SolicitudRespuestaApi
import com.example.proyecto_dsy1105.respuesta
import com.example.proyecto_dsy1105.respuestaError
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException

class SolicitudContactoRepositoryTest {

    private val servicio = mockk<ServicioSolicitudesApi>()
    private val repository = SolicitudContactoRepository(servicio)

    private fun remota(id: Long, fecha: String?, estado: String?) =
        SolicitudRespuestaApi(id, "Ana", "ana@duoc.cl", "Donación", "Quiero ayudar", fecha, estado)

    @Test
    fun `guardar indica si el servidor acepto la solicitud`() {
        val solicitud = SolicitudContacto("1", "Ana", "ana@duoc.cl", "Donación", "Quiero ayudar")
        every { servicio.crear(any()) } returns respuesta(201, remota(1, null, null))
        assertTrue(repository.guardarSolicitud(solicitud))
        every { servicio.crear(any()) } returns respuestaError(400)
        assertFalse(repository.guardarSolicitud(solicitud))
    }

    @Test
    fun `obtener ordena por fecha y completa el estado`() {
        every { servicio.listar() } returns respuesta(
            200,
            listOf(remota(1, null, null), remota(2, "2026-12-16T10:00:00", "Resuelta"))
        )
        val lista = repository.obtenerSolicitudes()
        assertEquals(listOf("2", "1"), lista.map { it.id })
        assertEquals("Pendiente", lista.last().estado)
    }

    @Test(expected = HttpException::class)
    fun `obtener informa el error del servidor`() {
        every { servicio.listar() } returns respuestaError(500)
        repository.obtenerSolicitudes()
    }

    @Test
    fun `actualizar estado no llama al servidor con datos invalidos`() {
        assertFalse(repository.actualizarEstado("1", "Inventado"))
        assertFalse(repository.actualizarEstado("abc", "Resuelta"))
        verify(exactly = 0) { servicio.cambiarEstado(any(), any()) }

        every { servicio.cambiarEstado(1, any()) } returns respuesta(200, remota(1, null, "Resuelta"))
        assertTrue(repository.actualizarEstado("1", "Resuelta"))
    }

    @Test
    fun `eliminar exige un id numerico`() {
        assertFalse(repository.eliminarSolicitud("abc"))
        every { servicio.eliminar(1) } returns respuestaError(404)
        assertFalse(repository.eliminarSolicitud("1"))
    }
}
