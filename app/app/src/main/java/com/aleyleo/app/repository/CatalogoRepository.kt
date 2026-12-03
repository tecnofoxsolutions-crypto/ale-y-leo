package com.aleyleo.app.repository

import android.content.Context
import android.net.Uri
import com.aleyleo.app.model.Artesania
import com.aleyleo.app.model.Categoria
import com.aleyleo.app.model.ResultadoCatalogo
import com.aleyleo.app.remote.RetrofitCliente
import com.aleyleo.app.remote.dto.CategoriaRequest
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.dto.aRequest
import com.aleyleo.app.remote.mensajeDeError
import com.aleyleo.app.util.olvidarImagenEnCache
import com.aleyleo.app.util.parteImagen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext

// Repositorio del catálogo: trae categorías y artesanías del backend con Retrofit.
// Es un "object" para que todas las pantallas compartan los mismos datos:
// las funciones "cargar..." llenan los StateFlow y las pantallas se redibujan solas.
// Las reglas (nombre repetido, categoría con artesanías activas...) las aplica el backend.
object CatalogoRepository {

    private val api = RetrofitCliente.api

    private val _categorias = MutableStateFlow<List<Categoria>>(emptyList())
    val categorias: StateFlow<List<Categoria>> = _categorias.asStateFlow()

    private val _artesanias = MutableStateFlow<List<Artesania>>(emptyList())
    val artesanias: StateFlow<List<Artesania>> = _artesanias.asStateFlow()

    fun obtenerArtesania(id: Int): Artesania? {
        return _artesanias.value.find { it.id == id }
    }

    fun obtenerCategoria(id: Int): Categoria? {
        return _categorias.value.find { it.id == id }
    }

    // GET /api/categorias y GET /api/artesanias (públicos: solo lo activo).
    // Devuelve null si salió bien, o el mensaje de error para mostrarlo en pantalla.
    suspend fun cargarCatalogo(): String? {
        return try {
            _categorias.value = api.categorias().map { it.aModelo() }
            _artesanias.value = api.artesanias().map { it.aModelo() }
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // Admin: GET /api/admin/categorias y /api/admin/artesanias (incluyen las inactivas).
    suspend fun cargarCatalogoAdmin(): String? {
        return try {
            _categorias.value = api.categoriasAdmin().map { it.aModelo() }
            _artesanias.value = api.artesaniasAdmin().map { it.aModelo() }
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // ---------- Admin: artesanías (HU-16) ----------

    // POST /api/admin/artesanias (id 0 = nueva) o PUT /api/admin/artesanias/{id}.
    // Los campos ya vienen validados por el ViewModel; el backend los vuelve a validar.
    suspend fun guardarArtesania(artesania: Artesania): ResultadoCatalogo {
        return try {
            val guardada = if (artesania.id == 0) {
                api.crearArtesania(artesania.aRequest())
            } else {
                api.editarArtesania(artesania.id, artesania.aRequest())
            }.aModelo()
            reemplazarArtesania(guardada)
            ResultadoCatalogo.Exito(guardada.id)
        } catch (e: Exception) {
            ResultadoCatalogo.Error(mensajeDeError(e))
        }
    }

    // Sube la imagen elegida (galería o cámara) para una artesanía ya guardada (AP-16).
    suspend fun subirImagenArtesania(context: Context, id: Int, uri: Uri): ResultadoCatalogo {
        return try {
            val parte = withContext(Dispatchers.IO) { parteImagen(context, uri) }
            val guardada = api.subirImagenArtesania(id, parte).aModelo()
            olvidarImagenEnCache(context, guardada.imagenUrl)
            reemplazarArtesania(guardada)
            ResultadoCatalogo.Exito(id)
        } catch (e: Exception) {
            ResultadoCatalogo.Error(mensajeDeError(e))
        }
    }

    // Borrado lógico: desactivar = DELETE (queda oculta, pero sigue existiendo);
    // reactivar = PUT con activo = true.
    suspend fun cambiarActivoArtesania(id: Int, activo: Boolean): ResultadoCatalogo {
        val actual = obtenerArtesania(id) ?: return ResultadoCatalogo.Error("Artesanía no encontrada")
        return try {
            if (activo) {
                api.editarArtesania(id, actual.copy(activo = true).aRequest())
            } else {
                api.desactivarArtesania(id)
            }
            reemplazarArtesania(actual.copy(activo = activo))
            ResultadoCatalogo.Exito(id)
        } catch (e: Exception) {
            ResultadoCatalogo.Error(mensajeDeError(e))
        }
    }

    // Reemplaza la artesanía en la lista (o la agrega si es nueva) para que todas las pantallas la vean.
    fun reemplazarArtesania(artesania: Artesania) {
        _artesanias.update { lista ->
            if (lista.any { it.id == artesania.id }) {
                lista.map { if (it.id == artesania.id) artesania else it }
            } else {
                lista + artesania
            }
        }
    }

    // ---------- Admin: categorías (HU-19) ----------

    // POST /api/admin/categorias (id 0 = nueva) o PUT /api/admin/categorias/{id}.
    // Nombre vacío o repetido: el backend responde 400 o 409 con el mensaje.
    suspend fun guardarCategoria(id: Int, nombre: String, descripcion: String): ResultadoCatalogo {
        val datos = CategoriaRequest(nombre.trim(), descripcion.trim())
        return try {
            val guardada = if (id == 0) {
                api.crearCategoria(datos)
            } else {
                api.editarCategoria(id, datos)
            }.aModelo()
            reemplazarCategoria(guardada)
            ResultadoCatalogo.Exito(guardada.id)
        } catch (e: Exception) {
            ResultadoCatalogo.Error(mensajeDeError(e))
        }
    }

    // Desactivar = DELETE. Si todavía tiene artesanías activas, el backend responde 409 y se muestra su mensaje.
    // Reactivar = PUT con activo = true.
    suspend fun cambiarActivoCategoria(id: Int, activo: Boolean): ResultadoCatalogo {
        val actual = obtenerCategoria(id) ?: return ResultadoCatalogo.Error("Categoría no encontrada")
        return try {
            if (activo) {
                api.editarCategoria(id, CategoriaRequest(actual.nombre, actual.descripcion, activo = true))
            } else {
                api.desactivarCategoria(id)
            }
            reemplazarCategoria(actual.copy(activo = activo))
            ResultadoCatalogo.Exito(id)
        } catch (e: Exception) {
            ResultadoCatalogo.Error(mensajeDeError(e))
        }
    }

    private fun reemplazarCategoria(categoria: Categoria) {
        _categorias.update { lista ->
            if (lista.any { it.id == categoria.id }) {
                lista.map { if (it.id == categoria.id) categoria else it }
            } else {
                lista + categoria
            }
        }
    }

    fun artesaniasActivasEn(categoriaId: Int): Int {
        return _artesanias.value.count { it.categoriaId == categoriaId && it.activo }
    }
}
