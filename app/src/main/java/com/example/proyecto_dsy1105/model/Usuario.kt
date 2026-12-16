package com.example.proyecto_dsy1105.model

/** Roles de ms-usuarios. Cada rol declara lo que puede hacer dentro de la app. */
enum class RolUsuario(
    val etiqueta: String,
    val puedeAtenderSolicitudes: Boolean,
    val puedeGestionarContenido: Boolean,
    val puedeAdministrar: Boolean
) {
    USUARIO("Usuario", false, false, false),
    VOLUNTARIO("Voluntario", true, false, false),
    COORDINADOR("Coordinador", true, true, false),
    ADMINISTRADOR("Administrador", true, true, true)
}

data class Usuario(
    val id: Long = 0,
    val nombre: String,
    val rut: String,
    val correo: String,
    val rol: RolUsuario = RolUsuario.USUARIO
)
