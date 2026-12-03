package com.aleyleo.app.view.componentes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.aleyleo.app.ui.theme.AleYLeoTheme
import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.aleyleo.app.ui.theme.Dimens
import com.aleyleo.app.model.EstadoDatos

// Los tres estados visuales de una pantalla con datos: vacío, cargando y error.

// "ilustracion" es un dibujo de Emanuel (canasto, telar, carrete o lupa); si es null se usa el ícono.
@Composable
fun EstadoVacio(
    mensaje: String,
    modifier: Modifier = Modifier,
    icono: ImageVector = Icons.Filled.SearchOff,
    @DrawableRes ilustracion: Int? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (ilustracion != null) {
            Image(
                painter = painterResource(ilustracion),
                contentDescription = null,
                modifier = Modifier.size(Dimens.IlustracionVacio)
            )
        } else {
            Icon(
                imageVector = icono,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(56.dp)
            )
        }
        Text(
            text = mensaje,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 12.dp)
        )
    }
}

@Composable
fun EstadoCarga(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
    }
}

// Cuando falla la conexión con el backend (o responde un error): mensaje y botón "Reintentar".
@Composable
fun EstadoError(
    mensaje: String,
    onReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Filled.CloudOff,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(56.dp)
        )
        Text(
            text = mensaje,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 12.dp)
        )
        Button(onClick = onReintentar) {
            Text("Reintentar")
        }
    }
}

// Decide qué mostrar en una pantalla con datos del backend (AP-15):
// - si todavía no hay datos: la ruedita mientras carga, o el error con "Reintentar" si falló;
// - si ya hay datos (por ejemplo, venían de la pantalla anterior): se muestran aunque se estén recargando.
// El estado vacío lo resuelve cada pantalla dentro de "contenido", porque el mensaje cambia.
@Composable
fun ContenidoConEstado(
    estado: EstadoDatos,
    hayDatos: Boolean,
    onReintentar: () -> Unit,
    contenido: @Composable () -> Unit
) {
    when {
        hayDatos -> contenido()
        estado is EstadoDatos.Cargando -> EstadoCarga()
        estado is EstadoDatos.Error -> EstadoError(mensaje = estado.mensaje, onReintentar = onReintentar)
        else -> contenido() // Listo, pero vacío: la pantalla muestra su EstadoVacio
    }
}

@Preview(showBackground = true)
@Composable
fun EstadoVacioPreview() {
    AleYLeoTheme { EstadoVacio("No encontramos artesanías con esa búsqueda") }
}

@Preview(showBackground = true)
@Composable
fun EstadoCargaPreview() {
    AleYLeoTheme { EstadoCarga() }
}

@Preview(showBackground = true)
@Composable
fun EstadoErrorPreview() {
    AleYLeoTheme { EstadoError("No pudimos conectar con el servidor", onReintentar = {}) }
}
