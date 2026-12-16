package com.example.proyecto_dsy1105.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyecto_dsy1105.network.ClienteFeriados
import com.example.proyecto_dsy1105.network.FeriadoApi
import com.example.proyecto_dsy1105.network.Resultado
import com.example.proyecto_dsy1105.network.ServicioFeriadosApi
import com.example.proyecto_dsy1105.network.conectar
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.HttpException
import java.time.LocalDate

data class EstadoFeriados(
    val cargando: Boolean = false,
    val feriados: List<FeriadoApi> = emptyList(),
    val error: String? = null
)

class FeriadosViewModel(
    private val servicio: ServicioFeriadosApi = ClienteFeriados.servicio,
    private val io: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {
    var estado by mutableStateOf(EstadoFeriados())
        private set

    init {
        cargar()
    }

    fun cargar() {
        if (estado.cargando) return

        estado = EstadoFeriados(cargando = true)
        viewModelScope.launch {
            val resultado = withContext(io) { conectar { proximosFeriados() } }
            estado = when (resultado) {
                is Resultado.Exito -> EstadoFeriados(feriados = resultado.dato)
                is Resultado.Error -> EstadoFeriados(error = resultado.mensaje)
            }
        }
    }

    /** Los próximos cinco. Si este año quedan menos, completa con los del año siguiente. */
    private fun proximosFeriados(): List<FeriadoApi> {
        val hoy = LocalDate.now()
        var resultados = consultar(hoy.year)
            .filter { LocalDate.parse(it.date) >= hoy }

        if (resultados.size < CANTIDAD) {
            resultados = resultados + consultar(hoy.year + 1)
        }
        return resultados.sortedBy { it.date }.take(CANTIDAD)
    }

    private fun consultar(year: Int): List<FeriadoApi> {
        val respuesta = servicio.obtenerFeriados(year).execute()
        if (!respuesta.isSuccessful) throw HttpException(respuesta)
        return respuesta.body().orEmpty()
    }

    private companion object {
        const val CANTIDAD = 5
    }
}
