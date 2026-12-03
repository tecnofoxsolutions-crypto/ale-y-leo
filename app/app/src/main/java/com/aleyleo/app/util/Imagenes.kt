package com.aleyleo.app.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import com.aleyleo.app.BuildConfig

// El backend envía las imágenes como ruta relativa ("/uploads/art-6.jpg").
// Para mostrarlas hay que anteponer la URL base: "http://10.0.2.2:8080/uploads/art-6.jpg".
// Una foto local del teléfono (content://... o file://...) se deja tal cual.
fun urlCompleta(ruta: String): String {
    return if (ruta.startsWith("/")) BuildConfig.URL_BASE.trimEnd('/') + ruta else ruta
}

// Tamaño en bytes del archivo elegido (para validar el máximo de 5 MB).
fun tamanoArchivo(context: Context, uri: Uri): Long {
    context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { cursor ->
        if (cursor.moveToFirst() && !cursor.isNull(0)) return cursor.getLong(0)
    }
    return 0
}
