package com.aleyleo.app

import com.aleyleo.app.model.EstadoDatos
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.ItemSolicitud
import com.aleyleo.app.model.estadoDesde
import com.aleyleo.app.remote.dto.DetalleDto
import com.aleyleo.app.remote.dto.PedidoDto
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.dto.aRequest
import com.aleyleo.app.viewmodel.validarCheckout
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// HU-10 (generar pedido) y HU-11 (pagar). Stock, total y código los calcula el backend;
// aquí se prueba lo que hace la app: validar, armar el body y leer la respuesta.
class PedidoTest {

    @Test
    fun direccionYComunaSonObligatorias() {
        assertTrue(validarCheckout("", "Providencia").hayErrores)
        assertTrue(validarCheckout("Av. Siempre Viva 123", "   ").hayErrores)
        assertFalse(validarCheckout("Av. Siempre Viva 123", "Providencia").hayErrores)
    }

    @Test
    fun elPedidoSoloEnviaIdYCantidad() {
        val item = ItemSolicitud(artesaniaId = 6, cantidad = 2).aRequest()
        assertEquals(6L, item.artesaniaId)
        assertEquals(2, item.cantidad)
    }

    @Test
    fun pedidoDelClienteUsaElIdDeLaSesion() {
        val dto = PedidoDto(
            id = 8L, codigo = "PED-2026-0008", estado = EstadoPedido.GENERADA, total = 28000,
            fechaCreacion = "2026-12-03T10:15:42.123", direccionDespacho = "Av. Siempre Viva 123",
            comunaDespacho = "Providencia", notas = "Para regalo",
            detalles = listOf(DetalleDto(6L, "Paila de Cobre", 2, 14000)),
            cliente = null // Mis pedidos no trae "cliente"
        )
        val pedido = dto.aModelo(idCliente = 2)

        assertEquals(2, pedido.usuarioId)
        assertEquals(EstadoPedido.GENERADA, pedido.estado)
        assertEquals("2026-12-03 10:15", pedido.fechaCreacion)
        assertEquals(28000, pedido.total)
        assertNull(pedido.cliente)
    }

    @Test
    fun respuestaDelRepositorioSeConvierteEnEstadoDePantalla() {
        assertEquals(EstadoDatos.Listo, estadoDesde(null))
        assertEquals(EstadoDatos.Error("Sin conexión"), estadoDesde("Sin conexión"))
    }
}
