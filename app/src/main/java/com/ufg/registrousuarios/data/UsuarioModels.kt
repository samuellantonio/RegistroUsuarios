package com.ufg.registrousuarios.data

// Modelo principal del usuario
data class UsuarioResponse(
    val id: String,
    val name: String,
    val email: String,
    val phone: String,
    val photo_url: String? = null,
    val created_at: String? = null,
    val updated_at: String? = null
)

// Respuesta genérica de la API
data class ApiResult<T>(
    val success: Boolean,
    val message: String? = null,
    val data: T? = null,
    val error: String? = null
)

// Respuesta de subida de fotos
data class FotoUploadResponse(
    val success: Boolean,
    val url: String,
    val message: String? = null,
    val error: String? = null
)
