package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.ServicioUsuariosApi
import com.example.proyecto_dsy1105.network.UsuarioRespuestaApi
import com.example.proyecto_dsy1105.respuesta
import com.example.proyecto_dsy1105.respuestaError
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Call
import retrofit2.HttpException

@Suppress("UNCHECKED_CAST")
class UsuarioRepositoryTest {

    private val servicio = mockk<ServicioUsuariosApi>()
    private val repository = UsuarioRepository(servicio)
    private val cuenta = UsuarioRespuestaApi(1, "Ana", "12.345.678-5", "ana@duoc.cl", "COORDINADOR")
    private val admin = Usuario(9, "Admin", "1-9", "admin@duoc.cl", RolUsuario.ADMINISTRADOR)

    private fun registrar() =
        repository.registrarUsuario(" Ana ", "12.345.678-5", "ANA@duoc.cl ", "Clave1234")

    @Test
    fun `registro exitoso envia los datos limpios`() {
        every { servicio.registrar(any()) } returns respuesta(201, cuenta)
        assertEquals(ResultadoRegistro.EXITO, registrar())
        verify { servicio.registrar(match { it.nombre == "Ana" && it.correo == "ana@duoc.cl" }) }
    }

    @Test
    fun `registro distingue los duplicados`() {
        val casos = mapOf(
            """{"codigo":"RUT_EXISTENTE"}""" to ResultadoRegistro.RUT_EXISTENTE,
            """{"codigo":"CORREO_EXISTENTE"}""" to ResultadoRegistro.CORREO_EXISTENTE,
            "" to ResultadoRegistro.CORREO_EXISTENTE,
            """{"codigo":"OTRO"}""" to ResultadoRegistro.ERROR_GUARDADO
        )
        casos.forEach { (json, esperado) ->
            every { servicio.registrar(any()) } returns respuestaError(409, json)
            assertEquals(esperado, registrar())
        }
        every { servicio.registrar(any()) } returns respuestaError(500)
        assertEquals(ResultadoRegistro.ERROR_GUARDADO, registrar())
    }

    @Test
    fun `login devuelve el rol del servidor y null si la clave es incorrecta`() {
        every { servicio.iniciarSesion(any()) } returnsMany listOf(
            respuesta(200, cuenta),
            respuesta(200, cuenta.copy(rol = null)),
            respuestaError(401)
        )
        assertEquals(RolUsuario.COORDINADOR, repository.iniciarSesion("ana@duoc.cl", "x")?.rol)
        assertEquals(RolUsuario.USUARIO, repository.iniciarSesion("ana@duoc.cl", "x")?.rol)
        assertNull(repository.iniciarSesion("ana@duoc.cl", "mala"))
    }

    @Test(expected = HttpException::class)
    fun `login informa el error del servidor`() {
        every { servicio.iniciarSesion(any()) } returns respuestaError(500)
        repository.iniciarSesion("ana@duoc.cl", "Clave1234")
    }

    @Test
    fun `recuperar contrasena distingue cuenta inexistente`() {
        every { servicio.recuperarContrasena(any()) } returnsMany listOf(
            respuesta<Void?>(204, null) as Call<Void>, respuestaError(404), respuestaError(500)
        )
        assertTrue(repository.recuperarContrasena("ana@duoc.cl", "1-9", "Nueva1234"))
        assertFalse(repository.recuperarContrasena("ana@duoc.cl", "1-9", "Nueva1234"))
        assertThrows(HttpException::class.java) {
            repository.recuperarContrasena("ana@duoc.cl", "1-9", "Nueva1234")
        }
    }

    @Test
    fun `actualizar perfil traduce los codigos del servidor`() {
        every { servicio.actualizarPerfil(1, any()) } returnsMany listOf(
            respuesta(200, cuenta), respuestaError(401), respuestaError(409), respuestaError(500)
        )
        fun actualizar() = repository.actualizarPerfil(1, "Ana", "ana@duoc.cl", "Clave1234")
        assertEquals(ResultadoPerfil.EXITO, actualizar())
        assertEquals(ResultadoPerfil.CONTRASENA_INCORRECTA, actualizar())
        assertEquals(ResultadoPerfil.CORREO_EXISTENTE, actualizar())
        assertThrows(HttpException::class.java) { actualizar() }
    }

    @Test
    fun `el administrador lista, cambia roles y elimina`() {
        every { servicio.listar() } returns respuesta(200, listOf(cuenta))
        assertEquals("Ana", repository.obtenerUsuarios().single().nombre)

        every { servicio.cambiarRol(1, any()) } returnsMany listOf(
            respuesta(200, cuenta), respuestaError(401), respuestaError(500)
        )
        assertTrue(repository.cambiarRol(1, RolUsuario.VOLUNTARIO, admin, "x"))
        verify { servicio.cambiarRol(1, match { it.rol == "VOLUNTARIO" && it.correoAdmin == admin.correo }) }
        assertFalse(repository.cambiarRol(1, RolUsuario.VOLUNTARIO, admin, "x"))
        assertThrows(HttpException::class.java) {
            repository.cambiarRol(1, RolUsuario.VOLUNTARIO, admin, "x")
        }

        every { servicio.eliminar(1) } returns respuestaError(404)
        assertThrows(HttpException::class.java) { repository.eliminarUsuario(1) }
    }
}
