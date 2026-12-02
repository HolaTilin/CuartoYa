package com.example.cuartoya.presentation.screens.filtros

import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.model.Habitacion

data class FiltrosUiState(
    val filtros: Filtros = Filtros(),
    val minimo: String = "",
    val maximo: String = "",
    val caracteristicas: List<Caracteristica> = emptyList(),
    val habitaciones: List<Habitacion> = emptyList(),
    val totalResultados: Int = 0,
    val estaCargando: Boolean = false
)
