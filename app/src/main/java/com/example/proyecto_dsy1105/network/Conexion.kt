package com.example.proyecto_dsy1105.network

import com.google.gson.JsonParseException
import retrofit2.HttpException
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.net.UnknownServiceException

/** Resultado de una llamada de red: o llega el dato o llega un mensaje para la interfaz. */
sealed class Resultado<out T> {
    data class Exito<T>(val dato: T) : Resultado<T>()
    data class Error(val mensaje: String) : Resultado<Nothing>()
}

/** Ejecuta una llamada de red y traduce cada excepción a un mensaje claro para el usuario. */
fun <T> conectar(llamada: () -> T): Resultado<T> =
    try {
        Resultado.Exito(llamada())
    } catch (e: SocketTimeoutException) {
        Resultado.Error("El servidor tardó demasiado en responder. Inténtalo nuevamente.")
    } catch (e: ConnectException) {
        Resultado.Error("No se pudo conectar con el servidor. Comprueba que esté en ejecución.")
    } catch (e: UnknownHostException) {
        Resultado.Error("No hay conexión a Internet.")
    } catch (e: UnknownServiceException) {
        Resultado.Error("Android bloqueó la conexión HTTP con el servidor.")
    } catch (e: HttpException) {
        Resultado.Error("El servidor respondió con un error (${e.code()}).")
    } catch (e: JsonParseException) {
        Resultado.Error("El servidor envió datos que no se pudieron leer.")
    } catch (e: IOException) {
        Resultado.Error("Se interrumpió la comunicación con el servidor.")
    }
