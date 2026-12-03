package com.aleyleo.app

import com.aleyleo.app.datos.DatosPrueba
import com.aleyleo.app.util.leerIdDeQr
import com.aleyleo.app.util.textoQrArtesania
import com.aleyleo.app.viewmodel.ResultadoQr
import com.aleyleo.app.viewmodel.interpretarQr
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Lector de QR (AP-26): qué hace la app con el texto que devuelve la cámara.
class QrTest {

    private val artesanias = DatosPrueba.artesanias
    private val categorias = DatosPrueba.categorias

    @Test
    fun formatoDelQr() {
        assertEquals("aleyleo:artesania:6", textoQrArtesania(6))
        assertEquals(6, leerIdDeQr("aleyleo:artesania:6"))
        assertEquals(16, leerIdDeQr("  ALEYLEO:artesania:16 "))
    }

    @Test
    fun qrAjenoOMalFormadoNoTieneId() {
        assertNull(leerIdDeQr("https://www.google.cl"))
        assertNull(leerIdDeQr("aleyleo:artesania:"))
        assertNull(leerIdDeQr("aleyleo:artesania:abc"))
        assertNull(leerIdDeQr("aleyleo:artesania:0"))
        assertNull(leerIdDeQr(""))
    }

    @Test
    fun qrValidoAbreLaArtesania() {
        assertEquals(ResultadoQr.AbrirArtesania(6), interpretarQr("aleyleo:artesania:6", artesanias, categorias))
    }

    @Test
    fun qrDeOtraCosaDaError() {
        val resultado = interpretarQr("https://www.google.cl", artesanias, categorias)
        assertTrue(resultado is ResultadoQr.Error)
        assertEquals("Este código QR no es de Ale y Leo", (resultado as ResultadoQr.Error).mensaje)
    }

    @Test
    fun artesaniaInexistenteOInactivaDaError() {
        assertTrue(interpretarQr("aleyleo:artesania:999", artesanias, categorias) is ResultadoQr.Error)

        val conInactiva = artesanias.map { if (it.id == 6) it.copy(activo = false) else it }
        assertTrue(interpretarQr("aleyleo:artesania:6", conInactiva, categorias) is ResultadoQr.Error)
    }
}
