package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.repository.UsuarioRepository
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

class UsuariosViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val repository = mockk<UsuarioRepository>()
    private val viewModel = UsuariosViewModel(repository, regla.dispatcher)
    private val ana = Usuario(1, "Ana", "12.345.678-5", "ana@duoc.cl")
    private val admin = Usuario(9, "Admin", "1-9", "admin@duoc.cl", RolUsuario.ADMINISTRADOR)
    private val estado get() = viewModel.uiState.value

    @Test
    fun `solo el administrador ve y modifica cuentas`() {
        RolUsuario.entries.filter { !it.puedeAdministrar }.forEach { rol ->
            viewModel.cargar(ana.copy(rol = rol))
            viewModel.eliminar(ana.copy(rol = rol), 5)
            assertTrue(estado.esError)
        }
        verify(exactly = 0) { repository.obtenerUsuarios() }
    }

    @Test
    fun `cambiar rol recarga la lista o informa la clave incorrecta`() {
        every { repository.obtenerUsuarios() } returns listOf(ana, admin)
        every { repository.cambiarRol(1, any(), admin, any()) } returnsMany listOf(true, false)
        viewModel.cambiarRol(admin, 1, RolUsuario.VOLUNTARIO, "Clave1234")
        assertFalse(estado.esError)
        assertEquals(2, estado.usuarios.size)
        viewModel.cambiarRol(admin, 1, RolUsuario.VOLUNTARIO, "mala")
        assertTrue(estado.esError)
        viewModel.cambiarRol(admin, 1, RolUsuario.VOLUNTARIO, "")
        assertTrue(estado.mensaje.contains("confirmar"))
    }

    @Test
    fun `no puede eliminarse a si mismo y los errores de red se informan`() {
        viewModel.eliminar(admin, admin.id)
        assertTrue(estado.mensaje.contains("propia cuenta"))
        justRun { repository.eliminarUsuario(1) }
        every { repository.obtenerUsuarios() } returns listOf(admin)
        viewModel.eliminar(admin, 1)
        assertEquals(listOf(admin), estado.usuarios)
        every { repository.obtenerUsuarios() } throws ConnectException()
        viewModel.cargar(admin)
        assertTrue(estado.esError)
        assertFalse(estado.cargando)
    }
}
