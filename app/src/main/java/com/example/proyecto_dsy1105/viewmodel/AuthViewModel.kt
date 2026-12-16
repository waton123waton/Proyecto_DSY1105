package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.conectar
import com.example.proyecto_dsy1105.repository.ResultadoPerfil
import com.example.proyecto_dsy1105.repository.ResultadoRegistro
import com.example.proyecto_dsy1105.repository.SesionRepository
import com.example.proyecto_dsy1105.repository.UsuarioRepository
import com.example.proyecto_dsy1105.validacion.ValidadorContrasena
import com.example.proyecto_dsy1105.validacion.ValidadorCorreo
import com.example.proyecto_dsy1105.validacion.ValidadorRut
import com.example.proyecto_dsy1105.validacion.ValidadorTexto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Campo { NOMBRE, RUT, CORREO, CONTRASENA, CONFIRMACION }

data class AuthUiState(
    val cargando: Boolean = false,
    val mensaje: String = "",
    val mensajeExito: String = "",
    val usuario: Usuario? = null,
    val operacionExitosa: Boolean = false,
    val errores: Map<Campo, String> = emptyMap(),
    val restaurando: Boolean = false
)

class AuthViewModel(
    private val sesion: SesionRepository,
    private val repository: UsuarioRepository = UsuarioRepository(),
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState(restaurando = true))
    val uiState: StateFlow<AuthUiState> = _uiState

    init {
        // Recupera de Room la sesión que quedó abierta la última vez.
        viewModelScope.launch {
            _uiState.value = AuthUiState(usuario = withContext(io) { sesion.obtenerSesion() })
        }
    }

    private val validadorNombre = ValidadorTexto(
        "Debes ingresar tu nombre.", 3, "El nombre debe tener al menos 3 caracteres."
    )
    private val validadorRut = ValidadorRut()
    private val validadorCorreo = ValidadorCorreo()
    private val validadorContrasena = ValidadorContrasena()
    private val validadorContrasenaActual = ValidadorTexto("Debes ingresar tu contraseña.", 1, "")

    fun registrar(
        nombre: String,
        rut: String,
        correo: String,
        contrasena: String,
        confirmarContrasena: String
    ) {
        val valido = validar(
            Campo.NOMBRE to validadorNombre.validar(nombre),
            Campo.RUT to validadorRut.validar(rut),
            Campo.CORREO to validadorCorreo.validar(correo),
            Campo.CONTRASENA to validadorContrasena.validar(contrasena),
            Campo.CONFIRMACION to validarConfirmacion(contrasena, confirmarContrasena)
        )
        if (!valido) return

        ejecutar({ repository.registrarUsuario(nombre, rut, correo, contrasena) }) { resultado ->
            when (resultado) {
                ResultadoRegistro.EXITO -> AuthUiState(
                    operacionExitosa = true,
                    mensajeExito = "Cuenta registrada correctamente. Ya puedes iniciar sesión."
                )

                ResultadoRegistro.RUT_EXISTENTE ->
                    errorEn(Campo.RUT, "Este RUT ya está registrado.")

                ResultadoRegistro.CORREO_EXISTENTE ->
                    errorEn(Campo.CORREO, "Este correo ya está registrado.")

                ResultadoRegistro.ERROR_GUARDADO ->
                    AuthUiState(mensaje = "No se pudo guardar la cuenta.")
            }
        }
    }

    fun iniciarSesion(correo: String, contrasena: String) {
        val valido = validar(
            Campo.CORREO to validadorCorreo.validar(correo),
            Campo.CONTRASENA to validadorContrasenaActual.validar(contrasena)
        )
        if (!valido) return

        ejecutar({
            repository.iniciarSesion(correo, contrasena)?.also { sesion.guardarSesion(it) }
        }) { usuario ->
            if (usuario != null) {
                AuthUiState(usuario = usuario)
            } else {
                AuthUiState(mensaje = "Correo o contraseña incorrectos.")
            }
        }
    }

    fun recuperarContrasena(correo: String, rut: String, nueva: String, confirmar: String) {
        val valido = validar(
            Campo.CORREO to validadorCorreo.validar(correo),
            Campo.RUT to validadorRut.validar(rut),
            Campo.CONTRASENA to validadorContrasena.validar(nueva),
            Campo.CONFIRMACION to validarConfirmacion(nueva, confirmar)
        )
        if (!valido) return

        ejecutar({ repository.recuperarContrasena(correo, rut, nueva) }) { cambiada ->
            if (cambiada) {
                AuthUiState(
                    operacionExitosa = true,
                    mensajeExito = "Contraseña actualizada. Ya puedes iniciar sesión."
                )
            } else {
                AuthUiState(mensaje = "El correo y el RUT no coinciden con una cuenta.")
            }
        }
    }

    fun actualizarPerfil(nombre: String, correo: String, contrasena: String) {
        val usuario = _uiState.value.usuario ?: return
        val valido = validar(
            Campo.NOMBRE to validadorNombre.validar(nombre),
            Campo.CORREO to validadorCorreo.validar(correo),
            Campo.CONTRASENA to validadorContrasenaActual.validar(contrasena)
        )
        if (!valido) return

        val editado = usuario.copy(nombre = nombre.trim(), correo = correo.trim().lowercase())
        ejecutar({
            repository.actualizarPerfil(usuario.id, editado.nombre, editado.correo, contrasena)
                .also { if (it == ResultadoPerfil.EXITO) sesion.guardarSesion(editado) }
        }) { resultado ->
            when (resultado) {
                ResultadoPerfil.EXITO -> AuthUiState(
                    usuario = editado,
                    operacionExitosa = true,
                    mensajeExito = "Perfil actualizado correctamente."
                )

                ResultadoPerfil.CONTRASENA_INCORRECTA ->
                    errorEn(Campo.CONTRASENA, "La contraseña no es correcta.")

                ResultadoPerfil.CORREO_EXISTENTE ->
                    errorEn(Campo.CORREO, "Este correo ya está registrado.")
            }
        }
    }

    private fun validarConfirmacion(contrasena: String, confirmacion: String): String =
        if (contrasena == confirmacion) "" else "Las contraseñas no coinciden."

    /** Publica los errores de cada campo. Devuelve true si el formulario se puede enviar. */
    private fun validar(vararg campos: Pair<Campo, String>): Boolean {
        if (_uiState.value.cargando) return false
        val errores = campos.toMap().filterValues { it.isNotEmpty() }
        _uiState.value = AuthUiState(usuario = _uiState.value.usuario, errores = errores)
        return errores.isEmpty()
    }

    private fun errorEn(campo: Campo, mensaje: String) =
        AuthUiState(usuario = _uiState.value.usuario, errores = mapOf(campo to mensaje))

    /** Llama al repositorio fuera del hilo principal y convierte la respuesta en un estado. */
    private fun <T> ejecutar(llamada: () -> T, alResponder: (T) -> AuthUiState) {
        _uiState.value = _uiState.value.copy(cargando = true)
        viewModelScope.launch {
            val resultado = withContext(io) { conectar(llamada) }
            _uiState.value = when (resultado) {
                is Resultado.Exito -> alResponder(resultado.dato)
                is Resultado.Error -> _uiState.value.copy(cargando = false, mensaje = resultado.mensaje)
            }
        }
    }

    fun informarPermisoRedDenegado() {
        _uiState.value = _uiState.value.copy(
            mensaje = "En los ajustes de esta aplicación, abre Permisos y permite el acceso a dispositivos cercanos."
        )
    }

    /** Al volver a escribir en un campo desaparecen su error y el mensaje general. */
    fun alEditar(campo: Campo) {
        _uiState.value = _uiState.value.copy(
            mensaje = "",
            mensajeExito = "",
            errores = _uiState.value.errores - campo
        )
    }

    /** Se llama al navegar tras un éxito: conserva el mensaje para la pantalla siguiente. */
    fun confirmarExito() {
        _uiState.value = _uiState.value.copy(operacionExitosa = false)
    }

    fun limpiarMensaje() {
        _uiState.value = AuthUiState(usuario = _uiState.value.usuario)
    }

    fun cerrarSesion() {
        _uiState.value = AuthUiState()
        viewModelScope.launch(io) { sesion.cerrarSesion() }
    }
}
