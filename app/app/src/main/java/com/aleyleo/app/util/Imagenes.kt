package com.aleyleo.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import coil.annotation.ExperimentalCoilApi
import coil.imageLoader
import com.aleyleo.app.BuildConfig
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException

// El backend envía las imágenes como ruta relativa ("/uploads/art-6.jpg").
// Para mostrarlas hay que anteponer la URL base: "http://10.0.2.2:8080/uploads/art-6.jpg".
// Una foto local del teléfono (content://... o file://...) se deja tal cual.
fun urlCompleta(ruta: String): String {
    return if (ruta.startsWith("/")) BuildConfig.URL_BASE.trimEnd('/') + ruta else ruta
}

// true si la imagen es una foto recién elegida en el teléfono y todavía no se sube al servidor.
fun esFotoDelTelefono(ruta: String): Boolean = ruta.startsWith("content:") || ruta.startsWith("file:")

// Tamaño en bytes del archivo elegido (para validar el máximo de 5 MB).
fun tamanoArchivo(context: Context, uri: Uri): Long {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst() && !cursor.isNull(0)) return cursor.getLong(0)
    }
    return 0
}

// Arma la parte "archivo" de la petición multipart con los bytes de la imagen (AP-16).
// El backend revisa que de verdad sea JPG o PNG y que pese 5 MB o menos.
// Lee el archivo completo: llamarla fuera del hilo principal (Dispatchers.IO).
fun parteImagen(context: Context, uri: Uri): MultipartBody.Part {
    val tipo = context.contentResolver.getType(uri) ?: "image/jpeg"
    val bytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
        ?: throw IOException("No se pudo leer la imagen")
    val nombre = if (tipo == "image/png") "imagen.png" else "imagen.jpg"
    return MultipartBody.Part.createFormData("archivo", nombre, bytes.toRequestBody(tipo.toMediaType()))
}

// Al cambiar una imagen, el servidor la guarda con el mismo nombre (art-6.jpg).
// Coil la tiene en caché con esa URL, así que se borra para que descargue la nueva.
@OptIn(ExperimentalCoilApi::class)
fun olvidarImagenEnCache(context: Context, ruta: String) {
    val cargador = context.imageLoader
    cargador.memoryCache?.clear()
    cargador.diskCache?.remove(urlCompleta(ruta))
}
