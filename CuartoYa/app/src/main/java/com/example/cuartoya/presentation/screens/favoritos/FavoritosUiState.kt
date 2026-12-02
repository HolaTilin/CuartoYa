package com.example.cuartoya.presentation.screens.favoritos

import com.example.cuartoya.domain.model.Favorito

data class FavoritosUiState(
    val favoritos: List<Favorito> = emptyList(),
    val estaCargando: Boolean = false
)
