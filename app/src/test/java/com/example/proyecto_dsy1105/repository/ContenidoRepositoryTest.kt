package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.Indicador
import com.example.proyecto_dsy1105.model.Producto
import com.example.proyecto_dsy1105.model.Programa
import com.example.proyecto_dsy1105.network.ServicioCatalogoApi
import com.example.proyecto_dsy1105.network.ServicioImpactoApi
import com.example.proyecto_dsy1105.network.ServicioProgramasApi
import com.example.proyecto_dsy1105.respuesta
import com.example.proyecto_dsy1105.respuestaError
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import retrofit2.HttpException

class ContenidoRepositoryTest {

    @Test
    fun `un programa sin id se crea y con id se actualiza`() {
        val servicio = mockk<ServicioProgramasApi>()
        val nuevo = Programa(null, "Taller", "Presencial", "Descripción", 10)
        val existente = nuevo.copy(id = 7)
        every { servicio.crear(nuevo) } returns respuesta(201, existente)
        every { servicio.actualizar(7, existente) } returns respuesta(200, existente)
        every { servicio.listar() } returns respuesta(200, listOf(existente))

        val repository = ProgramaRepository(servicio)
        repository.guardar(nuevo)
        repository.guardar(existente)

        verify(exactly = 1) { servicio.crear(nuevo) }
        verify(exactly = 1) { servicio.actualizar(7, existente) }
        assertEquals(listOf(existente), repository.obtenerTodos())
    }

    @Test
    fun `productos e indicadores usan su propio servicio`() {
        val catalogo = mockk<ServicioCatalogoApi>()
        val producto = Producto(1, "Libreta", "Papelería", "Demo", 4500, 10)
        every { catalogo.listar() } returns respuesta(200, listOf(producto))
        every { catalogo.crear(any()) } returns respuesta(201, producto)
        every { catalogo.actualizar(1, producto) } returns respuesta(200, producto)
        ProductoRepository(catalogo).run {
            guardar(producto.copy(id = null))
            guardar(producto)
            assertEquals(listOf(producto), obtenerTodos())
        }

        val impacto = mockk<ServicioImpactoApi>()
        val indicador = Indicador(1, "Personas", 2026, 30)
        every { impacto.listar() } returns respuesta(200, listOf(indicador))
        every { impacto.crear(any()) } returns respuesta(201, indicador)
        every { impacto.actualizar(1, indicador) } returns respuesta(200, indicador)
        IndicadorRepository(impacto).run {
            guardar(indicador.copy(id = null))
            guardar(indicador)
            assertEquals(listOf(indicador), obtenerTodos())
        }
    }

    @Test
    fun `eliminar un registro inexistente informa el error`() {
        val programas = mockk<ServicioProgramasApi>()
        val catalogo = mockk<ServicioCatalogoApi>()
        val impacto = mockk<ServicioImpactoApi>()
        every { programas.eliminar(9) } returns respuestaError(404)
        every { catalogo.eliminar(9) } returns respuestaError(404)
        every { impacto.eliminar(9) } returns respuestaError(404)

        listOf(
            ProgramaRepository(programas),
            ProductoRepository(catalogo),
            IndicadorRepository(impacto)
        ).forEach { repository ->
            assertThrows(HttpException::class.java) { repository.eliminar(9) }
        }
    }
}
