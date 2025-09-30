package com.ufg.registrousuarios.data

import okhttp3.MultipartBody
import retrofit2.http.*

interface UsuarioApiService {

    @GET("users")
    suspend fun getUsuarios(): List<UsuarioResponse>

    @FormUrlEncoded
    @POST("users")
    suspend fun addUsuario(
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("photo_url") photoUrl: String? = null
    )

    @FormUrlEncoded
    @PUT("users/{id}")
    suspend fun updateUsuario(
        @Path("id") id: String,
        @Field("name") name: String,
        @Field("email") email: String,
        @Field("phone") phone: String,
        @Field("photo_url") photoUrl: String? = null
    )

    @DELETE("users/{id}")
    suspend fun deleteUsuario(@Path("id") id: String)

    @Multipart
    @POST("upload/foto")
    suspend fun uploadFoto(
        @Part photo: MultipartBody.Part
    ): FotoUploadResponse
}
