package com.example.proyecto_dsy1105.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyecto_dsy1105.model.ElementoContenido
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.ui.screens.accionConRedLocal
import com.example.proyecto_dsy1105.viewmodel.ContenidoViewModel

/**
 * Lista de elementos de un microservicio. Sirve para programas, productos e indicadores.
 * Los botones para crear, editar y eliminar solo aparecen si el rol lo permite.
 */
@Composable
fun <T : ElementoContenido> SeccionContenido(
    viewModel: ContenidoViewModel<T>,
    rol: RolUsuario?
) {
    val estado by viewModel.uiState.collectAsState()
    val puedeGestionar = rol?.puedeGestionarContenido == true

    var formularioAbierto by remember { mutableStateOf(false) }
    var editando by remember { mutableStateOf<T?>(null) }
    var eliminando by remember { mutableStateOf<T?>(null) }

    val cargar = accionConRedLocal(alDenegar = { viewModel.cargar() }) { viewModel.cargar() }
    LaunchedEffect(Unit) { cargar() }

    // Cuando el servidor confirma el guardado, el formulario se cierra.
    LaunchedEffect(estado.guardado) {
        if (estado.guardado) {
            formularioAbierto = false
            viewModel.limpiarFormulario()
        }
    }

    fun abrirFormulario(elemento: T?) {
        viewModel.limpiarFormulario()
        editando = elemento
        formularioAbierto = true
    }

    if (formularioAbierto) {
        FormularioContenido(
            viewModel = viewModel,
            elemento = editando,
            guardar = { valores -> viewModel.guardar(rol, editando, valores) },
            cancelar = {
                formularioAbierto = false
                viewModel.limpiarFormulario()
            }
        )
    }

    eliminando?.let { elemento ->
        DialogoEliminar(
            texto = "¿Eliminar \"${elemento.encabezado()}\"?",
            cancelar = { eliminando = null },
            confirmar = {
                eliminando = null
                viewModel.eliminar(rol, elemento)
            }
        )
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (puedeGestionar) {
            Button(onClick = { abrirFormulario(null) }, enabled = !estado.cargando) {
                Icon(Icons.Default.Add, contentDescription = null)
                Text("Agregar")
            }
        }

        if (estado.cargando) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

        AnimatedVisibility(visible = estado.mensaje.isNotEmpty()) {
            Column {
                Text(
                    text = estado.mensaje,
                    color = if (estado.esError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
                if (estado.esError) {
                    TextButton(onClick = cargar) { Text("Reintentar") }
                }
            }
        }

        if (!estado.cargando && !estado.esError && estado.elementos.isEmpty()) {
            Text("Todavía no hay información publicada.")
        }

        estado.elementos.forEach { elemento ->
            key(elemento.id) {
                TarjetaContenido(
                    elemento = elemento,
                    puedeGestionar = puedeGestionar,
                    editar = { abrirFormulario(elemento) },
                    eliminar = { eliminando = elemento }
                )
            }
        }
    }
}

@Composable
private fun TarjetaContenido(
    elemento: ElementoContenido,
    puedeGestionar: Boolean,
    editar: () -> Unit,
    eliminar: () -> Unit
) {
    var expandida by remember { mutableStateOf(false) }
    val giro by animateFloatAsState(if (expandida) 180f else 0f, label = "giro de la flecha")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { expandida = !expandida },
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(3.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = elemento.encabezado(),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expandida) "Ocultar detalle" else "Ver detalle",
                    modifier = Modifier.rotate(giro)
                )
            }
            AnimatedVisibility(visible = expandida) {
                Column {
                    Text(elemento.detalle(), modifier = Modifier.padding(top = 8.dp))
                    if (puedeGestionar) {
                        Row {
                            TextButton(onClick = editar) { Text("Editar") }
                            TextButton(onClick = eliminar) { Text("Eliminar") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun <T : ElementoContenido> FormularioContenido(
    viewModel: ContenidoViewModel<T>,
    elemento: T?,
    guardar: (Map<String, String>) -> Unit,
    cancelar: () -> Unit
) {
    val estado by viewModel.uiState.collectAsState()
    val valores = remember(elemento) {
        mutableStateMapOf<String, String>().apply {
            if (elemento != null) putAll(viewModel.valoresDe(elemento))
        }
    }

    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text(if (elemento == null) "Agregar" else "Editar") },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                viewModel.campos.forEach { campo ->
                    CampoTexto(
                        valor = valores[campo.clave].orEmpty(),
                        alCambiar = {
                            valores[campo.clave] = it
                            viewModel.alEditar(campo.clave)
                        },
                        etiqueta = campo.etiqueta,
                        error = estado.errores[campo.clave],
                        tipoTeclado = if (campo.esNumero) KeyboardType.Number else KeyboardType.Text
                    )
                }
                if (estado.mensaje.isNotEmpty()) {
                    Text(estado.mensaje, color = MaterialTheme.colorScheme.error)
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { guardar(valores.toMap()) },
                enabled = !estado.cargando
            ) { Text(if (estado.cargando) "Guardando..." else "Guardar") }
        },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } }
    )
}
