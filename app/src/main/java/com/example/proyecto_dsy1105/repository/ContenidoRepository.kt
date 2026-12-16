package com.example.proyecto_dsy1105.repository

import com.example.proyecto_dsy1105.model.ElementoContenido
import com.example.proyecto_dsy1105.model.Indicador
import com.example.proyecto_dsy1105.model.Producto
import com.example.proyecto_dsy1105.model.Programa
import com.example.proyecto_dsy1105.network.ClienteMicroservicios
import com.example.proyecto_dsy1105.network.ServicioCatalogoApi
import com.example.proyecto_dsy1105.network.ServicioImpactoApi
import com.example.proyecto_dsy1105.network.ServicioProgramasApi
import retrofit2.Call
import retrofit2.HttpException

/**
 * CRUD común de los contenidos. Cada subclase solo indica qué llamada
 * de su microservicio corresponde a cada operación.
 */
abstract class ContenidoRepository<T : ElementoContenido> {

    protected abstract fun listar(): Call<List<T>>
    protected abstract fun crear(elemento: T): Call<T>
    protected abstract fun actualizar(id: Long, elemento: T): Call<T>
    protected abstract fun borrar(id: Long): Call<Void>

    fun obtenerTodos(): List<T> = ejecutar(listar()).orEmpty()

    /** Sin id es un elemento nuevo (POST); con id ya existe (PUT). */
    fun guardar(elemento: T) {
        val id = elemento.id
        ejecutar(if (id == null) crear(elemento) else actualizar(id, elemento))
    }

    fun eliminar(id: Long) {
        ejecutar(borrar(id))
    }

    private fun <R> ejecutar(llamada: Call<R>): R? {
        val respuesta = llamada.execute()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body()
    }
}

class ProgramaRepository(
    private val servicio: ServicioProgramasApi =
        ClienteMicroservicios.crear(8083, ServicioProgramasApi::class.java)
) : ContenidoRepository<Programa>() {
    override fun listar() = servicio.listar()
    override fun crear(elemento: Programa) = servicio.crear(elemento)
    override fun actualizar(id: Long, elemento: Programa) = servicio.actualizar(id, elemento)
    override fun borrar(id: Long) = servicio.eliminar(id)
}

class ProductoRepository(
    private val servicio: ServicioCatalogoApi =
        ClienteMicroservicios.crear(8082, ServicioCatalogoApi::class.java)
) : ContenidoRepository<Producto>() {
    override fun listar() = servicio.listar()
    override fun crear(elemento: Producto) = servicio.crear(elemento)
    override fun actualizar(id: Long, elemento: Producto) = servicio.actualizar(id, elemento)
    override fun borrar(id: Long) = servicio.eliminar(id)
}

class IndicadorRepository(
    private val servicio: ServicioImpactoApi =
        ClienteMicroservicios.crear(8084, ServicioImpactoApi::class.java)
) : ContenidoRepository<Indicador>() {
    override fun listar() = servicio.listar()
    override fun crear(elemento: Indicador) = servicio.crear(elemento)
    override fun actualizar(id: Long, elemento: Indicador) = servicio.actualizar(id, elemento)
    override fun borrar(id: Long) = servicio.eliminar(id)
}
