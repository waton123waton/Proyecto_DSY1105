package com.example.proyecto_dsy1105.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

/** Crea los servicios Retrofit de los microservicios propios. La API externa usa ClienteFeriados. */
object ClienteMicroservicios {
    // 10.0.2.2 es el computador visto desde el emulador de Android.
    private const val HOST = "10.0.2.2"

    fun <T> crear(puerto: Int, servicio: Class<T>): T =
        Retrofit.Builder()
            .baseUrl("http://$HOST:$puerto/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(servicio)
}
