package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.ReglaMainDispatcher
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.repository.ResultadoPerfil
import com.example.proyecto_dsy1105.repository.ResultadoRegistro
import com.example.proyecto_dsy1105.repository.SesionRepository
import com.example.proyecto_dsy1105.repository.UsuarioRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.net.ConnectException

class AuthViewModelTest {

    @get:Rule
    val regla = ReglaMainDispatcher()

    private val repository = mockk<UsuarioRepository>()
    private val sesion = mockk<SesionRepository>(relaxed = true) {
        every { obtenerSesion() } returns null
    }
    // lazy: se crea dentro de cada prueba, cuando la regla ya reemplazó el hilo principal.
    private val viewModel by lazy { AuthViewModel(sesion, repository, regla.dispatcher) }
    private val ana = Usuario(1, "Ana", "12.345.678-5", "ana@duoc.cl")
    private val estado get() = viewModel.uiState.value

    private fun registrar(
        nombre: String = "Ana",
        rut: String = "12.345.678-5",
        correo: String = "ana@duoc.cl",
        clave: String = "Clave1234",
        confirmar: String = "Clave1234"
    ) = viewModel.registrar(nombre, rut, correo, clave, confirmar)

    @Test
    fun `login correcto guarda el usuario en el estado`() {
        every { repository.iniciarSesion("ana@duoc.cl", "Clave1234") } returns ana
        viewModel.iniciarSesion("ana@duoc.cl", "Clave1234")
        assertEquals(ana, estado.usuario)
        assertFalse(estado.cargando)
        verify { sesion.guardarSesion(ana) }
        viewModel.cerrarSesion()
        assertNull(estado.usuario)
        verify { sesion.cerrarSesion() }
    }

    @Test
    fun `al abrir la app se recupera la sesion guardada`() {
        assertFalse(estado.restaurando)
        assertNull(estado.usuario)

        every { sesion.obtenerSesion() } returns ana
        val reabierta = AuthViewModel(sesion, repository, regla.dispatcher)
        assertEquals(ana, reabierta.uiState.value.usuario)
    }

    @Test
    fun `login incorrecto muestra mensaje`() {
        every { repository.iniciarSesion(any(), any()) } returns null
        viewModel.iniciarSesion("ana@duoc.cl", "mala")
        assertNull(estado.usuario)
        assertEquals("Correo o contraseña incorrectos.", estado.mensaje)
    }

    @Test
    fun `login vacio marca los dos campos y no llama al repositorio`() {
        viewModel.iniciarSesion("", "")
        assertEquals(setOf(Campo.CORREO, Campo.CONTRASENA), estado.errores.keys)
        viewModel.alEditar(Campo.CORREO)
        assertEquals(setOf(Campo.CONTRASENA), estado.errores.keys)
        verify(exactly = 0) { repository.iniciarSesion(any(), any()) }
    }

    @Test
    fun `un error de red se muestra y permite reintentar`() {
        every { repository.iniciarSesion(any(), any()) } throws ConnectException()
        viewModel.iniciarSesion("ana@duoc.cl", "Clave1234")
        assertTrue(estado.mensaje.contains("No se pudo conectar"))
        assertFalse(estado.cargando)
    }

    @Test
    fun `registro valida cada campo antes de llamar al repositorio`() {
        registrar(nombre = " ", rut = "1-1", correo = "ana", clave = "corta", confirmar = "otra")
        assertEquals(Campo.entries.toSet(), estado.errores.keys)
        verify(exactly = 0) { repository.registrarUsuario(any(), any(), any(), any()) }
        viewModel.limpiarMensaje()
        assertTrue(estado.errores.isEmpty())
    }

    @Test
    fun `registro muestra el duplicado en el campo que corresponde`() {
        every { repository.registrarUsuario(any(), any(), any(), any()) } returnsMany listOf(
            ResultadoRegistro.RUT_EXISTENTE,
            ResultadoRegistro.CORREO_EXISTENTE,
            ResultadoRegistro.ERROR_GUARDADO,
            ResultadoRegistro.EXITO
        )
        registrar()
        assertEquals(setOf(Campo.RUT), estado.errores.keys)
        registrar()
        assertEquals(setOf(Campo.CORREO), estado.errores.keys)
        registrar()
        assertEquals("No se pudo guardar la cuenta.", estado.mensaje)
        registrar()
        assertTrue(estado.operacionExitosa)
        viewModel.confirmarExito()
        assertFalse(estado.operacionExitosa)
        assertTrue(estado.mensajeExito.isNotEmpty())
    }

    @Test
    fun `recuperar contrasena valida, informa y confirma`() {
        viewModel.recuperarContrasena("ana", "1-1", "corta", "otra")
        assertEquals(4, estado.errores.size)

        every { repository.recuperarContrasena(any(), any(), any()) } returnsMany listOf(false, true)
        viewModel.recuperarContrasena("ana@duoc.cl", "12.345.678-5", "Nueva1234", "Nueva1234")
        assertTrue(estado.mensaje.contains("no coinciden"))
        viewModel.recuperarContrasena("ana@duoc.cl", "12.345.678-5", "Nueva1234", "Nueva1234")
        assertTrue(estado.operacionExitosa)
    }

    @Test
    fun `editar perfil actualiza el usuario de la sesion`() {
        viewModel.actualizarPerfil("Sin sesión", "x@duoc.cl", "Clave1234")
        verify(exactly = 0) { repository.actualizarPerfil(any(), any(), any(), any()) }

        every { repository.iniciarSesion(any(), any()) } returns ana
        viewModel.iniciarSesion("ana@duoc.cl", "Clave1234")
        viewModel.actualizarPerfil("", "", "")
        assertEquals(3, estado.errores.size)

        every { repository.actualizarPerfil(any(), any(), any(), any()) } returnsMany listOf(
            ResultadoPerfil.CONTRASENA_INCORRECTA,
            ResultadoPerfil.CORREO_EXISTENTE,
            ResultadoPerfil.EXITO
        )
        viewModel.actualizarPerfil("Ana Rojas", "ana@duoc.cl", "mala")
        assertEquals(setOf(Campo.CONTRASENA), estado.errores.keys)
        viewModel.actualizarPerfil("Ana Rojas", "luis@duoc.cl", "Clave1234")
        assertEquals(setOf(Campo.CORREO), estado.errores.keys)
        assertEquals(ana, estado.usuario)
        viewModel.actualizarPerfil(" Ana Rojas ", "ANA@duoc.cl", "Clave1234")
        assertEquals(ana.copy(nombre = "Ana Rojas"), estado.usuario)
        verify(exactly = 1) { sesion.guardarSesion(ana.copy(nombre = "Ana Rojas")) }
    }

    @Test
    fun `permiso de red denegado explica que hacer`() {
        viewModel.informarPermisoRedDenegado()
        assertTrue(estado.mensaje.contains("Permisos"))
    }
}
