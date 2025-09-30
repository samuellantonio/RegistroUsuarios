package com.ufg.registrousuarios.data

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // 🌐 URLs
    private const val PRODUCTION_URL = "https://registro-usuarios-api.onrender.com/"
    private const val EMULATOR_URL = "http://10.0.2.2:8000/"
    private const val LOCAL_NETWORK_URL = "http://192.168.1.45:8000/" // 👈 cámbiala por tu IP local si usas dispositivo físico

    // 🔧 MODO: cambia según tu necesidad
    private const val MODE = "production"
    // Opciones: "production", "emulator", "local"

    private val BASE_URL = when (MODE) {
        "production" -> PRODUCTION_URL
        "emulator" -> EMULATOR_URL
        "local" -> LOCAL_NETWORK_URL
        else -> PRODUCTION_URL
    }

    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val api: UsuarioApiService = retrofit.create(UsuarioApiService::class.java)
}
