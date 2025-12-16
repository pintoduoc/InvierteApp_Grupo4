package com.example.invierteapp.model

import com.google.gson.annotations.SerializedName

data class AlphaVantageResponse(
    @SerializedName("Global Quote")
    val globalQuote: GlobalQuote?
)

data class GlobalQuote(
    @SerializedName("05. price")
    val price: String?
)

