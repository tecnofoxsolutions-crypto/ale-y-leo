package com.aleyleo.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import com.aleyleo.app.database.AppDatabase
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.repository.AuthRepository
import com.aleyleo.app.repository.CarroRepository
import com.aleyleo.app.repository.FavoritoRepository
import com.aleyleo.app.repository.PedidoRepository
import com.aleyleo.app.util.tamanoArchivo
import com.aleyleo.app.util.validarComuna
import com.aleyleo.app.util.validarDireccion
import com.aleyleo.app.util.validarImagen
import com.aleyleo.app.util.validarNombre
import com.aleyleo.app.util.validarTelefono
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Formulario de Editar perfil (P14). Cada error es null si el campo está bien.
data class FormularioPerfil(
    val nombreCompleto: String = "",
    val telefono: String = "",
    val direccion: String = "",
    val comuna: String = "",
    val errorNombre: String? = null,
    val errorTelefono: String? = null,
    val errorDireccion: String? = null,
    val errorComuna: String? = null,
    val errorGeneral: String? = null, // error del backend al guardar
    val guardando: Boolean = false // true mientras espera al backend
)

// Foto de perfil nueva (AP-16): se ve como vista previa y se sube al tocar "Guardar foto".
data class EstadoFoto(
    val nueva: Uri? = null, // null = no hay foto nueva elegida
    val subiendo: Boolean = false,
    val error: String? = null
)

// ViewModel de Perfil (P13) y Editar perfil (P14). Lo usan el cliente y la admin.
// AndroidViewModel porque al cerrar sesión vacía el carro y los favoritos de Room.
class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val carroRepository: CarroRepository
    private val favoritoRepository: FavoritoRepository

    val sesion: StateFlow<Usuario?> = AuthRepository.sesion

    private val _formulario = MutableStateFlow(FormularioPerfil())
    val formulario: StateFlow<FormularioPerfil> = _formulario.asStateFlow()

    private val _foto = MutableStateFlow(EstadoFoto())
    val foto: StateFlow<EstadoFoto> = _foto.asStateFlow()

    init {
        val database = AppDatabase.getDatabase(application)
        carroRepository = CarroRepository(database.itemCarroDao())
        favoritoRepository = FavoritoRepository(database.favoritoDao())

        // El formulario parte con los datos actuales del usuario.
        sesion.value?.let { usuario ->
            _formulario.value = FormularioPerfil(
                nombreCompleto = usuario.nombreCompleto,
                telefono = usuario.telefono,
                direccion = usuario.direccion,
                comuna = usuario.comuna
            )
        }
    }

    fun cambiarNombre(texto: String) = _formulario.update { it.copy(nombreCompleto = texto, errorNombre = null) }
    fun cambiarTelefono(texto: String) = _formulario.update { it.copy(telefono = texto, errorTelefono = null) }
    fun cambiarDireccion(texto: String) = _formulario.update { it.copy(direccion = texto, errorDireccion = null) }
    fun cambiarComuna(texto: String) = _formulario.update { it.copy(comuna = texto, errorComuna = null) }

    // Valida con las mismas reglas del registro (HU-03) y envía PUT /api/usuarios/me.
    // Devuelve true si se guardó; si el backend responde error, queda en errorGeneral.
    suspend fun guardar(): Boolean {
        val f = _formulario.value
        val conErrores = f.copy(
            errorNombre = validarNombre(f.nombreCompleto),
            errorTelefono = validarTelefono(f.telefono),
            errorDireccion = validarDireccion(f.direccion),
            errorComuna = validarComuna(f.comuna)
        )
        _formulario.value = conErrores

        val hayErrores = listOf(
            conErrores.errorNombre, conErrores.errorTelefono,
            conErrores.errorDireccion, conErrores.errorComuna
        ).any { it != null }
        if (hayErrores) return false

        _formulario.update { it.copy(guardando = true, errorGeneral = null) }
        val error = AuthRepository.actualizarPerfil(f.nombreCompleto, f.telefono, f.direccion, f.comuna)
        _formulario.update { it.copy(guardando = false, errorGeneral = error) }
        return error == null
    }

    // Foto elegida (galería o cámara): solo JPG o PNG de hasta 5 MB, igual que en el backend.
    fun elegirFoto(uri: Uri) {
        val contexto = getApplication<Application>()
        val error = validarImagen(contexto.contentResolver.getType(uri), tamanoArchivo(contexto, uri))
        _foto.value = if (error == null) EstadoFoto(nueva = uri) else EstadoFoto(error = error)
    }

    fun descartarFoto() {
        _foto.value = EstadoFoto()
    }

    // Sube la foto nueva a POST /api/usuarios/me/foto. Si sale bien, la sesión queda con la nueva fotoUrl.
    suspend fun subirFoto() {
        val uri = _foto.value.nueva ?: return
        _foto.update { it.copy(subiendo = true, error = null) }
        val error = AuthRepository.subirFoto(getApplication(), uri)
        _foto.value = if (error == null) EstadoFoto() else EstadoFoto(nueva = uri, error = error)
    }

    // Cierra sesión (HU-03): borra la sesión y vacía carro y favoritos (D11).
    // "suspend" para que la pantalla espere a que Room termine antes de ir al Login.
    suspend fun cerrarSesion() {
        carroRepository.carroVaciar()
        favoritoRepository.favoritosVaciar()
        PedidoRepository.limpiar()
        AuthRepository.cerrarSesion() // borra el token JWT de DataStore
    }
}
