package com.example.proyecto_dsy1105.ui.screens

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
fun RegistroUsuarioScreen(
    volver: () -> Unit,
    irLogin: () -> Unit,
    authViewModel: AuthViewModel
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var rut by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var confirmarContrasena by rememberSaveable { mutableStateOf("") }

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
                    text = "Crear cuenta",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Regístrate para personalizar tu perfil.",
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
                    tipoTeclado = KeyboardType.Password,
                    ayuda = "Mínimo 8 caracteres"
                )

                CampoTexto(
                    valor = confirmarContrasena,
                    alCambiar = {
                        confirmarContrasena = it
                        authViewModel.alEditar(Campo.CONFIRMACION)
                    },
                    etiqueta = "Confirmar contraseña",
                    error = estado.errores[Campo.CONFIRMACION],
                    tipoTeclado = KeyboardType.Password
                )

                if (estado.mensaje.isNotEmpty()) {
                    Text(
                        text = estado.mensaje,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                Button(
                    onClick = accionConRedLocal(authViewModel::informarPermisoRedDenegado) {
                        authViewModel.registrar(
                            nombre = nombre,
                            rut = rut,
                            correo = correo,
                            contrasena = contrasena,
                            confirmarContrasena = confirmarContrasena
                        )
                    },
                    enabled = !estado.cargando,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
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
                        Text("Crear cuenta")
                    }
                }
            }
        }

        OutlinedButton(
            onClick = irLogin,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ya tengo una cuenta")
        }

        Text(
            text = "Versión académica: utiliza únicamente datos ficticios.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        TextButton(
            onClick = volver,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("Volver")
        }
    }
}
