package com.aleyleo.app.remote

import com.aleyleo.app.model.DatosRegistro
import com.aleyleo.app.remote.dto.ActualizarPerfilRequest
import com.aleyleo.app.remote.dto.ArtesaniaDto
import com.aleyleo.app.remote.dto.ArtesaniaRequest
import com.aleyleo.app.remote.dto.AuthResponse
import com.aleyleo.app.remote.dto.CambiarEstadoRequest
import com.aleyleo.app.remote.dto.CategoriaDto
import com.aleyleo.app.remote.dto.CategoriaRequest
import com.aleyleo.app.remote.dto.CrearPedidoRequest
import com.aleyleo.app.remote.dto.LoginRequest
import com.aleyleo.app.remote.dto.PedidoDto
import com.aleyleo.app.remote.dto.UsuarioDto
import okhttp3.MultipartBody
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Part
import retrofit2.http.Path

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

    @PUT("api/usuarios/me")
    suspend fun actualizarPerfil(@Body datos: ActualizarPerfilRequest): UsuarioDto

    // Foto de perfil (AP-16). Multipart: el archivo viaja en la parte "archivo", como pide el backend.
    @Multipart
    @POST("api/usuarios/me/foto")
    suspend fun subirFotoPerfil(@Part archivo: MultipartBody.Part): UsuarioDto

    // ---------- Catálogo (públicos) ----------

    @GET("api/categorias")
    suspend fun categorias(): List<CategoriaDto>

    @GET("api/artesanias")
    suspend fun artesanias(): List<ArtesaniaDto>

    // ---------- Pedidos del cliente ----------

    @POST("api/pedidos")
    suspend fun crearPedido(@Body datos: CrearPedidoRequest): PedidoDto

    @GET("api/pedidos/mis-pedidos")
    suspend fun misPedidos(): List<PedidoDto>

    @POST("api/pedidos/{id}/pagar")
    suspend fun pagarPedido(@Path("id") id: Int): PedidoDto

    @POST("api/pedidos/{id}/cancelar")
    suspend fun cancelarPedido(@Path("id") id: Int): PedidoDto

    // ---------- Admin: categorías ----------

    @GET("api/admin/categorias")
    suspend fun categoriasAdmin(): List<CategoriaDto>

    @POST("api/admin/categorias")
    suspend fun crearCategoria(@Body datos: CategoriaRequest): CategoriaDto

    @PUT("api/admin/categorias/{id}")
    suspend fun editarCategoria(@Path("id") id: Int, @Body datos: CategoriaRequest): CategoriaDto

    // Responde 204 sin cuerpo: no devuelve nada (si falla, lanza el error como las demás).
    @DELETE("api/admin/categorias/{id}")
    suspend fun desactivarCategoria(@Path("id") id: Int)

    // ---------- Admin: artesanías ----------

    @GET("api/admin/artesanias")
    suspend fun artesaniasAdmin(): List<ArtesaniaDto>

    @POST("api/admin/artesanias")
    suspend fun crearArtesania(@Body datos: ArtesaniaRequest): ArtesaniaDto

    @PUT("api/admin/artesanias/{id}")
    suspend fun editarArtesania(@Path("id") id: Int, @Body datos: ArtesaniaRequest): ArtesaniaDto

    @DELETE("api/admin/artesanias/{id}")
    suspend fun desactivarArtesania(@Path("id") id: Int)

    // Imagen de la artesanía (AP-16). Reemplaza la anterior en el servidor.
    @Multipart
    @POST("api/admin/artesanias/{id}/imagen")
    suspend fun subirImagenArtesania(@Path("id") id: Int, @Part archivo: MultipartBody.Part): ArtesaniaDto

    // ---------- Admin: pedidos ----------

    @GET("api/admin/pedidos")
    suspend fun pedidosAdmin(): List<PedidoDto>

    @PATCH("api/admin/pedidos/{id}/estado")
    suspend fun cambiarEstadoPedido(@Path("id") id: Int, @Body datos: CambiarEstadoRequest): PedidoDto
}
