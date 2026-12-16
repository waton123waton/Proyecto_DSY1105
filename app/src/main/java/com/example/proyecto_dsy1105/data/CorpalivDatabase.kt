package com.example.proyecto_dsy1105.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(entities = [Cuenta::class], version = 1, exportSchema = false)
abstract class CorpalivDatabase : RoomDatabase() {

    abstract fun cuentaDao(): CuentaDao

    companion object {
        @Volatile
        private var instancia: CorpalivDatabase? = null

        /** Toda la app comparte una sola conexión a la base de datos. */
        fun obtener(context: Context): CorpalivDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    CorpalivDatabase::class.java,
                    "corpaliv.db"
                ).build().also { instancia = it }
            }
    }
}
