package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.network.FeriadoApi
import com.example.proyecto_dsy1105.network.ServicioFeriadosApi
import com.example.proyecto_dsy1105.respuesta
import com.example.proyecto_dsy1105.respuestaError
import com.example.proyecto_dsy1105.sinRed
import io.mockk.every
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.net.UnknownHostException
import java.time.LocalDate

class FeriadosViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val servicio = mockk<ServicioFeriadosApi>()
    private val hoy = LocalDate.now()
    private fun crear() = FeriadosViewModel(servicio, regla.dispatcher)

    @Test
    fun `muestra solo los cinco proximos feriados en orden`() {
        val fechas = listOf(-1L, 6L, 5L, 4L, 3L, 2L, 1L)
            .map { FeriadoApi(hoy.plusDays(it).toString(), "Feriado") }
        every { servicio.obtenerFeriados(hoy.year) } returns respuesta(200, fechas)
        assertEquals(
            (1L..5L).map { hoy.plusDays(it).toString() },
            crear().estado.feriados.map { it.date }
        )
    }

    @Test
    fun `si quedan menos de cinco completa con el proximo anio`() {
        val ultimo = FeriadoApi("${hoy.year}-12-31", "Último del año")
        val siguientes = (1..6).map { FeriadoApi("${hoy.year + 1}-0$it-01", "Feriado $it") }
        every { servicio.obtenerFeriados(hoy.year) } returns respuesta(200, listOf(ultimo))
        every { servicio.obtenerFeriados(hoy.year + 1) } returns respuesta(200, siguientes)
        assertEquals(listOf(ultimo) + siguientes.take(4), crear().estado.feriados)
    }

    @Test
    fun `informa errores y permite reintentar`() {
        every { servicio.obtenerFeriados(any()) } returns sinRed(UnknownHostException())
        val viewModel = crear()
        assertEquals("No hay conexión a Internet.", viewModel.estado.error)
        every { servicio.obtenerFeriados(any()) } returns respuestaError(503)
        viewModel.cargar()
        assertTrue(viewModel.estado.error.orEmpty().contains("503"))
    }
}
