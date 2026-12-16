package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.model.ElementoContenido
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.conectar
import com.example.proyecto_dsy1105.repository.ContenidoRepository
import com.example.proyecto_dsy1105.validacion.Validador
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Describe un campo del formulario: la pantalla lo dibuja y el ViewModel lo valida. */
class CampoFormulario(
    val clave: String,
    val etiqueta: String,
    val validador: Validador,
    val esNumero: Boolean = false
)

data class ContenidoUiState<T>(
    val cargando: Boolean = false,
    val elementos: List<T> = emptyList(),
    val mensaje: String = "",
    val esError: Boolean = false,
    val errores: Map<String, String> = emptyMap(),
    val guardado: Boolean = false
)

/**
 * Lógica común de las secciones Programas, Catálogo e Impacto.
 * Cada subclase define sus campos y cómo construir su elemento.
 */
abstract class ContenidoViewModel<T : ElementoContenido>(
    private val repository: ContenidoRepository<T>,
    private val io: CoroutineDispatcher
) : ViewModel() {

    abstract val campos: List<CampoFormulario>

    /** Textos iniciales del formulario al editar. */
    abstract fun valoresDe(elemento: T): Map<String, String>

    /** Crea el elemento con los textos ya validados. "anterior" es null si es nuevo. */
    protected abstract fun construir(anterior: T?, valores: Map<String, String>): T

    private val _uiState = MutableStateFlow(ContenidoUiState<T>())
    val uiState: StateFlow<ContenidoUiState<T>> = _uiState.asStateFlow()

    fun cargar() = ejecutar("") {}

    fun guardar(rol: RolUsuario?, anterior: T?, valores: Map<String, String>) {
        if (!tienePermiso(rol)) return

        val errores = campos
            .associate { it.clave to it.validador.validar(valores[it.clave].orEmpty()) }
            .filterValues { it.isNotEmpty() }
        _uiState.value = _uiState.value.copy(errores = errores)
        if (errores.isNotEmpty()) return

        val elemento = construir(anterior, valores.mapValues { it.value.trim() })
        ejecutar("Guardado correctamente.", guardado = true) { repository.guardar(elemento) }
    }

    fun eliminar(rol: RolUsuario?, elemento: T) {
        val id = elemento.id ?: return
        if (!tienePermiso(rol)) return
        ejecutar("Eliminado correctamente.") { repository.eliminar(id) }
    }

    /** Se llama al abrir o cerrar el formulario. */
    fun limpiarFormulario() {
        _uiState.value = _uiState.value.copy(
            errores = emptyMap(),
            mensaje = if (_uiState.value.guardado) _uiState.value.mensaje else "",
            guardado = false
        )
    }

    fun alEditar(clave: String) {
        _uiState.value = _uiState.value.copy(errores = _uiState.value.errores - clave, mensaje = "")
    }

    private fun tienePermiso(rol: RolUsuario?): Boolean {
        if (rol?.puedeGestionarContenido == true) return true
        mostrarError("Tu rol no permite modificar este contenido.")
        return false
    }

    /** Hace la operación y vuelve a pedir la lista, para mostrar lo que quedó en el servidor. */
    private fun ejecutar(mensajeExito: String, guardado: Boolean = false, operacion: () -> Unit) {
        if (_uiState.value.cargando) return
        _uiState.value = _uiState.value.copy(cargando = true, mensaje = "")
        viewModelScope.launch {
            val resultado = withContext(io) {
                conectar {
                    operacion()
                    repository.obtenerTodos()
                }
            }
            when (resultado) {
                is Resultado.Exito -> _uiState.value = ContenidoUiState(
                    elementos = resultado.dato,
                    mensaje = mensajeExito,
                    guardado = guardado
                )

                is Resultado.Error -> mostrarError(resultado.mensaje)
            }
        }
    }

    private fun mostrarError(mensaje: String) {
        _uiState.value = _uiState.value.copy(cargando = false, mensaje = mensaje, esError = true)
    }
}
