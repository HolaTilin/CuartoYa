package com.example.cuartoya.presentation.screens.login

data class LoginUiState(
    val correo: String = "",
    val password: String = "",
    val estaCargando: Boolean = false
)
