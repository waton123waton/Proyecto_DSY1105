package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.conectar
import com.example.proyecto_dsy1105.repository.UsuarioRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class UsuariosUiState(
    val cargando: Boolean = false,
    val usuarios: List<Usuario> = emptyList(),
    val mensaje: String = "",
    val esError: Boolean = false
)

/** Gestión de cuentas, exclusiva del rol ADMINISTRADOR. */
class UsuariosViewModel(
    private val repository: UsuarioRepository = UsuarioRepository(),
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuariosUiState())
    val uiState: StateFlow<UsuariosUiState> = _uiState.asStateFlow()

    fun cargar(admin: Usuario) {
        if (!admin.rol.puedeAdministrar) return mostrarError("No tienes permisos de administrador.")
        ejecutar("") { null }
    }

    fun cambiarRol(admin: Usuario, id: Long, rol: RolUsuario, contrasena: String) {
        if (!puedeModificar(admin, id)) return
        if (contrasena.isBlank()) return mostrarError("Debes confirmar con tu contraseña.")
        ejecutar("Rol actualizado correctamente.") {
            if (repository.cambiarRol(id, rol, admin, contrasena)) null
            else "La contraseña de administrador no es correcta."
        }
    }

    fun eliminar(admin: Usuario, id: Long) {
        if (!puedeModificar(admin, id)) return
        ejecutar("Cuenta eliminada correctamente.") {
            repository.eliminarUsuario(id)
            null
        }
    }

    private fun puedeModificar(admin: Usuario, id: Long): Boolean {
        when {
            !admin.rol.puedeAdministrar -> mostrarError("No tienes permisos de administrador.")
            admin.id == id -> mostrarError("No puedes modificar tu propia cuenta.")
            else -> return true
        }
        return false
    }

    /** La operación devuelve null si salió bien o el mensaje de error. Después recarga la lista. */
    private fun ejecutar(mensajeExito: String, operacion: () -> String?) {
        if (_uiState.value.cargando) return
        _uiState.value = _uiState.value.copy(cargando = true, mensaje = "")
        viewModelScope.launch {
            val resultado = withContext(io) {
                conectar {
                    val error = operacion()
                    UsuariosUiState(
                        usuarios = repository.obtenerUsuarios(),
                        mensaje = error ?: mensajeExito,
                        esError = error != null
                    )
                }
            }
            when (resultado) {
                is Resultado.Exito -> _uiState.value = resultado.dato
                is Resultado.Error -> mostrarError(resultado.mensaje)
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.value = _uiState.value.copy(cargando = false, mensaje = mensaje, esError = true)
    }
}
