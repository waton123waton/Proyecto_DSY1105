package com.example.proyecto_dsy1105.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Tabla local: cuentas que han iniciado sesión en este teléfono. Nunca guarda la contraseña. */
@Entity(tableName = "cuentas")
data class Cuenta(
    @PrimaryKey val id: Long,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rol: String,
    val foto: String?,
    val sesionActiva: Boolean
)
