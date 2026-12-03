package com.aleyleo.app.repository

import android.content.Context
import android.net.Uri
import com.aleyleo.app.remote.dto.ActualizarPerfilRequest
import com.aleyleo.app.datos.SesionDataStore
import com.aleyleo.app.model.DatosRegistro
import com.aleyleo.app.model.ResultadoAuth
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.remote.RetrofitCliente
import com.aleyleo.app.remote.dto.LoginRequest
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.esNoAutenticado
import com.aleyleo.app.remote.mensajeDeError
import com.aleyleo.app.util.olvidarImagenEnCache
import com.aleyleo.app.util.parteImagen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

// Repositorio de autenticación: login, registro y sesión con el backend (JWT).
// Es un "object" para que toda la app comparta la misma sesión.
object AuthRepository {

    private val api = RetrofitCliente.api

    // Dónde se guarda la sesión en el teléfono. Se crea en MainActivity con inicializar().
    private var sesionDataStore: SesionDataStore? = null

    // Usuario con sesión iniciada (null = nadie conectado).
    private val _sesion = MutableStateFlow<Usuario?>(null)
    val sesion: StateFlow<Usuario?> = _sesion.asStateFlow()

    // true cuando el backend respondió 401: AppNavHost lo observa y vuelve al Login.
    private val _sesionExpirada = MutableStateFlow(false)
    val sesionExpirada: StateFlow<Boolean> = _sesionExpirada.asStateFlow()

    // Token JWT de la sesión actual. AuthInterceptor lo agrega a cada petición.
    // @Volatile: lo leen los hilos de OkHttp, así siempre ven el valor más reciente.
    @Volatile
    var token: String? = null
        private set

    // DataStore necesita un Context; se usa el de la aplicación (no el de una pantalla).
    fun inicializar(context: Context) {
        if (sesionDataStore == null) {
            sesionDataStore = SesionDataStore(context.applicationContext)
        }
    }

    // POST /api/auth/login (HU-02). Si las credenciales son malas, el backend responde 401
    // con "Email o contraseña incorrectos" y ese mensaje vuelve en el Error.
    suspend fun iniciarSesion(email: String, password: String): ResultadoAuth {
        return try {
            val respuesta = api.login(LoginRequest(email.trim(), password))
            abrirSesion(respuesta.token)
        } catch (e: Exception) {
            token = null // si falló a medias, no queda un token suelto
            ResultadoAuth.Error(mensajeDeError(e))
        }
    }

    // POST /api/auth/registro (HU-01): crea un CLIENTE y deja la sesión iniciada.
    // Email o RUT repetido: el backend responde 409 y se muestra su mensaje.
    suspend fun registrar(datos: DatosRegistro): ResultadoAuth {
        val limpios = datos.copy(
            rut = datos.rut.trim(),
            nombreCompleto = datos.nombreCompleto.trim(),
            email = datos.email.trim().lowercase(),
            telefono = datos.telefono.replace(" ", ""),
            direccion = datos.direccion.trim(),
            comuna = datos.comuna.trim()
        )
        return try {
            val respuesta = api.registro(limpios)
            abrirSesion(respuesta.token)
        } catch (e: Exception) {
            token = null // si falló a medias, no queda un token suelto
            ResultadoAuth.Error(mensajeDeError(e))
        }
    }

    // Con el token nuevo pide el perfil completo (GET /api/usuarios/me) y guarda todo en DataStore.
    private suspend fun abrirSesion(nuevoToken: String): ResultadoAuth {
        token = nuevoToken // desde aquí AuthInterceptor ya envía el token
        val usuario = api.obtenerPerfil().aModelo()
        _sesion.value = usuario
        _sesionExpirada.value = false
        sesionDataStore?.guardar(nuevoToken, usuario)
        return ResultadoAuth.Exito(usuario)
    }

    // Lo usa el Splash: si hay un token guardado, lo reutiliza y refresca los datos del usuario.
    // Devuelve el usuario (para saber su rol) o null si hay que pasar por el Login.
    suspend fun recuperarSesion(): Usuario? {
        val guardada = sesionDataStore?.leer() ?: return null
        token = guardada.token

        return try {
            val usuario = api.obtenerPerfil().aModelo()
            _sesion.value = usuario
            sesionDataStore?.guardar(guardada.token, usuario)
            usuario
        } catch (e: Exception) {
            if (esNoAutenticado(e)) {
                cerrarSesion() // el token venció (dura 24 horas): hay que volver a ingresar
                null
            } else {
                // Backend apagado o sin internet: entra igual con los datos guardados;
                // cada pantalla mostrará el error y el botón "Reintentar".
                _sesion.value = guardada.usuario
                guardada.usuario
            }
        }
    }

    // PUT /api/usuarios/me: guarda los datos editables del perfil (email y RUT no cambian).
    // Devuelve null si salió bien, o el mensaje de error del backend.
    suspend fun actualizarPerfil(nombreCompleto: String, telefono: String, direccion: String, comuna: String): String? {
        val datos = ActualizarPerfilRequest(
            nombreCompleto = nombreCompleto.trim(),
            telefono = telefono.replace(" ", ""),
            direccion = direccion.trim(),
            comuna = comuna.trim()
        )
        return try {
            actualizarSesion(api.actualizarPerfil(datos).aModelo())
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // Sube la foto de perfil (AP-16). Devuelve null si salió bien, o el mensaje de error.
    suspend fun subirFoto(context: Context, uri: Uri): String? {
        return try {
            val parte = withContext(Dispatchers.IO) { parteImagen(context, uri) }
            val usuario = api.subirFotoPerfil(parte).aModelo()
            olvidarImagenEnCache(context, usuario.fotoUrl)
            actualizarSesion(usuario)
            null
        } catch (e: Exception) {
            mensajeDeError(e)
        }
    }

    // Cambia el usuario de la sesión (en memoria y en DataStore) con lo que respondió el backend.
    private suspend fun actualizarSesion(usuario: Usuario) {
        _sesion.value = usuario
        token?.let { sesionDataStore?.guardar(it, usuario) }
    }

    // Cierra sesión: olvida el token y lo borra del teléfono.
    suspend fun cerrarSesion() {
        token = null
        _sesion.value = null
        sesionDataStore?.borrar()
    }

    // La llama AuthInterceptor al recibir un 401. Corre en un hilo de OkHttp, por eso
    // solo cambia valores en memoria; el token viejo de DataStore se descarta en el próximo Splash.
    fun sesionVencida() {
        if (_sesion.value == null) return // todavía no había sesión (por ejemplo, en el Splash)
        token = null
        _sesion.value = null
        _sesionExpirada.value = true
    }
}
