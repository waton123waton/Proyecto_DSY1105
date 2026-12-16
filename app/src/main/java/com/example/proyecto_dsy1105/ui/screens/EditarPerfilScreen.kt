package com.example.proyecto_dsy1105.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.ui.components.CampoTexto
import com.example.proyecto_dsy1105.ui.theme.RojoPrincipal
import com.example.proyecto_dsy1105.viewmodel.AuthViewModel
import com.example.proyecto_dsy1105.viewmodel.Campo

@Composable
fun EditarPerfilScreen(
    usuario: Usuario,
    volver: () -> Unit,
    authViewModel: AuthViewModel
) {
    var nombre by rememberSaveable { mutableStateOf(usuario.nombre) }
    var correo by rememberSaveable { mutableStateOf(usuario.correo) }
    var contrasena by rememberSaveable { mutableStateOf("") }

    val estado by authViewModel.uiState.collectAsState()

    LaunchedEffect(estado.operacionExitosa) {
        if (estado.operacionExitosa) {
            authViewModel.confirmarExito()
            volver()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Editar mis datos",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text("El RUT no se puede modificar. Confirma los cambios con tu contraseña.")

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            elevation = CardDefaults.cardElevation(3.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surface
            )
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                CampoTexto(
                    valor = nombre,
                    alCambiar = {
                        nombre = it
                        authViewModel.alEditar(Campo.NOMBRE)
                    },
                    etiqueta = "Nombre completo",
                    error = estado.errores[Campo.NOMBRE]
                )

                CampoTexto(
                    valor = correo,
                    alCambiar = {
                        correo = it
                        authViewModel.alEditar(Campo.CORREO)
                    },
                    etiqueta = "Correo electrónico",
                    error = estado.errores[Campo.CORREO],
                    tipoTeclado = KeyboardType.Email
                )

                CampoTexto(
                    valor = contrasena,
                    alCambiar = {
                        contrasena = it
                        authViewModel.alEditar(Campo.CONTRASENA)
                    },
                    etiqueta = "Contraseña actual",
                    error = estado.errores[Campo.CONTRASENA],
                    tipoTeclado = KeyboardType.Password
                )

                if (estado.mensaje.isNotEmpty()) {
                    Text(
                        text = estado.mensaje,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = accionConRedLocal(authViewModel::informarPermisoRedDenegado) {
                        authViewModel.actualizarPerfil(nombre, correo, contrasena)
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoPrincipal
                    )
                ) {
                    Text(if (estado.cargando) "Guardando..." else "Guardar cambios")
                }
            }
        }

        OutlinedButton(
            onClick = {
                authViewModel.limpiarMensaje()
                volver()
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Volver")
        }
    }
}
