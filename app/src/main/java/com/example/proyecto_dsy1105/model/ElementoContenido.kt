package com.example.proyecto_dsy1105.model

/**
 * Clase base de los contenidos que administra CORPALIV.
 * La interfaz muestra cualquier elemento con encabezado() y detalle(),
 * y cada subclase decide qué texto entrega (polimorfismo).
 */
abstract class ElementoContenido {
    /** Es null mientras el elemento no se guarda en su microservicio. */
    abstract val id: Long?
    abstract fun encabezado(): String
    abstract fun detalle(): String
}

data class Programa(
    override val id: Long?,
    val titulo: String,
    val modalidad: String,
    val descripcion: String?,
    val cupos: Int?,
    val activo: Boolean? = true
) : ElementoContenido() {
    override fun encabezado() = titulo
    override fun detalle() = "${descripcion.orEmpty()}\nModalidad: $modalidad\nCupos: ${cupos ?: 0}"
}

data class Producto(
    override val id: Long?,
    val nombre: String,
    val categoria: String,
    val descripcion: String?,
    val precio: Int?,
    val stock: Int?
) : ElementoContenido() {
    override fun encabezado() = nombre
    override fun detalle() =
        "${descripcion.orEmpty()}\nCategoría: $categoria\nPrecio: $${precio ?: 0}\nStock: ${stock ?: 0}"
}

data class Indicador(
    override val id: Long?,
    val nombre: String,
    val anio: Int,
    val cantidad: Int
) : ElementoContenido() {
    override fun encabezado() = "$nombre: $cantidad"
    override fun detalle() = "Año: $anio"
}
