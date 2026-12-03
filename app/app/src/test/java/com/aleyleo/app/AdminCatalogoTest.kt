package com.aleyleo.app

import com.aleyleo.app.datos.DatosPrueba
import com.aleyleo.app.remote.dto.ArtesaniaDto
import com.aleyleo.app.remote.dto.CategoriaDto
import com.aleyleo.app.remote.dto.CategoriaResumenDto
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.dto.aRequest
import com.aleyleo.app.util.validarImagen
import com.aleyleo.app.util.validarPrecio
import com.aleyleo.app.util.validarStock
import com.aleyleo.app.viewmodel.FormularioProducto
import com.aleyleo.app.viewmodel.filtrarCatalogo
import com.aleyleo.app.viewmodel.filtrarProductosAdmin
import com.aleyleo.app.viewmodel.validarProducto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Reglas de HU-16 (productos) y HU-19 (categorías) de la admin que revisa la app antes de enviar.
// Nombre repetido o categoría con artesanías activas los rechaza el backend (409).
class AdminCatalogoTest {

    private val productoValido = FormularioProducto(
        nombre = "Vasija Pomaire", categoriaId = 3, descripcion = "Vasija de greda",
        materiales = "Greda", precio = "12000", stock = "0"
    )

    @Test
    fun formularioValidoNoTieneErrores() {
        assertFalse(validarProducto(productoValido).hayErrores) // stock 0 está permitido
    }

    @Test
    fun camposObligatoriosPrecioYStock() {
        val vacio = validarProducto(FormularioProducto())
        assertNotNull(vacio.errorNombre)
        assertNotNull(vacio.errorCategoria)
        assertNotNull(vacio.errorDescripcion)
        assertNotNull(vacio.errorMateriales)

        assertNotNull(validarPrecio("0"))
        assertNotNull(validarPrecio(""))
        assertNull(validarPrecio("990"))
        assertNotNull(validarStock("-1"))
        assertNull(validarStock("0"))
    }

    @Test
    fun imagenSoloJpgOPngDeHasta5MB() {
        assertNull(validarImagen("image/jpeg", 1_000_000))
        assertNull(validarImagen("image/png", 5L * 1024 * 1024))
        assertNotNull(validarImagen("image/gif", 1_000))
        assertNotNull(validarImagen("image/jpeg", 5L * 1024 * 1024 + 1))
    }

    @Test
    fun artesaniaDelBackendSeConvierteAlModelo() {
        val dto = ArtesaniaDto(
            id = 6L, nombre = "Paila de Cobre", descripcion = "Paila tradicional",
            materialesTecnica = "Cobre martillado", precioBase = 14000, stock = 5,
            imagenUrl = null, activo = true, categoria = CategoriaResumenDto(2L, "Cobre")
        )
        val artesania = dto.aModelo()

        assertEquals(6, artesania.id)
        assertEquals(2, artesania.categoriaId) // viene dentro de "categoria"
        assertEquals("", artesania.imagenUrl)  // sin imagen
    }

    @Test
    fun categoriaSinDescripcionQuedaVacia() {
        val categoria = CategoriaDto(5L, "Cestería", null, true).aModelo()
        assertEquals("", categoria.descripcion)
    }

    @Test
    fun elBodyDelProductoLlevaLaCategoriaComoLong() {
        val request = DatosPrueba.artesanias[5].aRequest()
        assertEquals(2L, request.categoriaId)
        assertEquals("Paila de Cobre", request.nombre)
    }

    @Test
    fun inactivaNoLaVeElClientePeroSiLaAdmin() {
        val artesanias = DatosPrueba.artesanias.map { if (it.id == 6) it.copy(activo = false) else it }
        val categorias = DatosPrueba.categorias

        assertTrue(filtrarCatalogo(artesanias, categorias, null, "").none { it.id == 6 }) // cliente no la ve
        assertTrue(filtrarProductosAdmin(artesanias, "").any { it.id == 6 })            // admin sí
    }
}
