package com.example.proyecto_dsy1105.validacion

/**
 * Clase base de las validaciones de formularios. Devuelve "" si el valor es correcto
 * o el mensaje de error que debe mostrar el campo.
 * Cada subclase sobrescribe validarFormato con su propia regla (polimorfismo).
 */
abstract class Validador(private val mensajeVacio: String) {

    fun validar(valor: String): String =
        if (valor.isBlank()) mensajeVacio else validarFormato(valor)

    protected abstract fun validarFormato(valor: String): String
}

class ValidadorTexto(
    mensajeVacio: String,
    private val minimo: Int,
    private val mensajeCorto: String,
    private val maximo: Int = 255
) : Validador(mensajeVacio) {
    override fun validarFormato(valor: String): String = when {
        valor.trim().length < minimo -> mensajeCorto
        valor.trim().length > maximo -> "No puede superar los $maximo caracteres."
        else -> ""
    }
}

class ValidadorNumero(
    mensajeVacio: String,
    private val minimo: Int,
    private val maximo: Int = Int.MAX_VALUE
) : Validador(mensajeVacio) {
    override fun validarFormato(valor: String): String {
        val numero = valor.trim().toIntOrNull() ?: return "Ingresa un número entero válido."
        return when {
            numero < minimo -> "El valor mínimo es $minimo."
            numero > maximo -> "El valor máximo es $maximo."
            else -> ""
        }
    }
}

class ValidadorCorreo : Validador("Debes ingresar tu correo.") {
    private val formato =
        Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9-]+(\\.[A-Za-z0-9-]+)*\\.[A-Za-z]{2,}$")

    override fun validarFormato(valor: String): String =
        if (formato.matches(valor.trim())) "" else "Ingresa un correo electrónico válido."
}

class ValidadorContrasena : Validador("Debes ingresar una contraseña.") {
    override fun validarFormato(valor: String): String =
        if (valor.length >= 8) "" else "La contraseña debe tener al menos 8 caracteres."
}

class ValidadorRut : Validador("Debes ingresar tu RUT.") {

    override fun validarFormato(valor: String): String =
        if (digitoCorrecto(valor)) "" else "El RUT ingresado no es válido."

    private fun digitoCorrecto(rut: String): Boolean {
        val limpio = rut.uppercase()
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")

        if (!limpio.matches(Regex("[0-9]{7,8}[0-9K]"))) return false

        // Módulo 11: los números del cuerpo se multiplican por 2, 3, 4, 5, 6, 7, 2, 3...
        var suma = 0
        var multiplicador = 2
        for (numero in limpio.dropLast(1).reversed()) {
            suma += numero.digitToInt() * multiplicador
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }

        val digitoCalculado = when (val resultado = 11 - (suma % 11)) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.digitToChar()
        }
        return limpio.last() == digitoCalculado
    }
}
