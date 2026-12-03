package com.aleyleo.app.datos

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aleyleo.app.model.Usuario
import com.google.gson.Gson
import kotlinx.coroutines.flow.first

// DataStore crea un archivo "sesion" en el teléfono (pares clave -> valor).
// Va fuera de la clase para que exista UNA sola instancia en toda la app.
private val Context.dataStore by preferencesDataStore(name = "sesion")

// Lo que queda guardado entre aperturas de la app.
data class SesionGuardada(
    val token: String,
    val usuario: Usuario
)

// Guarda el token JWT y el usuario para que, al volver a abrir la app,
// el Splash entre directo sin pedir el login otra vez (AP-13).
class SesionDataStore(private val context: Context) {

    private val claveToken = stringPreferencesKey("token")
    private val claveUsuario = stringPreferencesKey("usuario") // el Usuario convertido a JSON
    private val gson = Gson()

    suspend fun guardar(token: String, usuario: Usuario) {
        context.dataStore.edit { datos ->
            datos[claveToken] = token
            datos[claveUsuario] = gson.toJson(usuario)
        }
    }

    // Devuelve la sesión guardada, o null si no hay. first() lee el valor actual una sola vez.
    suspend fun leer(): SesionGuardada? {
        val datos = context.dataStore.data.first()
        val token = datos[claveToken] ?: return null
        val usuario = datos[claveUsuario]?.let { gson.fromJson(it, Usuario::class.java) } ?: return null
        return SesionGuardada(token, usuario)
    }

    suspend fun borrar() {
        context.dataStore.edit { it.clear() }
    }
}
