package com.example.proyecto_dsy1105.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.proyecto_dsy1105.ui.components.CampoTexto
import com.example.proyecto_dsy1105.ui.theme.NegroPrincipal
import com.example.proyecto_dsy1105.ui.theme.RojoPrincipal
import com.example.proyecto_dsy1105.viewmodel.AuthViewModel
import com.example.proyecto_dsy1105.viewmodel.Campo

@Composable
fun LoginScreen(
    volver: () -> Unit,
    irRegistro: () -> Unit,
    irRecuperar: () -> Unit,
    irPerfil: () -> Unit,
    authViewModel: AuthViewModel
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }

    val estado by authViewModel.uiState.collectAsState()

    LaunchedEffect(estado.usuario?.id) {
        if (estado.usuario != null) {
            irPerfil()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = NegroPrincipal
            )
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "CORPALIV · ALBA LAB",
                    style = MaterialTheme.typography.labelLarge,
                    color = RojoPrincipal,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Bienvenido",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Inicia sesión para acceder a tu perfil " +
                            "y personalizar tu fotografía.",
                    color = Color.White
                )
            }
        }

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
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = "Iniciar sesión",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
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
                    etiqueta = "Contraseña",
                    error = estado.errores[Campo.CONTRASENA],
                    tipoTeclado = KeyboardType.Password
                )

                AnimatedVisibility(visible = estado.mensajeExito.isNotEmpty()) {
                    Text(
                        text = estado.mensajeExito,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                if (estado.mensaje.isNotEmpty() &&
                    estado.usuario == null
                ) {
                    Text(
                        text = estado.mensaje,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                Button(
                    onClick = accionConRedLocal(authViewModel::informarPermisoRedDenegado) {
                        authViewModel.iniciarSesion(
                            correo = correo,
                            contrasena = contrasena
                        )
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = RojoPrincipal
                    )
                ) {
                    if (estado.cargando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(22.dp),
                            color = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Iniciar sesión")
                    }
                }

                TextButton(
                    onClick = {
                        authViewModel.limpiarMensaje()
                        irRecuperar()
                    },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("¿Olvidaste tu contraseña?")
                }

                HorizontalDivider()

                Text(
                    text = "¿Todavía no tienes una cuenta?",
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.align(
                        Alignment.CenterHorizontally
                    )
                )

                OutlinedButton(
                    onClick = {
                        authViewModel.limpiarMensaje()
                        irRegistro()
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Crear cuenta")
                }
            }
        }

        Text(
            text = "Versión académica. Utiliza únicamente " +
                    "credenciales y datos ficticios.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(
            onClick = volver,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Volver al inicio")
        }
    }
}
