package com.example.cuartoya.presentation.screens.perfil

import com.example.cuartoya.domain.model.Usuario

data class PerfilUiState(
    val usuario: Usuario? = null,
    val totalFavoritos: Int = 0,
    val totalPublicaciones: Int = 0,
    val totalVisitas: Int = 0,
    val subiendoFoto: Boolean = false,
    val mostrarSalir: Boolean = false
)
