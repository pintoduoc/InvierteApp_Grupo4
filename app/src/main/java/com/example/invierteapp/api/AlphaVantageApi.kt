package com.example.invierteapp.api

import com.example.invierteapp.model.AlphaVantageResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface AlphaVantageApi {

    @GET("query")
    suspend fun getStockPrice(
        @Query("function") function: String = "GLOBAL_QUOTE",
        @Query("symbol") symbol: String,
        @Query("apikey") apiKey: String = "ISN7DXPTCADYUXC7"
    ): Response<AlphaVantageResponse>
}

