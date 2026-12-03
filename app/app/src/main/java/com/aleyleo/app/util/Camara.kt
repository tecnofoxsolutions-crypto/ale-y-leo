package com.aleyleo.app.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

// Lado máximo de la foto que se sube al servidor (en píxeles).
private const val LADO_MAXIMO = 1600

// Crea el archivo (vacío) donde la cámara guardará la foto: cache/fotos/foto_<hora>.jpg.
fun crearArchivoFoto(context: Context): File {
    val carpeta = File(context.cacheDir, "fotos").apply { mkdirs() }
    return File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
}

// Dirección content:// del archivo (FileProvider del AndroidManifest), para dársela a la app de cámara.
fun uriDeArchivo(context: Context, archivo: File): Uri {
    return FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", archivo)
}

// Las fotos de la cámara pesan varios MB y pueden venir "acostadas".
// Aquí se achican a 1600 px de lado como máximo, se enderezan según los datos EXIF
// y se guardan otra vez como JPG de calidad 85 (quedan en unos cientos de KB).
// Trabaja con el archivo completo: llamarla fuera del hilo principal (Dispatchers.IO).
fun reducirFoto(archivo: File) {
    // 1) Leer solo el tamaño, sin cargar la imagen.
    val medidas = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(archivo.path, medidas)
    if (medidas.outWidth <= 0) return // no es una imagen válida: se deja como está

    // 2) Cargarla ya achicada (inSampleSize divide el ancho y el alto por 2, 4, 8...).
    var muestra = 1
    while (maxOf(medidas.outWidth, medidas.outHeight) / (muestra * 2) >= LADO_MAXIMO) muestra *= 2
    var foto = BitmapFactory.decodeFile(archivo.path, BitmapFactory.Options().apply { inSampleSize = muestra }) ?: return

    // 3) Ajuste fino al lado máximo.
    val lado = maxOf(foto.width, foto.height)
    if (lado > LADO_MAXIMO) {
        val escala = LADO_MAXIMO.toFloat() / lado
        foto = Bitmap.createScaledBitmap(foto, (foto.width * escala).toInt(), (foto.height * escala).toInt(), true)
    }

    // 4) Girarla según cómo se sostuvo el teléfono.
    val grados = when (ExifInterface(archivo.path).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
        ExifInterface.ORIENTATION_ROTATE_90 -> 90f
        ExifInterface.ORIENTATION_ROTATE_180 -> 180f
        ExifInterface.ORIENTATION_ROTATE_270 -> 270f
        else -> 0f
    }
    if (grados != 0f) {
        val giro = Matrix().apply { postRotate(grados) }
        foto = Bitmap.createBitmap(foto, 0, 0, foto.width, foto.height, giro, true)
    }

    // 5) Guardar encima del archivo original.
    archivo.outputStream().use { foto.compress(Bitmap.CompressFormat.JPEG, 85, it) }
}
