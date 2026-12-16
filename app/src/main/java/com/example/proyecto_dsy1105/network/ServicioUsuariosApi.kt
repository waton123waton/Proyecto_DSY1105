package com.example.proyecto_dsy1105.network

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

class RegistroUsuarioApi(
    val nombre: String,
    val rut: String,
    val correo: String,
    val password: String
)

class CredencialesApi(val correo: String, val password: String)

data class UsuarioRespuestaApi(
    val id: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rol: String?
)

class PerfilApi(val nombre: String, val correo: String, val password: String)

class RecuperarContrasenaApi(val correo: String, val rut: String, val passwordNueva: String)

class CambiarRolApi(val rol: String, val correoAdmin: String, val passwordAdmin: String)

interface ServicioUsuariosApi {
    @POST("api/usuarios/registro")
    fun registrar(@Body datos: RegistroUsuarioApi): Call<UsuarioRespuestaApi>

    @POST("api/usuarios/login")
    fun iniciarSesion(@Body datos: CredencialesApi): Call<UsuarioRespuestaApi>

    @POST("api/usuarios/recuperar")
    fun recuperarContrasena(@Body datos: RecuperarContrasenaApi): Call<Void>

    @PUT("api/usuarios/{id}/perfil")
    fun actualizarPerfil(@Path("id") id: Long, @Body datos: PerfilApi): Call<UsuarioRespuestaApi>

    @GET("api/usuarios")
    fun listar(): Call<List<UsuarioRespuestaApi>>

    @PUT("api/usuarios/{id}/rol")
    fun cambiarRol(@Path("id") id: Long, @Body datos: CambiarRolApi): Call<UsuarioRespuestaApi>

    @DELETE("api/usuarios/{id}")
    fun eliminar(@Path("id") id: Long): Call<Void>
}

object ClienteUsuarios {
    val servicio: ServicioUsuariosApi by lazy {
        ClienteMicroservicios.crear(8081, ServicioUsuariosApi::class.java)
    }
}
