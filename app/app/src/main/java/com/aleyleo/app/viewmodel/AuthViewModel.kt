package com.aleyleo.app.viewmodel

import androidx.lifecycle.ViewModel
import com.aleyleo.app.model.ResultadoAuth
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

// Estado del formulario de Login (P02).
data class FormularioLogin(
    val email: String = "",
    val password: String = "",
    val error: String? = null,
    val cargando: Boolean = false // true mientras espera al backend (desactiva el botón)
)

// ViewModel de Splash (P01) y Login (P02).
class AuthViewModel : ViewModel() {

    private val repository = AuthRepository

    val sesion: StateFlow<Usuario?> = repository.sesion

    // true si se llegó al Login porque el token venció (401).
    val sesionExpirada: StateFlow<Boolean> = repository.sesionExpirada

    private val _formulario = MutableStateFlow(FormularioLogin())
    val formulario: StateFlow<FormularioLogin> = _formulario.asStateFlow()

    fun cambiarEmail(texto: String) = _formulario.update { it.copy(email = texto, error = null) }
    fun cambiarPassword(texto: String) = _formulario.update { it.copy(password = texto, error = null) }

    // Splash: reutiliza el token guardado. Devuelve el rol, o null si hay que iniciar sesión.
    suspend fun recuperarSesion(): Rol? {
        return repository.recuperarSesion()?.rol
    }

    // Devuelve el rol para que la pantalla sepa a qué grafo ir, o null si falló (HU-02).
    // "suspend" porque espera la respuesta del backend.
    suspend fun iniciarSesion(): Rol? {
        val f = _formulario.value

        if (f.email.isBlank() || f.password.isBlank()) {
            _formulario.update { it.copy(error = "Ingresa tu email y tu contraseña") }
            return null
        }

        _formulario.update { it.copy(cargando = true, error = null) }
        val resultado = repository.iniciarSesion(f.email, f.password)
        _formulario.update { it.copy(cargando = false) }

        return when (resultado) {
            is ResultadoAuth.Exito -> resultado.usuario.rol
            is ResultadoAuth.Error -> {
                // Con credenciales malas el backend responde un mensaje genérico
                // que no dice si falló el email o la contraseña (seguridad).
                _formulario.update { it.copy(error = resultado.mensaje) }
                null
            }
        }
    }
}
