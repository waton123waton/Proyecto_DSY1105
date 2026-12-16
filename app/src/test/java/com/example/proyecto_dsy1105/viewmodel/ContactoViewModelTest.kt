package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.repository.SolicitudContactoRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.net.ConnectException

class ContactoViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val repository = mockk<SolicitudContactoRepository>()
    private val viewModel = ContactoViewModel(repository, regla.dispatcher)
    private val estado get() = viewModel.uiState.value

    private fun enviarValida() =
        viewModel.enviarSolicitud(" Ana ", "ANA@duoc.cl", "Donación", "Quiero ayudar")

    @Test
    fun `formulario vacio marca todos los campos y no envia`() {
        viewModel.enviarSolicitud("", "", "", "")
        listOf(
            estado.errorNombre,
            estado.errorCorreo,
            estado.errorTipoColaboracion,
            estado.errorMensaje
        ).forEach { assertTrue(it.isNotEmpty()) }
        verify(exactly = 0) { repository.guardarSolicitud(any()) }
        viewModel.limpiarResultado()
        assertEquals(ContactoUiState(), estado)
    }

    @Test
    fun `solicitud valida se envia con los datos limpios`() {
        every { repository.guardarSolicitud(any()) } returns true
        enviarValida()
        assertTrue(estado.guardadoExitoso)
        verify { repository.guardarSolicitud(match { it.nombre == "Ana" && it.correo == "ana@duoc.cl" }) }
    }

    @Test
    fun `informa el rechazo y la falta de conexion`() {
        every { repository.guardarSolicitud(any()) } returns false
        enviarValida()
        assertEquals("No se pudo guardar la solicitud.", estado.mensaje)
        every { repository.guardarSolicitud(any()) } throws ConnectException()
        enviarValida()
        assertTrue(estado.mensaje.contains("No se pudo conectar"))
        assertFalse(estado.guardadoExitoso)
    }
}
