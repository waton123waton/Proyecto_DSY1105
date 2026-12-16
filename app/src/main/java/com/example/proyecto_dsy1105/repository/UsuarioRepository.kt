package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.CambiarRolApi
import com.example.proyecto_dsy1105.network.ClienteUsuarios
import com.example.proyecto_dsy1105.network.CredencialesApi
import com.example.proyecto_dsy1105.network.PerfilApi
import com.example.proyecto_dsy1105.network.RecuperarContrasenaApi
import com.example.proyecto_dsy1105.network.RegistroUsuarioApi
import com.example.proyecto_dsy1105.network.ServicioUsuariosApi
import com.example.proyecto_dsy1105.network.UsuarioRespuestaApi
import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

private class ErrorUsuarioApi(val codigo: String?)

enum class ResultadoRegistro {
    EXITO, RUT_EXISTENTE, CORREO_EXISTENTE, ERROR_GUARDADO
}

enum class ResultadoPerfil {
    EXITO, CONTRASENA_INCORRECTA, CORREO_EXISTENTE
}

class UsuarioRepository(
    private val servicio: ServicioUsuariosApi = ClienteUsuarios.servicio
) {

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
            val codigo = if (error.isBlank()) "" else Gson().fromJson(error, ErrorUsuarioApi::class.java)?.codigo.orEmpty()
            return when (codigo) {
                "RUT_EXISTENTE" -> ResultadoRegistro.RUT_EXISTENTE
                // La primera versión del servicio devolvía 409 solo para el correo.
                "", "CORREO_EXISTENTE" -> ResultadoRegistro.CORREO_EXISTENTE
                else -> ResultadoRegistro.ERROR_GUARDADO
            }
        }
        return ResultadoRegistro.ERROR_GUARDADO
    }

    /** Devuelve null si el correo o la contraseña no son correctos. */
    fun iniciarSesion(correo: String, contrasena: String): Usuario? {
        val datos = CredencialesApi(correo.trim().lowercase(), contrasena)
        val respuesta = servicio.iniciarSesion(datos).execute()
        if (respuesta.code() == 401) return null
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body()?.aUsuario() ?: throw IOException("Respuesta de usuario vacía")
    }

    /** Devuelve false si el correo y el RUT no corresponden a una misma cuenta. */
    fun recuperarContrasena(correo: String, rut: String, nueva: String): Boolean {
        val datos = RecuperarContrasenaApi(correo.trim().lowercase(), rut.trim(), nueva)
        val respuesta = servicio.recuperarContrasena(datos).execute()
        if (respuesta.code() == 404) return false
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return true
    }

    fun actualizarPerfil(id: Long, nombre: String, correo: String, contrasena: String): ResultadoPerfil {
        val respuesta = servicio.actualizarPerfil(id, PerfilApi(nombre, correo, contrasena)).execute()
        return when (respuesta.code()) {
            200 -> ResultadoPerfil.EXITO
            401 -> ResultadoPerfil.CONTRASENA_INCORRECTA
            409 -> ResultadoPerfil.CORREO_EXISTENTE
            else -> throw HttpException(respuesta)
        }
    }

    fun obtenerUsuarios(): List<Usuario> {
        val respuesta = servicio.listar().execute()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body().orEmpty().map { it.aUsuario() }
    }

    /** Devuelve false si la contraseña del administrador no es correcta. */
    fun cambiarRol(id: Long, rol: RolUsuario, admin: Usuario, contrasenaAdmin: String): Boolean {
        val datos = CambiarRolApi(rol.name, admin.correo, contrasenaAdmin)
        val respuesta = servicio.cambiarRol(id, datos).execute()
        if (respuesta.code() == 401) return false
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return true
    }

    fun eliminarUsuario(id: Long) {
        val respuesta = servicio.eliminar(id).execute()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
    }

    private fun UsuarioRespuestaApi.aUsuario() = Usuario(
        id = id,
        nombre = nombre,
        rut = rut,
        correo = correo,
        rol = RolUsuario.entries.find { it.name == rol } ?: RolUsuario.USUARIO
    )
}
