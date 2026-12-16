package com.example.proyecto_dsy1105.repository

import android.content.Context
import android.database.sqlite.SQLiteException
import com.example.proyecto_dsy1105.data.CorpalivDatabase
import com.example.proyecto_dsy1105.data.Cuenta
import com.example.proyecto_dsy1105.data.CuentaDao
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario

/** Sesión y foto guardadas en el teléfono con Room. Si la base falla, la app sigue funcionando. */
class SesionRepository(private val dao: CuentaDao) {

    constructor(context: Context) : this(CorpalivDatabase.obtener(context).cuentaDao())

    fun obtenerSesion(): Usuario? = intentar(null) {
        dao.obtenerActiva()?.let { cuenta ->
            Usuario(
                id = cuenta.id,
                nombre = cuenta.nombre,
                rut = cuenta.rut,
                correo = cuenta.correo,
                rol = RolUsuario.entries.find { it.name == cuenta.rol } ?: RolUsuario.USUARIO
            )
        }
    }

    /** Guarda la cuenta como sesión activa y conserva la foto que ya tenía. */
    fun guardarSesion(usuario: Usuario): Boolean = intentar(false) {
        val anterior = dao.buscar(usuario.id)?.takeIf { it.rut == usuario.rut }
        dao.activar(
            Cuenta(
                id = usuario.id,
                nombre = usuario.nombre,
                rut = usuario.rut,
                correo = usuario.correo,
                rol = usuario.rol.name,
                foto = anterior?.foto,
                sesionActiva = true
            )
        )
        true
    }

    fun cerrarSesion(): Boolean = intentar(false) {
        dao.cerrarSesiones()
        true
    }

    fun obtenerFoto(idUsuario: Long): String? = intentar(null) { dao.buscar(idUsuario)?.foto }

    fun guardarFoto(idUsuario: Long, archivo: String): Boolean =
        intentar(false) { dao.guardarFoto(idUsuario, archivo) > 0 }

    private fun <T> intentar(siFalla: T, operacion: () -> T): T =
        try {
            operacion()
        } catch (e: SQLiteException) {
            siFalla
        }
}
