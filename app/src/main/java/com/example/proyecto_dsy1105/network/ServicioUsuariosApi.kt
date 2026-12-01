package com.example.proyecto_dsy1105.network

import retrofit2.Call
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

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
    val correo: String
)

interface ServicioUsuariosApi {
    @POST("api/usuarios/registro")
    fun registrar(@Body datos: RegistroUsuarioApi): Call<UsuarioRespuestaApi>

    @POST("api/usuarios/login")
    fun iniciarSesion(@Body datos: CredencialesApi): Call<UsuarioRespuestaApi>
}

object ClienteUsuarios {
    val servicio: ServicioUsuariosApi by lazy {
        Retrofit.Builder()
            .baseUrl("http://10.0.2.2:8081/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ServicioUsuariosApi::class.java)
    }
}
