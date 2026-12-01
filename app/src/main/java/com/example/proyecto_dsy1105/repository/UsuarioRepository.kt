package com.example.proyecto_dsy1105.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.ClienteUsuarios
import com.example.proyecto_dsy1105.network.CredencialesApi
import com.example.proyecto_dsy1105.network.RegistroUsuarioApi
import com.example.proyecto_dsy1105.network.ServicioUsuariosApi
import org.json.JSONObject
import retrofit2.HttpException

enum class ResultadoRegistro {
    EXITO, RUT_EXISTENTE, CORREO_EXISTENTE, ERROR_GUARDADO
}

class UsuarioRepository(
    context: Context,
    private val servicio: ServicioUsuariosApi = ClienteUsuarios.servicio
) {
    private val app = context.applicationContext
    private val esDebug = (app.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0
    private val administradoresDePrueba by lazy {
        app.getSharedPreferences("administradores_prueba", Context.MODE_PRIVATE)
    }

    fun registrarUsuario(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String
    ): ResultadoRegistro {
        val datos = RegistroUsuarioApi(nombre.trim(), rut.trim(), correo.trim().lowercase(), contrasena)
        val respuesta = servicio.registrar(datos).execute()
        if (respuesta.code() == 201 && respuesta.body() != null) return ResultadoRegistro.EXITO

        val error = respuesta.errorBody()?.use { it.string() }.orEmpty()
        if (respuesta.code() == 409) {
            val codigo = if (error.isBlank()) "" else JSONObject(error).optString("codigo")
            return when (codigo) {
                "RUT_EXISTENTE" -> ResultadoRegistro.RUT_EXISTENTE
                // La primera versión del servicio devolvía 409 solo para el correo.
                "", "CORREO_EXISTENTE" -> ResultadoRegistro.CORREO_EXISTENTE
                else -> ResultadoRegistro.ERROR_GUARDADO
            }
        }
        return ResultadoRegistro.ERROR_GUARDADO
    }

    fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val datos = CredencialesApi(correo.trim().lowercase(), contrasena)
        val respuesta = servicio.iniciarSesion(datos).execute()
        if (respuesta.code() == 401) {
            respuesta.errorBody()?.close()
            return null
        }
        if (!respuesta.isSuccessful) {
            respuesta.errorBody()?.close()
            throw HttpException(respuesta)
        }

        val cuenta = requireNotNull(respuesta.body()) { "Respuesta de usuario vacía" }
        val usuario = Usuario(id = cuenta.id, nombre = cuenta.nombre, rut = cuenta.rut, correo = cuenta.correo)
        return if (esDebug && administradoresDePrueba.getBoolean(claveAdministrador(usuario), false)) {
            usuario.copy(rol = RolUsuario.ADMINISTRADOR)
        } else {
            usuario
        }
    }

    fun habilitarAdministradorDePrueba(correo: String, contrasena: String): Boolean {
        if (!esDebug) return false
        val usuario = iniciarSesion(correo, contrasena) ?: return false
        return administradoresDePrueba.edit().putBoolean(claveAdministrador(usuario), true).commit()
    }

    private fun claveAdministrador(usuario: Usuario) = "${usuario.id}:${usuario.correo}"
}
