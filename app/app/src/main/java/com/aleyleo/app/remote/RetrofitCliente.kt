package com.aleyleo.app.remote

import com.aleyleo.app.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Crea Retrofit una sola vez para toda la app (object = una única instancia).
object RetrofitCliente {

    // OkHttp es quien envía las peticiones. Los interceptores se ejecutan en cada una:
    // 1) AuthInterceptor agrega el token, 2) el de logging muestra la petición en Logcat (solo en debug).
    private val clienteHttp = OkHttpClient.Builder()
        .addInterceptor(AuthInterceptor())
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
        })
        .connectTimeout(10, TimeUnit.SECONDS) // si el backend está apagado, no esperar demasiado
        .readTimeout(20, TimeUnit.SECONDS)
        .build()

    // GsonConverterFactory convierte el JSON de la respuesta en nuestras data classes (y al revés).
    val api: ApiService = Retrofit.Builder()
        .baseUrl(BuildConfig.URL_BASE)
        .client(clienteHttp)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(ApiService::class.java)
}
