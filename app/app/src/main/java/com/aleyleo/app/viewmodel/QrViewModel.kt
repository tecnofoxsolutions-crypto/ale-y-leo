package com.aleyleo.app.viewmodel

import androidx.lifecycle.ViewModel
import com.aleyleo.app.model.Artesania
import com.aleyleo.app.model.Categoria
import com.aleyleo.app.repository.CatalogoRepository
import com.aleyleo.app.util.leerIdDeQr
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Qué hacer con un QR leído: abrir el detalle de una artesanía o mostrar un error.
sealed class ResultadoQr {
    data class AbrirArtesania(val id: Int) : ResultadoQr()
    data class Error(val mensaje: String) : ResultadoQr()
}

// ViewModel del lector de QR (AP-26), como el QrViewModel visto en clase.
// La cámara la abre la pantalla con Google Code Scanner; aquí solo se interpreta el contenido.
class QrViewModel : ViewModel() {

    // Último contenido leído (útil para depurar o mostrarlo en pantalla).
    private val _contenidoQR = MutableStateFlow("")
    val contenidoQR: StateFlow<String> = _contenidoQR.asStateFlow()

    // Busca la artesanía en el catálogo ya cargado desde el backend.
    fun guardarQR(contenido: String): ResultadoQr {
        _contenidoQR.value = contenido
        return interpretarQr(
            contenido,
            CatalogoRepository.artesanias.value,
            CatalogoRepository.categorias.value
        )
    }
}

// Un QR sirve solo si tiene el formato de Ale y Leo y la artesanía existe y está activa.
// Recibe las listas como parámetros para poder probarla sin backend.
fun interpretarQr(contenido: String, artesanias: List<Artesania>, categorias: List<Categoria>): ResultadoQr {
    val id = leerIdDeQr(contenido)
        ?: return ResultadoQr.Error("Este código QR no es de Ale y Leo")

    val artesania = artesanias.find { it.id == id }
    val categoria = artesania?.let { a -> categorias.find { it.id == a.categoriaId } }
    if (artesania == null || !artesania.activo || categoria?.activo != true) {
        return ResultadoQr.Error("Esta artesanía ya no está disponible")
    }
    return ResultadoQr.AbrirArtesania(id)
}
