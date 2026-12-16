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
import com.example.proyecto_dsy1105.ui.components.CampoTexto
import com.example.proyecto_dsy1105.ui.theme.RojoPrincipal
import com.example.proyecto_dsy1105.viewmodel.AuthViewModel
import com.example.proyecto_dsy1105.viewmodel.Campo

@Composable
fun RecuperarContrasenaScreen(
    volver: () -> Unit,
    irLogin: () -> Unit,
    authViewModel: AuthViewModel
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var rut by rememberSaveable { mutableStateOf("") }
    var nueva by rememberSaveable { mutableStateOf("") }
    var confirmar by rememberSaveable { mutableStateOf("") }

    val estado by authViewModel.uiState.collectAsState()

    LaunchedEffect(estado.operacionExitosa) {
        if (estado.operacionExitosa) {
            authViewModel.confirmarExito()
            irLogin()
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
            text = "Recuperar contraseña",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold
        )

        Text("Confirma tu correo y tu RUT para crear una contraseña nueva.")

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
                    valor = rut,
                    alCambiar = {
                        rut = it
                        authViewModel.alEditar(Campo.RUT)
                    },
                    etiqueta = "RUT",
                    error = estado.errores[Campo.RUT],
                    ayuda = "Ejemplo: 12.345.678-5"
                )

                CampoTexto(
                    valor = nueva,
                    alCambiar = {
                        nueva = it
                        authViewModel.alEditar(Campo.CONTRASENA)
                    },
                    etiqueta = "Contraseña nueva",
                    error = estado.errores[Campo.CONTRASENA],
                    tipoTeclado = KeyboardType.Password,
                    ayuda = "Mínimo 8 caracteres"
                )

                CampoTexto(
                    valor = confirmar,
                    alCambiar = {
                        confirmar = it
                        authViewModel.alEditar(Campo.CONFIRMACION)
                    },
                    etiqueta = "Confirmar contraseña",
                    error = estado.errores[Campo.CONFIRMACION],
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
                        authViewModel.recuperarContrasena(correo, rut, nueva, confirmar)
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoPrincipal
                    )
                ) {
                    Text(if (estado.cargando) "Guardando..." else "Cambiar contraseña")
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
