package com.example.proyecto_dsy1105.data

import android.content.Context
import android.net.Uri
import java.io.File
import java.io.IOException

/** Guarda los archivos de las fotos. Room solo almacena el nombre de cada archivo. */
class AlmacenFotos(private val context: Context) {

    /** Copia la imagen a la carpeta privada de la app y devuelve el nombre del archivo. */
    fun copiar(uri: Uri): String {
        val archivo = File(context.filesDir, "perfil_${System.nanoTime()}.jpg")
        try {
            val entrada = context.contentResolver.openInputStream(uri)
                ?: throw IOException("No se pudo abrir la imagen")
            entrada.use { input ->
                archivo.outputStream().use { output -> input.copyTo(output) }
            }
        } catch (e: IOException) {
            archivo.delete()
            throw e
        }
        return archivo.name
    }

    fun obtenerUri(nombre: String): Uri? {
        val archivo = File(context.filesDir, nombre)
        return if (archivo.exists()) Uri.fromFile(archivo) else null
    }

    fun borrar(nombre: String) {
        File(context.filesDir, nombre).delete()
    }
}
