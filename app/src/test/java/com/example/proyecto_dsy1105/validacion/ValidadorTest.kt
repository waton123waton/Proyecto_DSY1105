package com.example.proyecto_dsy1105.validacion

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ValidadorTest {

    @Test
    fun `rut acepta digitos verificadores correctos`() {
        listOf("12.345.678-5", "11111111-1", "1000005-k", "1000013-0").forEach {
            assertEquals("RUT $it", "", ValidadorRut().validar(it))
        }
    }

    @Test
    fun `rut rechaza vacio, digito incorrecto y formato invalido`() {
        assertEquals("Debes ingresar tu RUT.", ValidadorRut().validar(" "))
        listOf("12.345.678-9", "123", "abc").forEach {
            assertEquals("El RUT ingresado no es válido.", ValidadorRut().validar(it))
        }
    }

    @Test
    fun `correo valida el formato`() {
        assertEquals("", ValidadorCorreo().validar(" ana.soto@duoc.cl "))
        listOf("ana", "ana@", "ana@duoc", "ana soto@duoc.cl").forEach {
            assertEquals("Ingresa un correo electrónico válido.", ValidadorCorreo().validar(it))
        }
    }

    @Test
    fun `contrasena exige ocho caracteres`() {
        assertTrue(ValidadorContrasena().validar("1234567").isNotEmpty())
        assertEquals("", ValidadorContrasena().validar("12345678"))
    }

    @Test
    fun `texto y numero respetan sus limites`() {
        assertTrue(ValidadorTexto("vacío", 3, "corto", 5).validar("demasiado").contains("5"))
        val numero = ValidadorNumero("vacío", 1, 10)
        assertEquals("", numero.validar(" 5 "))
        assertTrue(numero.validar("0").contains("mínimo"))
        assertTrue(numero.validar("11").contains("máximo"))
        assertTrue(numero.validar("1.5").contains("entero"))
    }

    @Test
    fun `cada subclase aplica su propia regla`() {
        val validadores: List<Validador> =
            listOf(ValidadorTexto("vacío", 3, "corto"), ValidadorCorreo(), ValidadorRut())
        assertEquals(
            listOf("corto", "Ingresa un correo electrónico válido.", "El RUT ingresado no es válido."),
            validadores.map { it.validar("ab") }
        )
    }
}
