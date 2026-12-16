package com.example.proyecto_dsy1105.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.model.SolicitudContacto
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.conectar
import com.example.proyecto_dsy1105.repository.SolicitudContactoRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class AdminUiState(
    val cargando: Boolean = false,
    val solicitudes: List<SolicitudContacto> = emptyList(),
    val mensaje: String = "",
    val accesoPermitido: Boolean = false
)

class AdminViewModel(
    private val repository: SolicitudContactoRepository = SolicitudContactoRepository(),
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    private val _uiState =
        MutableStateFlow(AdminUiState())

    val uiState: StateFlow<AdminUiState> =
        _uiState.asStateFlow()

    fun cargarSolicitudes(usuario: Usuario?) {

        if (usuario?.rol?.puedeAtenderSolicitudes != true) {
            _uiState.value = AdminUiState(
                mensaje = "No tienes permisos para ver las solicitudes."
            )
            return
        }

        _uiState.value = AdminUiState(
            cargando = true,
            accesoPermitido = true
        )

        viewModelScope.launch {

            val resultado = withContext(io) {
                conectar { repository.obtenerSolicitudes() }
            }

            _uiState.value = when (resultado) {
                is Resultado.Exito -> AdminUiState(
                    solicitudes = resultado.dato,
                    accesoPermitido = true
                )

                is Resultado.Error -> AdminUiState(
                    mensaje = resultado.mensaje,
                    accesoPermitido = true
                )
            }
        }
    }

    fun actualizarEstado(usuario: Usuario?, id: String, nuevoEstado: String) {
        modificar(
            permitido = usuario?.rol?.puedeAtenderSolicitudes == true,
            mensajeExito = "Estado actualizado correctamente.",
            mensajeError = "No se pudo actualizar la solicitud."
        ) { repository.actualizarEstado(id, nuevoEstado) }
    }

    fun eliminarSolicitud(usuario: Usuario?, id: String) {
        modificar(
            permitido = usuario?.rol?.puedeAdministrar == true,
            mensajeExito = "Solicitud eliminada correctamente.",
            mensajeError = "No se pudo eliminar la solicitud."
        ) { repository.eliminarSolicitud(id) }
    }

    private fun modificar(
        permitido: Boolean,
        mensajeExito: String,
        mensajeError: String,
        operacion: () -> Boolean
    ) {
        if (!permitido) {
            _uiState.value = _uiState.value.copy(
                mensaje = "No tienes permisos para realizar esta acción."
            )
            return
        }

        if (_uiState.value.cargando) return

        _uiState.value = _uiState.value.copy(cargando = true, mensaje = "")

        viewModelScope.launch {
            val resultado = withContext(io) {
                conectar { if (operacion()) repository.obtenerSolicitudes() else null }
            }

            _uiState.value = when (resultado) {
                is Resultado.Error -> _uiState.value.copy(
                    cargando = false,
                    mensaje = resultado.mensaje
                )

                is Resultado.Exito -> if (resultado.dato != null) {
                    AdminUiState(
                        solicitudes = resultado.dato,
                        mensaje = mensajeExito,
                        accesoPermitido = true
                    )
                } else {
                    _uiState.value.copy(cargando = false, mensaje = mensajeError)
                }
            }
        }
    }

    fun limpiarMensaje() {
        _uiState.value = _uiState.value.copy(
            mensaje = ""
        )
    }

    fun limpiarDatos() {
        _uiState.value = AdminUiState()
    }
}
