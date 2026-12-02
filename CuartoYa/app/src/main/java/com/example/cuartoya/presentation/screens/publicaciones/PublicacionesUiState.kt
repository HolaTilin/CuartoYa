package com.example.cuartoya.presentation.screens.publicaciones

import com.example.cuartoya.domain.model.Habitacion

data class PublicacionesUiState(
    val habitaciones: List<Habitacion> = emptyList(),
    val porEliminar: Habitacion? = null,
    val estaCargando: Boolean = false
)
