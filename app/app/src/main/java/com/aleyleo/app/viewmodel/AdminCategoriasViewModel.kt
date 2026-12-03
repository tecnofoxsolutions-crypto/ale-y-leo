package com.aleyleo.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.model.Categoria
import com.aleyleo.app.model.EstadoDatos
import com.aleyleo.app.model.ResultadoCatalogo
import com.aleyleo.app.model.estadoDesde
import com.aleyleo.app.repository.CatalogoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Una fila de P19: la categoría y cuántas artesanías activas tiene.
data class FilaCategoria(val categoria: Categoria, val artesaniasActivas: Int)

// ViewModel de P19 Admin: categorías (HU-19).
class AdminCategoriasViewModel : ViewModel() {

    private val repository = CatalogoRepository

    private val _estado = MutableStateFlow<EstadoDatos>(EstadoDatos.Cargando)
    val estado: StateFlow<EstadoDatos> = _estado.asStateFlow()

    val filas: StateFlow<List<FilaCategoria>> =
        combine(repository.categorias, repository.artesanias) { categorias, artesanias ->
            categorias.map { categoria ->
                FilaCategoria(categoria, artesanias.count { it.categoriaId == categoria.id && it.activo })
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        cargar()
    }

    // Trae categorías y artesanías (para contar las activas). También lo llama "Reintentar".
    fun cargar() {
        viewModelScope.launch {
            _estado.value = EstadoDatos.Cargando
            _estado.value = estadoDesde(repository.cargarCatalogoAdmin())
        }
    }

    // id 0 = nueva. Devuelve Error con el mensaje del backend para mostrarlo en el diálogo.
    suspend fun guardar(id: Int, nombre: String, descripcion: String): ResultadoCatalogo {
        return repository.guardarCategoria(id, nombre, descripcion)
    }

    // Si tiene artesanías activas, el backend responde 409 y el mensaje vuelve en el Error.
    suspend fun cambiarActivo(categoria: Categoria): ResultadoCatalogo {
        return repository.cambiarActivoCategoria(categoria.id, !categoria.activo)
    }
}
