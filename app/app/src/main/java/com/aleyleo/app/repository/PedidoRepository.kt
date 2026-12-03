package com.aleyleo.app.repository

import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.ItemSolicitud
import com.aleyleo.app.model.Pedido
import com.aleyleo.app.model.ResultadoPedido
import com.aleyleo.app.remote.RetrofitCliente
import com.aleyleo.app.remote.dto.CambiarEstadoRequest
import com.aleyleo.app.remote.dto.CrearPedidoRequest
import com.aleyleo.app.remote.dto.PedidoDto
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.dto.aRequest
import com.aleyleo.app.remote.mensajeDeError
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Repositorio de pedidos: llama a la API. Las reglas (stock, total, código del pedido,
// transiciones de estado y reposición de stock) las aplica el backend (PedidoService);
// la app solo envía la petición y muestra el resultado o el mensaje de error.
object PedidoRepository {

    private val api = RetrofitCliente.api

    // Pedidos cargados: los del cliente (Mis pedidos) o todos (admin).
    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    fun obtenerPedido(id: Int): Pedido? {
        return _pedidos.value.find { it.id == id }
    }

    // GET /api/pedidos/mis-pedidos (HU-12). Devuelve null si salió bien, o el mensaje de error.
    suspend fun cargarMisPedidos(): String? {
        return try {
            _pedidos.value = api.misPedidos().map { aModelo(it) }
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // GET /api/admin/pedidos (HU-14): todos los pedidos, con los datos del cliente.
    suspend fun cargarPedidosAdmin(): String? {
        return try {
            _pedidos.value = api.pedidosAdmin().map { aModelo(it) }
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // POST /api/pedidos (HU-10): el backend valida el stock y crea el pedido en estado GENERADA.
    // Si falta stock responde 409 STOCK_INSUFICIENTE y el mensaje llega en el Error.
    suspend fun crearPedido(
        items: List<ItemSolicitud>,
        direccion: String,
        comuna: String,
        notas: String
    ): ResultadoPedido {
        return enviar {
            api.crearPedido(
                CrearPedidoRequest(
                    items = items.map { it.aRequest() },
                    direccionDespacho = direccion.trim(),
                    comunaDespacho = comuna.trim(),
                    notas = notas.trim()
                )
            )
        }
    }

    // POST /api/pedidos/{id}/pagar (HU-11): el backend descuenta el stock.
    suspend fun pagar(pedidoId: Int): ResultadoPedido {
        val resultado = enviar { api.pagarPedido(pedidoId) }
        if (resultado is ResultadoPedido.Exito) {
            CatalogoRepository.cargarCatalogo() // el stock cambió: actualiza el catálogo
        }
        return resultado
    }

    // POST /api/pedidos/{id}/cancelar (HU-13): solo desde GENERADA (si no, 409).
    suspend fun cancelar(pedidoId: Int): ResultadoPedido {
        return enviar { api.cancelarPedido(pedidoId) }
    }

    // PATCH /api/admin/pedidos/{id}/estado (HU-15): una transición inválida responde 409.
    suspend fun cambiarEstadoAdmin(pedidoId: Int, nuevo: EstadoPedido): ResultadoPedido {
        return enviar { api.cambiarEstadoPedido(pedidoId, CambiarEstadoRequest(nuevo)) }
    }

    // Al cerrar sesión: no deja los pedidos de un usuario a la vista del siguiente.
    fun limpiar() {
        _pedidos.value = emptyList()
    }

    // Hace la llamada, guarda el pedido que responde el backend en la lista y lo devuelve.
    // "llamada" es una función: así las 4 operaciones comparten el mismo try/catch.
    private suspend fun enviar(llamada: suspend () -> PedidoDto): ResultadoPedido {
        return try {
            val pedido = aModelo(llamada())
            _pedidos.update { lista ->
                if (lista.any { it.id == pedido.id }) {
                    lista.map { if (it.id == pedido.id) pedido else it }
                } else {
                    lista + pedido
                }
            }
            ResultadoPedido.Exito(pedido)
        } catch (e: Exception) {
            ResultadoPedido.Error(mensajeDeError(e))
        }
    }

    // En Mis pedidos el backend no envía el cliente: es el usuario de la sesión.
    private fun aModelo(dto: PedidoDto): Pedido {
        return dto.aModelo(idCliente = AuthRepository.sesion.value?.id ?: 0)
    }
}
