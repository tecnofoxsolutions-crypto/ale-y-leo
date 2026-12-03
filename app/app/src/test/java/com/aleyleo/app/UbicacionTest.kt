package com.aleyleo.app

import com.aleyleo.app.util.DireccionEncontrada
import com.aleyleo.app.util.armarDireccion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

// AP-22: cómo se arma la dirección con lo que responde el Geocoder.
class UbicacionTest {

    @Test
    fun calleYNumeroConLocalidad() {
        val d = armarDireccion("Avenida Providencia", "1234", "Avenida Providencia 1234, Providencia, Chile", "Providencia", "Santiago")
        assertEquals(DireccionEncontrada("Avenida Providencia 1234", "Providencia"), d)
    }

    @Test
    fun sinCalleUsaLaPrimeraParteDeLaLineaCompleta() {
        val d = armarDireccion(null, null, "Los Artesanos 450, Ñuñoa, Región Metropolitana", null, "Santiago")
        assertEquals(DireccionEncontrada("Los Artesanos 450", "Santiago"), d)
    }

    @Test
    fun calleSinNumero() {
        val d = armarDireccion("Pasaje Los Aromos", "", null, "Maipú", null)
        assertEquals(DireccionEncontrada("Pasaje Los Aromos", "Maipú"), d)
    }

    @Test
    fun sinDatosDevuelveNull() {
        assertNull(armarDireccion(null, null, null, null, null))
        assertNull(armarDireccion("", " ", "", "", ""))
    }
}
