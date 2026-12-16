package com.example.proyecto_dsy1105

import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.rules.TestWatcher
import org.junit.runner.Description
import retrofit2.Call
import retrofit2.Response

/** Reemplaza el hilo principal de Android, que no existe en las pruebas locales. */
@OptIn(ExperimentalCoroutinesApi::class)
class ReglaMainDispatcher : TestWatcher() {
    val dispatcher = UnconfinedTestDispatcher()
    override fun starting(description: Description) = Dispatchers.setMain(dispatcher)
    override fun finished(description: Description) = Dispatchers.resetMain()
}

// Llamadas de Retrofit simuladas: las pruebas nunca usan la red.

fun <T> respuesta(codigo: Int, cuerpo: T): Call<T> {
    val llamada = mockk<Call<T>>()
    every { llamada.execute() } returns Response.success(codigo, cuerpo)
    return llamada
}

fun <T> respuestaError(codigo: Int, json: String = ""): Call<T> {
    val llamada = mockk<Call<T>>()
    every { llamada.execute() } returns Response.error(codigo, json.toResponseBody())
    return llamada
}

fun <T> sinRed(error: Exception): Call<T> {
    val llamada = mockk<Call<T>>()
    every { llamada.execute() } throws error
    return llamada
}
