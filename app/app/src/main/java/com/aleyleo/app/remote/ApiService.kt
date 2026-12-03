package com.aleyleo.app.remote

import com.aleyleo.app.model.DatosRegistro
import com.aleyleo.app.remote.dto.AuthResponse
import com.aleyleo.app.remote.dto.LoginRequest
import com.aleyleo.app.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

// Endpoints del backend. Retrofit lee las anotaciones y arma cada petición HTTP.
// "suspend": la llamada espera la respuesta sin bloquear la pantalla.
// Las rutas no empiezan con "/" porque se pegan a la URL base (BuildConfig.URL_BASE).
interface ApiService {

    // ---------- Autenticación (públicos) ----------

    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): AuthResponse

    // DatosRegistro tiene los mismos campos que el body de /registro, así que se envía tal cual.
    @POST("api/auth/registro")
    suspend fun registro(@Body datos: DatosRegistro): AuthResponse

    // ---------- Usuario con sesión iniciada ----------

    @GET("api/usuarios/me")
    suspend fun obtenerPerfil(): UsuarioDto
}
