package com.example.invierteapp.model

data class Usuario(
    val idUsuario: Int = 0,
    val correo: String,
    val nombre: String,
    val clave: String,
    val saldoDisponible: Double
)

data class UsuarioRegistro(
    val correo: String,
    val nombre: String,
    val clave: String,
    val saldoDisponible: Double
)

data class LoginRequest(
    val correo: String,
    val clave: String
)

