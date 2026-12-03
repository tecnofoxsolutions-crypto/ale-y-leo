package com.aleyleo.app.model

// Resultado de crear, editar o desactivar algo del catálogo (admin).
// Error trae el mensaje del backend (por ejemplo, un 400 o un 409).
sealed class ResultadoCatalogo {
    data class Exito(val id: Int) : ResultadoCatalogo()
    data class Error(val mensaje: String) : ResultadoCatalogo()
}
