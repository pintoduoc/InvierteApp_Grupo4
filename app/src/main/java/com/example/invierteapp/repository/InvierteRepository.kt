package com.example.invierteapp.repository

import com.example.invierteapp.api.RetrofitClient
import com.example.invierteapp.model.*

class InvierteRepository {

    private val backendApi = RetrofitClient.backendApi
    private val alphaVantageApi = RetrofitClient.alphaVantageApi

    suspend fun registrarUsuario(usuario: UsuarioRegistro): Result<Usuario> {
        return try {
            val response = backendApi.registrarUsuario(usuario)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al registrar usuario: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(correo: String, clave: String): Result<Usuario> {
        return try {
            val response = backendApi.login(LoginRequest(correo, clave))
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Credenciales incorrectas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerUsuario(id: Int): Result<Usuario> {
        return try {
            val response = backendApi.obtenerUsuario(id)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener usuario"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerInversionesUsuario(idUsuario: Int): Result<List<Inversion>> {
        return try {
            val response = backendApi.obtenerInversionesUsuario(idUsuario)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al obtener inversiones"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun crearInversion(inversion: InversionCrear): Result<Inversion> {
        return try {
            val response = backendApi.crearInversion(inversion)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Saldo insuficiente o error al crear inversión"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun obtenerPrecioStock(symbol: String): Result<Double> {
        return try {
            val response = alphaVantageApi.getStockPrice(symbol = symbol)
            if (response.isSuccessful && response.body() != null) {
                val price = response.body()?.globalQuote?.price?.toDoubleOrNull()
                if (price != null) {
                    Result.success(price)
                } else {
                    Result.failure(Exception("No se pudo obtener el precio"))
                }
            } else {
                Result.failure(Exception("Error al obtener precio del stock"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

