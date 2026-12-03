package com.aleyleo.app.view.componentes

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

// Botón para elegir una foto (formulario de producto y perfil).
// Devuelve la uri de la foto con onFotoElegida; quien la recibe la valida y la sube al guardar.
@Composable
fun BotonesFoto(onFotoElegida: (Uri) -> Unit, modifier: Modifier = Modifier) {
    // Selector de fotos de Android: no necesita pedir permisos.
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFotoElegida(uri)
    }

    OutlinedButton(
        onClick = { galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
        Text("  Elegir de la galería")
    }
}
