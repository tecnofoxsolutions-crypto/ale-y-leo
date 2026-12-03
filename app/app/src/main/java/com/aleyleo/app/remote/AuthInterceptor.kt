package com.aleyleo.app.remote

import com.aleyleo.app.repository.AuthRepository
import okhttp3.Interceptor
import okhttp3.Response

// Se ejecuta antes de CADA petición. Si hay sesión, agrega el header
// "Authorization: Bearer <token>", así ninguna pantalla tiene que acordarse de enviarlo.
class AuthInterceptor : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = AuthRepository.token

        val peticion = if (token == null) {
            chain.request() // login, registro y catálogo no necesitan token
        } else {
            chain.request().newBuilder()
                .header("Authorization", "Bearer $token")
                .build()
        }

        val respuesta = chain.proceed(peticion)

        // 401 con token = el token venció o no es válido: la app debe volver al Login.
        if (respuesta.code == 401 && token != null) {
            AuthRepository.sesionVencida()
        }
        return respuesta
    }
}
