package com.aleyleo.app.remote.dto

import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario

// DTO = la forma exacta del JSON que envía o recibe el backend.
// Gson copia cada campo del JSON a la propiedad con el mismo nombre.
// Los ids del backend son Long; en la app son Int, por eso se convierten en aModelo().

// Body de POST /api/auth/login.
data class LoginRequest(
    val email: String,
    val password: String
)

// Respuesta de login y registro. Solo usamos el token: los datos completos
// del usuario se piden después a /api/usuarios/me.
data class AuthResponse(
    val token: String,
    val expiraEn: Long
)

// Respuesta de GET y PUT /api/usuarios/me.
data class UsuarioDto(
    val id: Long,
    val rut: String,
    val nombreCompleto: String,
    val email: String,
    val telefono: String,
    val direccion: String,
    val comuna: String,
    val rol: Rol,
    val fotoUrl: String? // null si todavía no sube foto
)

fun UsuarioDto.aModelo() = Usuario(
    id = id.toInt(),
    rut = rut,
    nombreCompleto = nombreCompleto,
    email = email,
    telefono = telefono,
    direccion = direccion,
    comuna = comuna,
    rol = rol,
    fotoUrl = fotoUrl ?: ""
)

// Body de PUT /api/usuarios/me: solo estos 4 campos (el email y el RUT no se editan).
data class ActualizarPerfilRequest(
    val nombreCompleto: String,
    val telefono: String,
    val direccion: String,
    val comuna: String
)
