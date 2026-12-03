package com.aleyleo.app.view.componentes

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import com.aleyleo.app.util.DireccionEncontrada
import com.aleyleo.app.util.buscarDireccion
import com.aleyleo.app.util.obtenerUbicacionActual
import kotlinx.coroutines.launch

// Botón "Usar mi ubicación" (Registro y Checkout, AP-22).
// Pide el permiso, lee el GPS y traduce el punto a calle y comuna. Si algo falla
// (sin permiso, GPS apagado, sin internet), avisa y los campos se siguen escribiendo a mano.
@Composable
fun BotonUbicacion(onEncontrada: (DireccionEncontrada) -> Unit, modifier: Modifier = Modifier) {
    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    var buscando by remember { mutableStateOf(false) }
    var aviso by remember { mutableStateOf<String?>(null) }

    fun buscar() {
        scope.launch {
            buscando = true
            aviso = null
            val lugar = obtenerUbicacionActual(contexto)
            val direccion = lugar?.let { buscarDireccion(contexto, it.latitude, it.longitude) }
            buscando = false
            when {
                lugar == null -> aviso = "No pudimos obtener tu ubicación. Revisa que la ubicación del " +
                    "teléfono esté encendida, o escribe la dirección a mano."
                direccion == null -> aviso = "No encontramos la dirección de ese punto. Escríbela a mano."
                else -> onEncontrada(direccion)
            }
        }
    }

    // Permiso en tiempo de ejecución: basta con que acepte uno de los dos (aproximada o exacta).
    val permisos = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { respuesta ->
        if (respuesta.values.any { it }) buscar()
        else aviso = "Sin permiso de ubicación. Escribe la dirección y la comuna a mano."
    }

    OutlinedButton(
        onClick = {
            val tienePermiso = listOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                .any { ContextCompat.checkSelfPermission(contexto, it) == PackageManager.PERMISSION_GRANTED }
            if (tienePermiso) {
                buscar()
            } else {
                permisos.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }
        },
        enabled = !buscando,
        modifier = modifier.fillMaxWidth()
    ) {
        Icon(Icons.Filled.MyLocation, contentDescription = null)
        Text(if (buscando) "  Buscando ubicación..." else "  Usar mi ubicación")
    }

    aviso?.let {
        Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
    }
}
