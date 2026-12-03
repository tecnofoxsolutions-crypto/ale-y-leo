package com.aleyleo.app

import com.aleyleo.app.model.Rol
import com.aleyleo.app.remote.dto.UsuarioDto
import com.aleyleo.app.remote.dto.aModelo
import com.aleyleo.app.remote.leerMensajeDeError
import com.aleyleo.app.viewmodel.AuthViewModel
import com.aleyleo.app.viewmodel.FormularioRegistro
import com.aleyleo.app.viewmodel.validarRegistro
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// Login (HU-02) y Registro (HU-01). El login y el registro reales los hace el backend;
// aquí se prueba lo que la app hace sola: validar el formulario y leer las respuestas.
class AuthTest {

    @Test
    fun loginSinDatosNoLlamaAlBackend() = runBlocking {
        val vm = AuthViewModel()
        assertNull(vm.iniciarSesion())
        assertEquals("Ingresa tu email y tu contraseña", vm.formulario.value.error)
    }

    @Test
    fun errorDelBackendMuestraSuMensaje() {
        val json401 = """{"status":401,"error":"CREDENCIALES_INVALIDAS","mensaje":"Email o contraseña incorrectos"}"""
        assertEquals("Email o contraseña incorrectos", leerMensajeDeError(json401))

        val json409 = """{"status":409,"error":"EMAIL_REGISTRADO","mensaje":"Ya existe una cuenta con ese email"}"""
        assertEquals("Ya existe una cuenta con ese email", leerMensajeDeError(json409))
    }

    @Test
    fun error400MuestraElDetalleDeLosCampos() {
        val json = """{"status":400,"error":"VALIDACION","mensaje":"Hay campos con errores",
            "campos":{"email":"El email no es válido"}}"""
        assertEquals("El email no es válido", leerMensajeDeError(json))
    }

    @Test
    fun respuestaQueNoEsJsonDevuelveNull() {
        assertNull(leerMensajeDeError("<html>Bad Gateway</html>"))
        assertNull(leerMensajeDeError(""))
    }

    @Test
    fun usuarioDelBackendSeConvierteAlModeloDeLaApp() {
        val dto = UsuarioDto(
            id = 2L, rut = "18.432.567-5", nombreCompleto = "Sofía Valenzuela", email = "sofia@correo.cl",
            telefono = "+56987654321", direccion = "Av. Siempre Viva 123", comuna = "Providencia",
            rol = Rol.CLIENTE, fotoUrl = null
        )
        val usuario = dto.aModelo()

        assertEquals(2, usuario.id) // Long del backend -> Int de la app
        assertEquals(Rol.CLIENTE, usuario.rol)
        assertEquals("", usuario.fotoUrl) // sin foto
    }

    @Test
    fun formularioDeRegistroValidaTodosLosCampos() {
        val vacio = validarRegistro(FormularioRegistro())
        assertTrue(vacio.hayErrores)
        assertNotNull(vacio.rut)
        assertNotNull(vacio.email)
        assertNotNull(vacio.confirmacion)

        val f = FormularioRegistro(
            rut = "10.000.013-K", nombre = "Pedro Pérez", email = "pedro@correo.cl",
            telefono = "+56955554444", direccion = "Calle Uno 1", comuna = "Santiago",
            password = "Secreta123", confirmacion = "Secreta124"
        )
        assertEquals("Las contraseñas no coinciden", validarRegistro(f).confirmacion)
        assertFalse(validarRegistro(f.copy(confirmacion = "Secreta123")).hayErrores)
    }
}
