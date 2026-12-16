package com.example.proyecto_dsy1105.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.proyecto_dsy1105.model.RolUsuario
import com.example.proyecto_dsy1105.model.Usuario
import com.example.proyecto_dsy1105.ui.components.CampoTexto
import com.example.proyecto_dsy1105.ui.components.DialogoEliminar
import com.example.proyecto_dsy1105.viewmodel.UsuariosViewModel

@Composable
fun UsuariosScreen(
    admin: Usuario,
    volver: () -> Unit,
    usuariosViewModel: UsuariosViewModel = viewModel()
) {
    val estado by usuariosViewModel.uiState.collectAsState()
    var cambiandoRol by remember { mutableStateOf<Usuario?>(null) }
    var eliminando by remember { mutableStateOf<Usuario?>(null) }

    LaunchedEffect(admin.id) {
        usuariosViewModel.cargar(admin)
    }

    cambiandoRol?.let { usuario ->
        DialogoRol(
            usuario = usuario,
            cancelar = { cambiandoRol = null },
            confirmar = { rol, contrasena ->
                cambiandoRol = null
                usuariosViewModel.cambiarRol(admin, usuario.id, rol, contrasena)
            }
        )
    }

    eliminando?.let { usuario ->
        DialogoEliminar(
            texto = "¿Eliminar la cuenta de ${usuario.nombre}?",
            cancelar = { eliminando = null },
            confirmar = {
                eliminando = null
                usuariosViewModel.eliminar(admin, usuario.id)
            }
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Usuarios y roles",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )
        }

        if (estado.cargando) {
            item { LinearProgressIndicator(modifier = Modifier.fillMaxWidth()) }
        }

        if (estado.mensaje.isNotEmpty()) {
            item {
                Text(
                    text = estado.mensaje,
                    color = if (estado.esError) {
                        MaterialTheme.colorScheme.error
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                )
            }
        }

        items(estado.usuarios, key = { it.id }) { usuario ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(usuario.nombre, fontWeight = FontWeight.Bold)
                    Text(usuario.correo, style = MaterialTheme.typography.bodyMedium)
                    Text("Rol: ${usuario.rol.etiqueta}", color = MaterialTheme.colorScheme.primary)

                    if (usuario.id != admin.id) {
                        Row {
                            TextButton(
                                onClick = { cambiandoRol = usuario },
                                enabled = !estado.cargando
                            ) { Text("Cambiar rol") }
                            TextButton(
                                onClick = { eliminando = usuario },
                                enabled = !estado.cargando
                            ) { Text("Eliminar") }
                        }
                    }
                }
            }
        }

        item {
            OutlinedButton(onClick = volver, modifier = Modifier.fillMaxWidth()) {
                Text("Volver")
            }
        }
    }
}

@Composable
private fun DialogoRol(
    usuario: Usuario,
    cancelar: () -> Unit,
    confirmar: (RolUsuario, String) -> Unit
) {
    var rol by remember { mutableStateOf(usuario.rol) }
    var contrasena by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = cancelar,
        title = { Text("Rol de ${usuario.nombre}") },
        text = {
            Column {
                RolUsuario.entries.forEach { opcion ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { rol = opcion },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = rol == opcion, onClick = { rol = opcion })
                        Text(opcion.etiqueta)
                    }
                }
                CampoTexto(
                    valor = contrasena,
                    alCambiar = { contrasena = it },
                    etiqueta = "Tu contraseña",
                    error = null,
                    tipoTeclado = KeyboardType.Password,
                    ayuda = "Confirma que eres administrador"
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { confirmar(rol, contrasena) }) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = cancelar) { Text("Cancelar") } }
    )
}
