package com.aleyleo.app.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Formato de los errores del backend: { status, error, mensaje, campos? }
// "campos" solo viene en los 400 de validación, por ejemplo { "email": "El email no es válido" }.
data class ApiError(
    val status: Int,
    val error: String?,
    val mensaje: String?,
    val campos: Map<String, String>?
)

// Traduce cualquier falla de una llamada a un texto para mostrar en pantalla.
// - HttpException: el backend respondió con error (400, 401, 403, 404, 409): se muestra su "mensaje".
// - IOException: no hubo respuesta (backend apagado, sin internet).
fun mensajeDeError(e: Exception): String {
    return when (e) {
        is HttpException -> leerMensajeDeError(e.response()?.errorBody()?.string())
            ?: "El servidor respondió con un error (${e.code()})"
        is IOException -> "No pudimos conectar con el servidor. Revisa tu conexión e inténtalo de nuevo."
        else -> "Ocurrió un error inesperado"
    }
}

// Lee el JSON de error del backend. En un 400 muestra el detalle de cada campo.
fun leerMensajeDeError(json: String?): String? {
    if (json.isNullOrBlank()) return null
    return try {
        val error = Gson().fromJson(json, ApiError::class.java)
        val detalleCampos = error.campos?.values?.joinToString("\n")
        if (!detalleCampos.isNullOrBlank()) detalleCampos else error.mensaje
    } catch (e: Exception) {
        null // no era el JSON esperado
    }
}

// true si el backend respondió 401 (sin sesión o token vencido).
fun esNoAutenticado(e: Exception): Boolean = e is HttpException && e.code() == 401
