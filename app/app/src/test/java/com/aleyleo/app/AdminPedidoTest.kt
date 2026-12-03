package com.aleyleo.app

import com.aleyleo.app.datos.DatosPrueba
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.remote.dto.ClienteDto
import com.aleyleo.app.remote.dto.DetalleDto
import com.aleyleo.app.remote.dto.PedidoDto
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.viewmodel.contarPorEstado
import com.aleyleo.app.viewmodel.filtrarPedidosAdmin
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

// HU-14 (lista de la admin) y HU-15 (botones de cambio de estado, tabla 5.3).
// Que una transición inválida se rechace y que rechazar reponga el stock lo hace el backend.
class AdminPedidoTest {

    @Test
    fun soloSeOfrecenLasTransicionesDeLaTabla() {
        assertEquals(listOf(EstadoPedido.RECIBIDA, EstadoPedido.RECHAZADA), EstadoPedido.PAGADA.siguientesParaAdmin())
        assertEquals(listOf(EstadoPedido.EN_PREPARACION, EstadoPedido.RECHAZADA), EstadoPedido.RECIBIDA.siguientesParaAdmin())
        assertEquals(listOf(EstadoPedido.FINALIZADA), EstadoPedido.EN_PREPARACION.siguientesParaAdmin())
        // GENERADA es del cliente; los estados finales no tienen salida.
        listOf(EstadoPedido.GENERADA, EstadoPedido.FINALIZADA, EstadoPedido.CANCELADA, EstadoPedido.RECHAZADA)
            .forEach { assertTrue(it.siguientesParaAdmin().isEmpty()) }
    }

    @Test
    fun contadoresYFiltroDeLaLista() {
        val pedidos = DatosPrueba.pedidos

        val contadores = contarPorEstado(pedidos)
        assertEquals(7, contadores.values.sum())
        assertEquals(1, contadores[EstadoPedido.PAGADA])

        // Todos, del más nuevo al más antiguo.
        assertEquals(listOf(7, 6, 5, 4, 3, 2, 1), filtrarPedidosAdmin(pedidos, null).map { it.id })
        assertEquals(listOf(4), filtrarPedidosAdmin(pedidos, EstadoPedido.PAGADA).map { it.id })
    }

    @Test
    fun unCambioDeEstadoSeVeEnLosContadores() {
        val pedidos = DatosPrueba.pedidos.map { if (it.id == 4) it.copy(estado = EstadoPedido.RECIBIDA) else it }

        val contadores = contarPorEstado(pedidos)
        assertEquals(0, contadores[EstadoPedido.PAGADA])
        assertEquals(2, contadores[EstadoPedido.RECIBIDA])
    }

    @Test
    fun pedidoDeLaAdminTraeLosDatosDelCliente() {
        val dto = PedidoDto(
            id = 1L, codigo = "PED-2026-0001", estado = EstadoPedido.FINALIZADA, total = 28000,
            fechaCreacion = "2026-10-05T11:20:00", direccionDespacho = "Av. Siempre Viva 123",
            comunaDespacho = "Providencia", notas = null,
            detalles = listOf(DetalleDto(6L, "Paila de Cobre", 2, 14000)),
            cliente = ClienteDto(2L, "18.432.567-5", "Sofía Valenzuela", "sofia@correo.cl", "+56987654321")
        )
        val pedido = dto.aModelo()

        assertEquals(2, pedido.usuarioId)
        assertEquals("Sofía Valenzuela", pedido.cliente?.nombreCompleto)
        assertEquals("2026-10-05 11:20", pedido.fechaCreacion) // formato que usa formatoFecha
        assertEquals(28000, pedido.total)
        assertEquals("", pedido.notas)
    }
}
