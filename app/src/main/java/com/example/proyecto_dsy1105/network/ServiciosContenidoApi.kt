package com.example.proyecto_dsy1105.network

import com.example.proyecto_dsy1105.model.Indicador
import com.example.proyecto_dsy1105.model.Producto
import com.example.proyecto_dsy1105.model.Programa
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** ms-programas (8083) */
interface ServicioProgramasApi {
    @GET("api/programas")
    fun listar(): Call<List<Programa>>

    @POST("api/programas")
    fun crear(@Body programa: Programa): Call<Programa>

    @PUT("api/programas/{id}")
    fun actualizar(@Path("id") id: Long, @Body programa: Programa): Call<Programa>

    @DELETE("api/programas/{id}")
    fun eliminar(@Path("id") id: Long): Call<Void>
}

/** ms-catalogo (8082) */
interface ServicioCatalogoApi {
    @GET("api/productos")
    fun listar(): Call<List<Producto>>

    @POST("api/productos")
    fun crear(@Body producto: Producto): Call<Producto>

    @PUT("api/productos/{id}")
    fun actualizar(@Path("id") id: Long, @Body producto: Producto): Call<Producto>

    @DELETE("api/productos/{id}")
    fun eliminar(@Path("id") id: Long): Call<Void>
}

/** ms-impacto (8084) */
interface ServicioImpactoApi {
    @GET("api/indicadores")
    fun listar(): Call<List<Indicador>>

    @POST("api/indicadores")
    fun crear(@Body indicador: Indicador): Call<Indicador>

    @PUT("api/indicadores/{id}")
    fun actualizar(@Path("id") id: Long, @Body indicador: Indicador): Call<Indicador>

    @DELETE("api/indicadores/{id}")
    fun eliminar(@Path("id") id: Long): Call<Void>
}
