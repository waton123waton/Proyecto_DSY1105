package com.example.proyecto_dsy1105.viewmodel

import android.net.Uri
import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.data.AlmacenFotos
import com.example.proyecto_dsy1105.repository.SesionRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class PerfilViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val sesion = mockk<SesionRepository>()
    private val fotos = mockk<AlmacenFotos>(relaxed = true)
    private val viewModel = PerfilViewModel(sesion, fotos, regla.dispatcher)
    private val elegida = mockk<Uri>()
    private val guardada = mockk<Uri>()
    private val estado get() = viewModel.uiState.value

    @Test
    fun `cancelar la galeria o la camara no cambia la foto`() {
        viewModel.actualizarImagenDesdeGaleria(1, null)
        viewModel.actualizarImagenDesdeCamara(1, elegida, false)
        viewModel.actualizarImagenDesdeCamara(1, null, true)
        assertNull(estado.imagenUri)
        verify(exactly = 0) { fotos.copiar(any()) }
    }

    @Test
    fun `cada cuenta carga su propia foto`() {
        every { sesion.obtenerFoto(1) } returns "ana.jpg"
        every { sesion.obtenerFoto(2) } returns null
        every { fotos.obtenerUri("ana.jpg") } returns guardada
        viewModel.cargarFoto(1)
        assertSame(guardada, estado.imagenUri)
        viewModel.cargarFoto(2)
        assertNull(estado.imagenUri)
    }

    @Test
    fun `una foto nueva se registra y borra la anterior`() {
        every { sesion.obtenerFoto(1) } returns "vieja.jpg"
        every { fotos.copiar(elegida) } returns "nueva.jpg"
        every { sesion.guardarFoto(1, "nueva.jpg") } returns true
        every { fotos.obtenerUri("nueva.jpg") } returns guardada
        viewModel.actualizarImagenDesdeCamara(1, elegida, true)
        assertSame(guardada, estado.imagenUri)
        verify { fotos.borrar("vieja.jpg") }
        viewModel.limpiarMensaje()
        assertEquals("", estado.mensaje)
    }

    @Test
    fun `si no se puede guardar se informa y no quedan archivos sueltos`() {
        every { sesion.obtenerFoto(1) } returns null
        every { fotos.copiar(elegida) } returns "nueva.jpg"
        every { sesion.guardarFoto(1, "nueva.jpg") } returns false
        viewModel.actualizarImagenDesdeGaleria(1, elegida)
        verify { fotos.borrar("nueva.jpg") }
        listOf(IOException(), SecurityException()).forEach { error ->
            viewModel.limpiarMensaje()
            every { fotos.copiar(elegida) } throws error
            viewModel.actualizarImagenDesdeGaleria(1, elegida)
            assertTrue(estado.mensaje.contains("No se pudo"))
        }
        assertNull(estado.imagenUri)
    }
}
