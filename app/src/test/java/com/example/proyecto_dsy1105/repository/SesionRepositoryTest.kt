package com.example.proyecto_dsy1105.repository

import android.database.sqlite.SQLiteException
import com.example.proyecto_dsy1105.data.Cuenta
import com.example.proyecto_dsy1105.data.CuentaDao
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SesionRepositoryTest {

    private val dao = mockk<CuentaDao>(relaxed = true)
    private val repository = SesionRepository(dao)
    private val ana = Usuario(1, "Ana", "12.345.678-5", "ana@duoc.cl", RolUsuario.VOLUNTARIO)
    private val cuenta = Cuenta(1, "Ana", ana.rut, ana.correo, "VOLUNTARIO", "foto.jpg", true)

    @Test
    fun `recupera la sesion activa con su rol`() {
        every { dao.obtenerActiva() } returnsMany listOf(cuenta, cuenta.copy(rol = "OTRO"), null)
        assertEquals(ana, repository.obtenerSesion())
        assertEquals(RolUsuario.USUARIO, repository.obtenerSesion()?.rol)
        assertNull(repository.obtenerSesion())
    }

    @Test
    fun `guardar la sesion conserva la foto de la misma persona`() {
        every { dao.buscar(1) } returnsMany listOf(cuenta, cuenta.copy(rut = "1-9"))
        assertTrue(repository.guardarSesion(ana))
        verify { dao.activar(cuenta) }
        assertTrue(repository.guardarSesion(ana))
        verify { dao.activar(cuenta.copy(foto = null)) }
    }

    @Test
    fun `cada cuenta tiene su propia foto`() {
        every { dao.buscar(1) } returns cuenta
        every { dao.buscar(2) } returns null
        every { dao.guardarFoto(1, "nueva.jpg") } returns 1
        every { dao.guardarFoto(2, "nueva.jpg") } returns 0
        assertEquals("foto.jpg", repository.obtenerFoto(1))
        assertNull(repository.obtenerFoto(2))
        assertTrue(repository.guardarFoto(1, "nueva.jpg"))
        assertFalse(repository.guardarFoto(2, "nueva.jpg"))
    }

    @Test
    fun `un error de la base no cierra la app`() {
        assertTrue(repository.cerrarSesion())
        every { dao.cerrarSesiones() } throws SQLiteException()
        every { dao.obtenerActiva() } throws SQLiteException()
        assertFalse(repository.cerrarSesion())
        assertNull(repository.obtenerSesion())
    }
}
