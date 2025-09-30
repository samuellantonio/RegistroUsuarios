package com.ufg.registrousuarios.data

import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import retrofit2.HttpException
import java.io.File

class UsuarioRepository(
    private val api: UsuarioApiService = RetrofitClient.api
) {
    suspend fun list(): List<UsuarioResponse> {
        return api.getUsuarios()
    }

    suspend fun add(name: String, email: String, phone: String, photoUrl: String?) {
        api.addUsuario(name, email, phone, photoUrl)
    }

    suspend fun update(id: String, name: String, email: String, phone: String, photoUrl: String?) {
        api.updateUsuario(id, name, email, phone, photoUrl)
    }

    suspend fun delete(id: String) {
        api.deleteUsuario(id)
    }

    suspend fun uploadFoto(file: File): String {
        val requestFile = file.asRequestBody("image/*".toMediaType())
        val body = MultipartBody.Part.createFormData("photo", file.name, requestFile)

        val response = api.uploadFoto(body)
        if (response.success) {
            return response.url
        } else {
            throw HttpException(
                retrofit2.Response.error<Any>(
                    400,
                    okhttp3.ResponseBody.create(null, response.error ?: "Error al subir foto")
                )
            )
        }
    }
}
