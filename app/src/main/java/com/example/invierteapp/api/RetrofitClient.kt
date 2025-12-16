package com.example.invierteapp.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    // URL del backend local de Spring Boot (usar 10.0.2.2 para emulador Android)
    private const val BACKEND_BASE_URL = "http://10.0.2.2:8080/"
    private const val ALPHA_VANTAGE_BASE_URL = "https://www.alphavantage.co/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val backendRetrofit = Retrofit.Builder()
        .baseUrl(BACKEND_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val alphaVantageRetrofit = Retrofit.Builder()
        .baseUrl(ALPHA_VANTAGE_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    val backendApi: BackendApi = backendRetrofit.create(BackendApi::class.java)
    val alphaVantageApi: AlphaVantageApi = alphaVantageRetrofit.create(AlphaVantageApi::class.java)
}

