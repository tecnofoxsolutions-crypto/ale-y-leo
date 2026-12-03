package com.aleyleo.app.util

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

// Dirección encontrada a partir del GPS (AP-22). Llena los campos Dirección y Comuna.
data class DireccionEncontrada(val direccion: String, val comuna: String)

// Pide la ubicación actual al FusedLocationProviderClient de Google Play Services.
// Devuelve null si no se pudo (ubicación del teléfono apagada, sin señal...).
// El permiso se revisa antes de llamarla (BotonUbicacion), por eso el @SuppressLint.
@SuppressLint("MissingPermission")
suspend fun obtenerUbicacionActual(context: Context): Location? = suspendCancellableCoroutine { continuacion ->
    LocationServices.getFusedLocationProviderClient(context)
        .getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, null)
        .addOnSuccessListener { lugar -> continuacion.resume(lugar) }
        .addOnFailureListener { continuacion.resume(null) }
}

// Convierte latitud y longitud en calle y comuna con el Geocoder de Android.
// Necesita internet; devuelve null si no encuentra nada o si falla.
suspend fun buscarDireccion(context: Context, latitud: Double, longitud: Double): DireccionEncontrada? {
    if (!Geocoder.isPresent()) return null
    return withContext(Dispatchers.IO) { // el Geocoder consulta la red: fuera del hilo principal
        try {
            @Suppress("DEPRECATION") // la versión nueva con listener es solo para Android 13 o superior
            val lugar = Geocoder(context, Locale.forLanguageTag("es-CL"))
                .getFromLocation(latitud, longitud, 1)
                ?.firstOrNull()
                ?: return@withContext null
            armarDireccion(
                calle = lugar.thoroughfare,
                numero = lugar.subThoroughfare,
                lineaCompleta = lugar.getAddressLine(0),
                localidad = lugar.locality,
                zona = lugar.subAdminArea
            )
        } catch (e: Exception) {
            null
        }
    }
}

// Arma la dirección con los datos del Geocoder (función pura, se prueba en UbicacionTest).
// - Dirección: "calle número"; si no viene la calle, la primera parte de la línea completa.
// - Comuna: la localidad; si no viene, la zona (provincia).
fun armarDireccion(
    calle: String?,
    numero: String?,
    lineaCompleta: String?,
    localidad: String?,
    zona: String?
): DireccionEncontrada? {
    val direccion = if (!calle.isNullOrBlank()) {
        listOfNotNull(calle, numero?.takeIf { it.isNotBlank() }).joinToString(" ")
    } else {
        lineaCompleta?.substringBefore(",")?.trim().orEmpty()
    }
    val comuna = localidad?.takeIf { it.isNotBlank() } ?: zona?.takeIf { it.isNotBlank() } ?: ""
    if (direccion.isBlank() && comuna.isBlank()) return null
    return DireccionEncontrada(direccion, comuna)
}
