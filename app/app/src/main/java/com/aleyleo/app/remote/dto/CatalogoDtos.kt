package com.aleyleo.app.remote.dto

import com.aleyleo.app.model.Artesania
import com.aleyleo.app.model.Categoria

// JSON de categorías y artesanías (endpoints /api/categorias, /api/artesanias y /api/admin/...).

data class CategoriaDto(
    val id: Long,
    val nombre: String,
    val descripcion: String?,
    val activo: Boolean
)

fun CategoriaDto.aModelo() = Categoria(
    id = id.toInt(),
    nombre = nombre,
    descripcion = descripcion ?: "",
    activo = activo
)

// La artesanía trae su categoría resumida: { "categoria": { "id": 2, "nombre": "Cobre" } }.
data class ArtesaniaDto(
    val id: Long,
    val nombre: String,
    val descripcion: String,
    val materialesTecnica: String,
    val precioBase: Int,
    val stock: Int,
    val imagenUrl: String?, // ruta relativa, por ejemplo "/uploads/art-6.jpg"
    val activo: Boolean,
    val categoria: CategoriaResumenDto
)

data class CategoriaResumenDto(
    val id: Long,
    val nombre: String
)

fun ArtesaniaDto.aModelo() = Artesania(
    id = id.toInt(),
    categoriaId = categoria.id.toInt(),
    nombre = nombre,
    descripcion = descripcion,
    materialesTecnica = materialesTecnica,
    precioBase = precioBase,
    stock = stock,
    imagenUrl = imagenUrl ?: "",
    activo = activo
)

// Body de POST y PUT /api/admin/categorias. "activo" sirve para volver a activarla.
data class CategoriaRequest(
    val nombre: String,
    val descripcion: String,
    val activo: Boolean? = null
)

// Body de POST y PUT /api/admin/artesanias. La imagen se sube aparte (multipart).
data class ArtesaniaRequest(
    val categoriaId: Long,
    val nombre: String,
    val descripcion: String,
    val materialesTecnica: String,
    val precioBase: Int,
    val stock: Int,
    val activo: Boolean? = null
)

// Arma el body a partir de la artesanía del formulario.
fun Artesania.aRequest() = ArtesaniaRequest(
    categoriaId = categoriaId.toLong(),
    nombre = nombre,
    descripcion = descripcion,
    materialesTecnica = materialesTecnica,
    precioBase = precioBase,
    stock = stock,
    activo = activo
)
