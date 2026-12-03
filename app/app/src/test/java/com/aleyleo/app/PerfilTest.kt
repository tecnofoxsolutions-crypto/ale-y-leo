package com.aleyleo.app

import com.aleyleo.app.datos.DatosPrueba
import com.aleyleo.app.util.formatoFecha
import com.aleyleo.app.util.validarEmail
import com.aleyleo.app.util.validarNombre
import com.aleyleo.app.util.validarPassword
import com.aleyleo.app.util.validarRut
import com.aleyleo.app.util.validarTelefono
import com.aleyleo.app.viewmodel.filtrarMisPedidos
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

// Validadores (HU-01 y HU-03) y Mis pedidos (HU-12).
class PerfilTest {


    @Test
    fun rutValidoConYSinPuntos() {
        assertNull(validarRut("18.432.567-5"))
        assertNull(validarRut("184325675"))
        assertNotNull(validarRut("18.432.567-4")) // dígito verificador incorrecto
        assertNotNull(validarRut(""))
    }

    @Test
    fun rutConDigitoK() {
        assertNull(validarRut("10.000.013-K"))
        assertNull(validarRut("10000013k")) // minúscula también vale
    }

    @Test
    fun telefonoCelularChileno() {
        assertNull(validarTelefono("+56987654321"))
        assertNull(validarTelefono("987654321"))
        assertNull(validarTelefono("+56 9 8765 4321"))
        assertNotNull(validarTelefono("22345678")) // fijo, no celular
        assertNotNull(validarTelefono(""))
    }

    @Test
    fun emailNombreYPassword() {
        assertNull(validarEmail("sofia@correo.cl"))
        assertNotNull(validarEmail("sofia@correo"))
        assertNotNull(validarNombre("  "))
        assertNotNull(validarPassword("1234567"))
        assertNull(validarPassword("Secreta123"))
        // BE-20: máximo 72 bytes, igual que el backend (40 letras ñ son 80 bytes).
        assertNotNull(validarPassword("a".repeat(73)))
        assertNotNull(validarPassword("ñ".repeat(40)))
        assertNull(validarPassword("a".repeat(72)))
    }

    @Test
    fun misPedidosSoloDelClienteYDelMasNuevoAlMasAntiguo() {
        val deSofia = filtrarMisPedidos(DatosPrueba.pedidos, usuarioId = 2)
        assertEquals(listOf(7, 4, 1), deSofia.map { it.id })
        assertEquals(emptyList<Int>(), filtrarMisPedidos(DatosPrueba.pedidos, null).map { it.id })
    }

    @Test
    fun fechaEnFormatoChileno() {
        assertEquals("21/10/2026 18:30", formatoFecha("2026-10-21 18:30"))
    }
}
