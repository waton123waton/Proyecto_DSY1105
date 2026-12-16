package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.model.ElementoContenido
import com.example.proyecto_dsy1105.model.Indicador
import com.example.proyecto_dsy1105.model.Producto
import com.example.proyecto_dsy1105.model.Programa
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.repository.ContenidoRepository
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.net.ConnectException

class ContenidoViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val repository = mockk<ContenidoRepository<Programa>>()
    private val viewModel = ProgramasViewModel(repository, regla.dispatcher)
    private val programa = Programa(1, "Taller", "Presencial", "Taller de formación", 10, false)
    private val coordinador = RolUsuario.COORDINADOR
    private val estado get() = viewModel.uiState.value

    @Test
    fun `cargar muestra los elementos o el error de red`() {
        every { repository.obtenerTodos() } returns listOf(programa)
        viewModel.cargar()
        assertEquals(listOf(programa), estado.elementos)

        every { repository.obtenerTodos() } throws ConnectException()
        viewModel.cargar()
        assertTrue(estado.esError)
        assertFalse(estado.cargando)
    }

    @Test
    fun `un formulario vacio marca todos los campos y no guarda`() {
        viewModel.guardar(coordinador, null, emptyMap())
        assertEquals(setOf("titulo", "modalidad", "descripcion", "cupos"), estado.errores.keys)
        viewModel.alEditar("titulo")
        assertFalse("titulo" in estado.errores)
        viewModel.limpiarFormulario()
        assertTrue(estado.errores.isEmpty())
        verify(exactly = 0) { repository.guardar(any()) }
    }

    @Test
    fun `editar conserva el id y los datos que no estan en el formulario`() {
        justRun { repository.guardar(any()) }
        every { repository.obtenerTodos() } returns emptyList()
        viewModel.guardar(coordinador, programa, viewModel.valoresDe(programa) + ("cupos" to " 25 "))
        verify { repository.guardar(programa.copy(cupos = 25)) }
        assertTrue(estado.guardado)
        viewModel.limpiarFormulario()
        assertEquals("Guardado correctamente.", estado.mensaje)
    }

    @Test
    fun `solo coordinador y administrador modifican contenido`() {
        listOf(null, RolUsuario.USUARIO, RolUsuario.VOLUNTARIO).forEach { rol ->
            viewModel.guardar(rol, null, viewModel.valoresDe(programa))
            viewModel.eliminar(rol, programa)
            assertTrue(estado.mensaje.contains("no permite"))
        }
        verify(exactly = 0) { repository.eliminar(any()) }

        justRun { repository.eliminar(1) }
        every { repository.obtenerTodos() } returns emptyList()
        viewModel.eliminar(RolUsuario.ADMINISTRADOR, programa)
        verify(exactly = 1) { repository.eliminar(1) }
    }

    @Test
    fun `catalogo e impacto construyen su propio elemento`() {
        val productos = mockk<ContenidoRepository<Producto>>(relaxed = true)
        val producto = Producto(2, "Libreta", "Papelería", "Libreta demostrativa", 4500, 10)
        CatalogoViewModel(productos, regla.dispatcher).run {
            guardar(coordinador, producto, valoresDe(producto))
        }
        verify { productos.guardar(producto) }

        val indicadores = mockk<ContenidoRepository<Indicador>>(relaxed = true)
        val indicador = Indicador(3, "Personas", 2026, 30)
        ImpactoViewModel(indicadores, regla.dispatcher).run {
            guardar(coordinador, indicador, valoresDe(indicador))
        }
        verify { indicadores.guardar(indicador) }

        // Polimorfismo: el mismo llamado entrega un texto distinto según la subclase.
        val elementos: List<ElementoContenido> = listOf(programa, producto, indicador)
        assertEquals(listOf("Taller", "Libreta", "Personas: 30"), elementos.map { it.encabezado() })
        assertTrue(elementos.all { it.detalle().isNotEmpty() })
    }
}
