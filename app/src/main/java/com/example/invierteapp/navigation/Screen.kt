package com.example.invierteapp.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Register : Screen("register")
    object Login : Screen("login")
    object Inversiones : Screen("inversiones")
}

