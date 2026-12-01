package com.example.proyecto_dsy1105.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

@Composable
internal fun accionConRedLocal(
    alDenegar: () -> Unit,
    alPermitir: () -> Unit
): () -> Unit {
    if (Build.VERSION.SDK_INT < Build.VERSION_CODES.CINNAMON_BUN) return alPermitir

    val contexto = LocalContext.current
    val permiso = Manifest.permission.ACCESS_LOCAL_NETWORK
    val solicitud = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { permitido ->
        if (permitido) alPermitir() else alDenegar()
    }
    return {
        if (contexto.checkSelfPermission(permiso) == PackageManager.PERMISSION_GRANTED) {
            alPermitir()
        } else {
            solicitud.launch(permiso)
        }
    }
}
