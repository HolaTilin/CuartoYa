package com.example.cuartoya.presentation.screens.mapa

import com.example.cuartoya.domain.model.Habitacion

data class MapaUiState(
    val habitaciones: List<Habitacion> = emptyList(),
    val favoritos: Set<String> = emptySet(),
    val seleccionada: String? = null,
    val estaCargando: Boolean = false
) {
    val actual: Habitacion? get() = habitaciones.firstOrNull { it.id == seleccionada } ?: habitaciones.firstOrNull()
}
