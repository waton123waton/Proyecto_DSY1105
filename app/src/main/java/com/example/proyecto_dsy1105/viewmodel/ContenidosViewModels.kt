package com.example.proyecto_dsy1105.viewmodel

import com.example.proyecto_dsy1105.model.Indicador
import com.example.proyecto_dsy1105.model.Producto
import com.example.proyecto_dsy1105.model.Programa
import com.example.proyecto_dsy1105.repository.ContenidoRepository
import com.example.proyecto_dsy1105.repository.IndicadorRepository
import com.example.proyecto_dsy1105.repository.ProductoRepository
import com.example.proyecto_dsy1105.repository.ProgramaRepository
import com.example.proyecto_dsy1105.validacion.ValidadorNumero
import com.example.proyecto_dsy1105.validacion.ValidadorTexto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class ProgramasViewModel(
    repository: ContenidoRepository<Programa> = ProgramaRepository(),
    io: CoroutineDispatcher = Dispatchers.IO
) : ContenidoViewModel<Programa>(repository, io) {

    override val campos = listOf(
        CampoFormulario("titulo", "Título", ValidadorTexto("Debes ingresar el título.", 3, "Mínimo 3 caracteres.")),
        CampoFormulario("modalidad", "Modalidad", ValidadorTexto("Debes ingresar la modalidad.", 3, "Mínimo 3 caracteres.")),
        CampoFormulario("descripcion", "Descripción", ValidadorTexto("Debes ingresar la descripción.", 10, "Mínimo 10 caracteres.")),
        CampoFormulario("cupos", "Cupos", ValidadorNumero("Debes ingresar los cupos.", 1), esNumero = true)
    )

    override fun valoresDe(elemento: Programa) = mapOf(
        "titulo" to elemento.titulo,
        "modalidad" to elemento.modalidad,
        "descripcion" to elemento.descripcion.orEmpty(),
        "cupos" to (elemento.cupos ?: 1).toString()
    )

    override fun construir(anterior: Programa?, valores: Map<String, String>) = Programa(
        id = anterior?.id,
        titulo = valores.getValue("titulo"),
        modalidad = valores.getValue("modalidad"),
        descripcion = valores.getValue("descripcion"),
        cupos = valores.getValue("cupos").toInt(),
        activo = anterior?.activo ?: true
    )
}

class CatalogoViewModel(
    repository: ContenidoRepository<Producto> = ProductoRepository(),
    io: CoroutineDispatcher = Dispatchers.IO
) : ContenidoViewModel<Producto>(repository, io) {

    override val campos = listOf(
        CampoFormulario("nombre", "Nombre", ValidadorTexto("Debes ingresar el nombre.", 3, "Mínimo 3 caracteres.")),
        CampoFormulario("categoria", "Categoría", ValidadorTexto("Debes ingresar la categoría.", 3, "Mínimo 3 caracteres.")),
        CampoFormulario("descripcion", "Descripción", ValidadorTexto("Debes ingresar la descripción.", 10, "Mínimo 10 caracteres.")),
        CampoFormulario("precio", "Precio", ValidadorNumero("Debes ingresar el precio.", 0), esNumero = true),
        CampoFormulario("stock", "Stock", ValidadorNumero("Debes ingresar el stock.", 0), esNumero = true)
    )

    override fun valoresDe(elemento: Producto) = mapOf(
        "nombre" to elemento.nombre,
        "categoria" to elemento.categoria,
        "descripcion" to elemento.descripcion.orEmpty(),
        "precio" to (elemento.precio ?: 0).toString(),
        "stock" to (elemento.stock ?: 0).toString()
    )

    override fun construir(anterior: Producto?, valores: Map<String, String>) = Producto(
        id = anterior?.id,
        nombre = valores.getValue("nombre"),
        categoria = valores.getValue("categoria"),
        descripcion = valores.getValue("descripcion"),
        precio = valores.getValue("precio").toInt(),
        stock = valores.getValue("stock").toInt()
    )
}

class ImpactoViewModel(
    repository: ContenidoRepository<Indicador> = IndicadorRepository(),
    io: CoroutineDispatcher = Dispatchers.IO
) : ContenidoViewModel<Indicador>(repository, io) {

    override val campos = listOf(
        CampoFormulario("nombre", "Indicador", ValidadorTexto("Debes ingresar el nombre.", 3, "Mínimo 3 caracteres.", 120)),
        CampoFormulario("anio", "Año", ValidadorNumero("Debes ingresar el año.", 2000, 2100), esNumero = true),
        CampoFormulario("cantidad", "Cantidad", ValidadorNumero("Debes ingresar la cantidad.", 0), esNumero = true)
    )

    override fun valoresDe(elemento: Indicador) = mapOf(
        "nombre" to elemento.nombre,
        "anio" to elemento.anio.toString(),
        "cantidad" to elemento.cantidad.toString()
    )

    override fun construir(anterior: Indicador?, valores: Map<String, String>) = Indicador(
        id = anterior?.id,
        nombre = valores.getValue("nombre"),
        anio = valores.getValue("anio").toInt(),
        cantidad = valores.getValue("cantidad").toInt()
    )
}
