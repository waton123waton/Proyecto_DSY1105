package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.model.SolicitudContacto
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.conectar
import com.example.proyecto_dsy1105.repository.SolicitudContactoRepository
import com.example.proyecto_dsy1105.validacion.ValidadorCorreo
import com.example.proyecto_dsy1105.validacion.ValidadorTexto
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.UUID

data class ContactoUiState(
    val cargando: Boolean = false,
    val mensaje: String = "",
    val guardadoExitoso: Boolean = false,
    val errorNombre: String = "",
    val errorCorreo: String = "",
    val errorTipoColaboracion: String = "",
    val errorMensaje: String = ""
)

class ContactoViewModel(
    private val repository: SolicitudContactoRepository = SolicitudContactoRepository(),
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(ContactoUiState())

    val uiState: StateFlow<ContactoUiState> =
        _uiState.asStateFlow()

    private val validadorNombre = ValidadorTexto(
        "Debes ingresar tu nombre.", 3, "El nombre debe tener al menos 3 caracteres.", 150
    )
    private val validadorCorreo = ValidadorCorreo()
    private val validadorTipo = ValidadorTexto(
        "Selecciona un tipo de colaboración.", 1, "Selecciona un tipo de colaboración."
    )
    private val validadorMensaje = ValidadorTexto(
        "Debes escribir un mensaje.", 10, "El mensaje debe tener al menos 10 caracteres.", 2000
    )

    fun informarPermisoRedDenegado() {
        _uiState.value = ContactoUiState(
            mensaje = "En los ajustes de esta aplicación, abre Permisos y permite el acceso a dispositivos cercanos."
        )
    }

    fun limpiarResultado() {
        _uiState.value = ContactoUiState()
    }

    fun enviarSolicitud(
        nombre: String,
        correo: String,
        tipoColaboracion: String,
        mensaje: String
    ) {

        if (_uiState.value.cargando) {
            return
        }

        val errorNombre = validadorNombre.validar(nombre)
        val errorCorreo = validadorCorreo.validar(correo)
        val errorTipo = validadorTipo.validar(tipoColaboracion)
        val errorMensaje = validadorMensaje.validar(mensaje)

        val tieneErrores =
            errorNombre.isNotEmpty() ||
                    errorCorreo.isNotEmpty() ||
                    errorTipo.isNotEmpty() ||
                    errorMensaje.isNotEmpty()

        if (tieneErrores) {

            _uiState.value = ContactoUiState(
                mensaje = "Revisa los campos indicados.",
                errorNombre = errorNombre,
                errorCorreo = errorCorreo,
                errorTipoColaboracion = errorTipo,
                errorMensaje = errorMensaje
            )

            return
        }

        _uiState.value = ContactoUiState(
            cargando = true
        )

        viewModelScope.launch {

            val solicitud = SolicitudContacto(
                id = UUID.randomUUID().toString(),
                nombre = nombre.trim(),
                correo = correo.trim().lowercase(),
                tipoColaboracion = tipoColaboracion.trim(),
                mensaje = mensaje.trim(),
                estado = "Pendiente"
            )

            val resultado = withContext(io) {
                conectar { repository.guardarSolicitud(solicitud) }
            }

            _uiState.value = when (resultado) {
                is Resultado.Error -> ContactoUiState(mensaje = resultado.mensaje)

                is Resultado.Exito -> if (resultado.dato) {
                    ContactoUiState(
                        mensaje = "Solicitud enviada correctamente.",
                        guardadoExitoso = true
                    )
                } else {
                    ContactoUiState(mensaje = "No se pudo guardar la solicitud.")
                }
            }
        }
    }
}
