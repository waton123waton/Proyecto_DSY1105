package com.example.proyecto_dsy1105.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.data.AlmacenFotos
import com.example.proyecto_dsy1105.repository.SesionRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.IOException

data class PerfilUiState(
    val idUsuario: Long? = null,
    val imagenUri: Uri? = null,
    val mensaje: String = ""
)

class PerfilViewModel(
    private val sesion: SesionRepository,
    private val fotos: AlmacenFotos,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState: StateFlow<PerfilUiState> = _uiState.asStateFlow()

    /** Carga la foto de la cuenta. Al cambiar de cuenta, primero quita la foto anterior. */
    fun cargarFoto(idUsuario: Long) {
        if (_uiState.value.idUsuario == idUsuario) return
        _uiState.value = PerfilUiState(idUsuario = idUsuario)
        viewModelScope.launch {
            val uri = withContext(io) { sesion.obtenerFoto(idUsuario)?.let(fotos::obtenerUri) }
            _uiState.value = _uiState.value.copy(imagenUri = uri)
        }
    }

    fun actualizarImagenDesdeGaleria(idUsuario: Long, uri: Uri?) {
        if (uri != null) guardarFoto(idUsuario, uri)
    }

    fun actualizarImagenDesdeCamara(idUsuario: Long, uri: Uri?, capturaCorrecta: Boolean) {
        if (capturaCorrecta && uri != null) guardarFoto(idUsuario, uri)
    }

    fun limpiarMensaje() {
        _uiState.value = _uiState.value.copy(mensaje = "")
    }

    private fun guardarFoto(idUsuario: Long, uri: Uri) {
        viewModelScope.launch {
            val guardada = withContext(io) { reemplazarFoto(idUsuario, uri) }
            _uiState.value = if (guardada != null) {
                PerfilUiState(idUsuario, guardada, "Foto de perfil guardada")
            } else {
                _uiState.value.copy(mensaje = "No se pudo guardar la fotografía")
            }
        }
    }

    /** Copia la foto nueva, la registra en Room y borra el archivo anterior. */
    private fun reemplazarFoto(idUsuario: Long, uri: Uri): Uri? =
        try {
            val anterior = sesion.obtenerFoto(idUsuario)
            val nueva = fotos.copiar(uri)
            if (sesion.guardarFoto(idUsuario, nueva)) {
                anterior?.let(fotos::borrar)
                fotos.obtenerUri(nueva)
            } else {
                fotos.borrar(nueva)
                null
            }
        } catch (e: IOException) {
            null
        } catch (e: SecurityException) {
            null
        }
}
