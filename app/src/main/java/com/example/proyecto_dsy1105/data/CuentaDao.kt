package com.example.proyecto_dsy1105.data

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert

/** Operaciones sobre la tabla "cuentas". Room genera el código al compilar. */
@Dao
interface CuentaDao {
    @Query("SELECT * FROM cuentas WHERE sesionActiva = 1 LIMIT 1")
    fun obtenerActiva(): Cuenta?

    @Query("SELECT * FROM cuentas WHERE id = :id")
    fun buscar(id: Long): Cuenta?

    /** Inserta la cuenta o la actualiza si el id ya existe. */
    @Upsert
    fun guardar(cuenta: Cuenta)

    @Query("UPDATE cuentas SET sesionActiva = 0")
    fun cerrarSesiones()

    /** Devuelve cuántas filas cambió. */
    @Query("UPDATE cuentas SET foto = :archivo WHERE id = :id")
    fun guardarFoto(id: Long, archivo: String): Int

    /** Las dos operaciones se aplican juntas: nunca quedan dos sesiones activas. */
    @Transaction
    fun activar(cuenta: Cuenta) {
        cerrarSesiones()
        guardar(cuenta)
    }
}
