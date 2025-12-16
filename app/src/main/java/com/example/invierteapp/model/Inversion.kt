package com.example.invierteapp.model

data class Inversion(
    val idInversion: Int = 0,
    val idUsuario: Int,
    val stockSymbol: String,
    val dineroInvertido: Double
)

data class InversionCrear(
    val idUsuario: Int,
    val stockSymbol: String,
    val dineroInvertido: Double
)

