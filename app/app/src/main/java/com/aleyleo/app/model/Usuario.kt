package com.aleyleo.app.model

// Datos del usuario que la app muestra. La contraseña NO va aquí: solo la conoce el backend.
data class Usuario(
    val id: Int,
    val rut: String,
    val nombreCompleto: String,
    val email: String,
    val telefono: String,
    val direccion: String,
    val comuna: String,
    val rol: Rol,
    val fotoUrl: String = "" // ruta en el servidor, por ejemplo "/uploads/usuario-2.jpg"; "" = sin foto
)
