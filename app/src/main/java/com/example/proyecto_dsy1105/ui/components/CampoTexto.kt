package com.example.proyecto_dsy1105.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation

/** Campo de formulario: muestra el ícono y el mensaje que calculó el ViewModel. */
@Composable
fun CampoTexto(
    valor: String,
    alCambiar: (String) -> Unit,
    etiqueta: String,
    error: String?,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    ayuda: String = ""
) {
    val tieneError = !error.isNullOrEmpty()

    OutlinedTextField(
        value = valor,
        onValueChange = alCambiar,
        label = { Text(etiqueta) },
        singleLine = true,
        isError = tieneError,
        visualTransformation = if (tipoTeclado == KeyboardType.Password) {
            PasswordVisualTransformation()
        } else {
            VisualTransformation.None
        },
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        trailingIcon = {
            AnimatedVisibility(visible = tieneError) {
                Icon(
                    imageVector = Icons.Default.Error,
                    contentDescription = "Error en $etiqueta",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        supportingText = {
            Column {
                if (ayuda.isNotEmpty() && !tieneError) Text(ayuda)
                AnimatedVisibility(visible = tieneError) {
                    Text(error.orEmpty(), color = MaterialTheme.colorScheme.error)
                }
            }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun DialogoEliminar(
    texto: String,
    cancelar: () -> Unit,
    confirmar: () -> Unit
) {
    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text("Confirmar eliminación") },
        text = { Text("$texto Esta acción no se puede deshacer.") },
        confirmButton = { TextButton(onClick = confirmar) { Text("Eliminar") } },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } }
    )
}
