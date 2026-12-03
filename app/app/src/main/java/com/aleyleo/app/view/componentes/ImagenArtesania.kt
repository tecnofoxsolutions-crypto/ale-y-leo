package com.aleyleo.app.view.componentes

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.EmojiNature
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.aleyleo.app.ui.theme.AleYLeoTheme
import com.aleyleo.app.util.fotoLocal
import com.aleyleo.app.util.urlCompleta

// Imagen de la artesanía. Coil la descarga del servidor (o la lee del teléfono si es
// una foto recién elegida, content://...) y la guarda en caché.
// Mientras carga, o si el servidor no responde, se muestra el respaldo:
// la foto de prueba guardada en la app (fotoLocal, DI-10) o el ícono de su categoría.
@Composable
fun ImagenArtesania(
    categoriaId: Int,
    modifier: Modifier = Modifier,
    imagenUrl: String = ""
) {
    if (imagenUrl.isBlank()) {
        IconoCategoria(categoriaId, modifier)
        return
    }

    SubcomposeAsyncImage(
        model = urlCompleta(imagenUrl), // "/uploads/art-6.jpg" -> "http://.../uploads/art-6.jpg"
        contentDescription = null,
        contentScale = ContentScale.Crop,
        loading = { Respaldo(categoriaId, imagenUrl) },
        error = { Respaldo(categoriaId, imagenUrl) },
        modifier = modifier
    )
}

// La foto local si es una de las 20 artesanías de prueba; si no, el ícono de la categoría.
@Composable
private fun Respaldo(categoriaId: Int, imagenUrl: String) {
    val local = fotoLocal(imagenUrl)
    if (local != null) {
        Image(
            painter = painterResource(local),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    } else {
        IconoCategoria(categoriaId, Modifier.fillMaxSize())
    }
}

// Fondo de color con el ícono de la categoría (cuando no hay foto).
@Composable
private fun IconoCategoria(categoriaId: Int, modifier: Modifier) {
    val icono = when (categoriaId) {
        1 -> Icons.Filled.Diamond      // Orfebrería
        2 -> Icons.Filled.LocalCafe    // Cobre
        3 -> Icons.Filled.EmojiNature  // Alfarería
        else -> Icons.Filled.Checkroom // Textil
    }

    Box(
        modifier = modifier.background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(48.dp)
        )
    }
}

@Preview
@Composable
fun ImagenArtesaniaPreview() {
    AleYLeoTheme {
        ImagenArtesania(categoriaId = 2, modifier = Modifier.size(160.dp))
    }
}

@Preview
@Composable
private fun ImagenArtesaniaGrandePreview() {
    AleYLeoTheme {
        Box(Modifier.size(300.dp)) {
            ImagenArtesania(categoriaId = 1, modifier = Modifier.fillMaxSize())
        }
    }
}
