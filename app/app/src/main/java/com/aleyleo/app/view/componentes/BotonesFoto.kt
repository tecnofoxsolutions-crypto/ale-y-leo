package com.aleyleo.app.view.componentes

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.aleyleo.app.util.crearArchivoFoto
import com.aleyleo.app.util.reducirFoto
import com.aleyleo.app.util.uriDeArchivo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

// Botones "Tomar foto" y "Galería" (formulario de producto y perfil, AP-20/21).
// Devuelven la uri de la foto con onFotoElegida; quien la recibe la muestra como vista previa
// y la sube al guardar. Si no hay permiso de cámara, se ofrece la galería.
@Composable
fun BotonesFoto(onFotoElegida: (Uri) -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    // Ruta del archivo donde la cámara guarda la foto. rememberSaveable: Android puede cerrar
    // la app mientras la cámara está abierta y hay que recordar dónde quedó la foto.
    var rutaFoto by rememberSaveable { mutableStateOf<String?>(null) }

    // Texto del diálogo que ofrece la galería (null = diálogo cerrado).
    var aviso by remember { mutableStateOf<String?>(null) }

    // Selector de fotos de Android: no necesita pedir permisos.
    val galeria = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) onFotoElegida(uri)
    }

    // Cámara: TakePicture guarda la foto en la uri que le damos y responde true si se tomó.
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { tomada ->
        val ruta = rutaFoto
        if (tomada && ruta != null) {
            scope.launch {
                val archivo = File(ruta)
                withContext(Dispatchers.IO) { reducirFoto(archivo) } // achicar y enderezar
                onFotoElegida(uriDeArchivo(contexto, archivo))
            }
        }
    }

    fun abrirGaleria() {
        galeria.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    fun abrirCamara() {
        val archivo = crearArchivoFoto(contexto)
        rutaFoto = archivo.path
        try {
            camara.launch(uriDeArchivo(contexto, archivo))
        } catch (e: ActivityNotFoundException) {
            aviso = "Este teléfono no tiene una app de cámara. Puedes elegir la foto de la galería."
        }
    }

    // Pide el permiso de cámara en tiempo de ejecución. Si lo niega, se ofrece la galería.
    val permiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        if (concedido) abrirCamara()
        else aviso = "Sin permiso de cámara no podemos tomar la foto. Puedes elegirla de la galería " +
            "o activar el permiso en Ajustes del teléfono."
    }

    Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = modifier.fillMaxWidth()) {
        OutlinedButton(
            onClick = {
                val tienePermiso = ContextCompat.checkSelfPermission(contexto, Manifest.permission.CAMERA) ==
                    PackageManager.PERMISSION_GRANTED
                if (tienePermiso) abrirCamara() else permiso.launch(Manifest.permission.CAMERA)
            },
            modifier = Modifier.weight(1f)
        ) {
            Icon(Icons.Filled.PhotoCamera, contentDescription = null)
            Text("  Tomar foto")
        }
        OutlinedButton(onClick = { abrirGaleria() }, modifier = Modifier.weight(1f)) {
            Icon(Icons.Filled.PhotoLibrary, contentDescription = null)
            Text("  Galería")
        }
    }

    aviso?.let { texto ->
        AlertDialog(
            onDismissRequest = { aviso = null },
            title = { Text("Cámara no disponible") },
            text = { Text(texto) },
            confirmButton = {
                TextButton(onClick = {
                    aviso = null
                    abrirGaleria()
                }) { Text("Elegir de la galería") }
            },
            dismissButton = {
                TextButton(onClick = { aviso = null }) { Text("Cancelar") }
            }
        )
    }
}
