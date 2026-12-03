package com.aleyleo.app.remote.dto

import com.aleyleo.app.model.ClientePedido
import com.aleyleo.app.model.DetallePedido
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.ItemSolicitud
import com.aleyleo.app.model.Pedido

// JSON de los pedidos (/api/pedidos y /api/admin/pedidos).

// Body de POST /api/pedidos: solo ids y cantidades. Precio, nombre y total los pone el backend.
data class CrearPedidoRequest(
    val items: List<ItemPedidoRequest>,
    val direccionDespacho: String,
    val comunaDespacho: String,
    val notas: String
)

data class ItemPedidoRequest(
    val artesaniaId: Long,
    val cantidad: Int
)

fun ItemSolicitud.aRequest() = ItemPedidoRequest(artesaniaId.toLong(), cantidad)

// Body de PATCH /api/admin/pedidos/{id}/estado.
data class CambiarEstadoRequest(
    val estado: EstadoPedido
)

// Respuesta de los pedidos. Gson convierte "PAGADA" en EstadoPedido.PAGADA por el nombre.
data class PedidoDto(
    val id: Long,
    val codigo: String,
    val estado: EstadoPedido,
    val total: Int,
    val fechaCreacion: String, // "2026-10-05T11:20:00"
    val direccionDespacho: String,
    val comunaDespacho: String,
    val notas: String?,
    val detalles: List<DetalleDto>,
    val cliente: ClienteDto? // solo viene en las respuestas de la admin
)

data class DetalleDto(
    val artesaniaId: Long,
    val nombre: String,
    val cantidad: Int,
    val precioUnitario: Int
)

data class ClienteDto(
    val id: Long,
    val rut: String,
    val nombreCompleto: String,
    val email: String,
    val telefono: String
)

// idCliente: en Mis pedidos el backend no envía "cliente" (es siempre el de la sesión).
fun PedidoDto.aModelo(idCliente: Int = 0) = Pedido(
    id = id.toInt(),
    codigo = codigo,
    usuarioId = cliente?.id?.toInt() ?: idCliente,
    estado = estado,
    direccionDespacho = direccionDespacho,
    comunaDespacho = comunaDespacho,
    notas = notas ?: "",
    fechaCreacion = fechaCreacion.replace("T", " ").take(16), // "2026-10-05 11:20"
    detalles = detalles.map { DetallePedido(it.artesaniaId.toInt(), it.nombre, it.cantidad, it.precioUnitario) },
    cliente = cliente?.let { ClientePedido(it.nombreCompleto, it.rut, it.email, it.telefono) }
)
