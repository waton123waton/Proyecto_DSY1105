package com.example.proyecto_dsy1105.network

import com.google.gson.JsonSyntaxException
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.HttpException
import retrofit2.Response
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

class ConexionTest {

    private fun mensaje(error: Exception) =
        (conectar<Unit> { throw error } as Resultado.Error).mensaje

    @Test
    fun `devuelve el dato cuando no hay errores`() {
        assertEquals(Resultado.Exito("ok"), conectar { "ok" })
    }

    @Test
    fun `cada excepcion tiene su mensaje`() {
        assertTrue(mensaje(SocketTimeoutException()).contains("tardó"))
        assertTrue(mensaje(ConnectException()).contains("en ejecución"))
        assertTrue(mensaje(UnknownHostException()).contains("Internet"))
        assertTrue(mensaje(UnknownServiceException()).contains("bloqueó"))
        assertTrue(mensaje(JsonSyntaxException("x")).contains("leer"))
        assertTrue(mensaje(IOException()).contains("interrumpió"))
        val http = HttpException(Response.error<Unit>(500, "".toResponseBody()))
        assertTrue(mensaje(http).contains("500"))
    }
}
