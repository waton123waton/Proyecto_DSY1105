package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.SolicitudContacto
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.repository.SolicitudContactoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.net.SocketTimeoutException

class AdminViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val repository = mockk<SolicitudContactoRepository>()
    private val viewModel = AdminViewModel(repository, regla.dispatcher)
    private val usuario = Usuario(1, "Ana", "12.345.678-5", "ana@duoc.cl")
    private val admin = usuario.copy(rol = RolUsuario.ADMINISTRADOR)
    private val solicitud =
        SolicitudContacto("1", "Luis", "luis@duoc.cl", "Donación", "Quiero ayudar")
    private val estado get() = viewModel.uiState.value

    @Test
    fun `un usuario sin permisos no consulta ni modifica`() {
        viewModel.cargarSolicitudes(usuario)
        assertFalse(estado.accesoPermitido)
        viewModel.actualizarEstado(null, "1", "Resuelta")
        assertTrue(estado.mensaje.contains("No tienes permisos"))
        verify(exactly = 0) { repository.obtenerSolicitudes() }
    }

    @Test
    fun `el administrador ve las solicitudes`() {
        every { repository.obtenerSolicitudes() } returns listOf(solicitud)
        viewModel.cargarSolicitudes(admin)
        assertEquals(listOf(solicitud), estado.solicitudes)
        viewModel.limpiarDatos()
        assertTrue(estado.solicitudes.isEmpty())
    }

    @Test
    fun `el voluntario atiende solicitudes pero no las elimina`() {
        every { repository.obtenerSolicitudes() } returns listOf(solicitud)
        val voluntario = usuario.copy(rol = RolUsuario.VOLUNTARIO)
        viewModel.cargarSolicitudes(voluntario)
        assertEquals(1, estado.solicitudes.size)
        viewModel.eliminarSolicitud(voluntario, "1")
        assertTrue(estado.mensaje.contains("No tienes permisos"))

        every { repository.eliminarSolicitud("1") } returns true
        every { repository.obtenerSolicitudes() } returns emptyList()
        viewModel.eliminarSolicitud(admin, "1")
        assertTrue(estado.solicitudes.isEmpty())
    }

    @Test
    fun `un error de red se informa en pantalla`() {
        every { repository.obtenerSolicitudes() } throws SocketTimeoutException()
        viewModel.cargarSolicitudes(admin)
        assertTrue(estado.mensaje.contains("tardó"))
        viewModel.limpiarMensaje()
        assertEquals("", estado.mensaje)
    }

    @Test
    fun `actualizar estado recarga la lista o informa el error`() {
        every { repository.obtenerSolicitudes() } returns listOf(solicitud.copy(estado = "Resuelta"))
        every { repository.actualizarEstado("1", "Resuelta") } returns true
        viewModel.actualizarEstado(admin, "1", "Resuelta")
        assertEquals("Resuelta", estado.solicitudes.single().estado)

        every { repository.actualizarEstado(any(), any()) } returns false
        viewModel.actualizarEstado(admin, "1", "Resuelta")
        assertEquals("No se pudo actualizar la solicitud.", estado.mensaje)

        every { repository.actualizarEstado(any(), any()) } throws SocketTimeoutException()
        viewModel.actualizarEstado(admin, "1", "Resuelta")
        assertTrue(estado.mensaje.contains("tardó"))
        assertFalse(estado.cargando)
    }
}
