package com.example.invierteapp.api

import com.example.invierteapp.model.*
import retrofit2.Response
import retrofit2.http.*

interface BackendApi {

    @POST("usuarios/registro")
    suspend fun registrarUsuario(@Body usuario: UsuarioRegistro): Response<Usuario>

    @POST("usuarios/login")
    suspend fun login(@Body loginRequest: LoginRequest): Response<Usuario>

    @GET("usuarios/{id}")
    suspend fun obtenerUsuario(@Path("id") id: Int): Response<Usuario>

    @GET("inversiones/usuario/{idUsuario}")
    suspend fun obtenerInversionesUsuario(@Path("idUsuario") idUsuario: Int): Response<List<Inversion>>

    @POST("inversiones")
    suspend fun crearInversion(@Body inversion: InversionCrear): Response<Inversion>
}

