package com.example.cuartoya.presentation.screens.inicio

import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.model.Habitacion

data class InicioUiState(
    val listaHabitaciones: List<Habitacion> = emptyList(),
    val resultados: List<Habitacion> = emptyList(),
    val favoritos: Set<String> = emptySet(),
    val filtros: Filtros = Filtros(),
    val nombreUsuario: String = "",
    val estaCargando: Boolean = false
) {
    val caracteristicasRapidas: List<Caracteristica>
        get() = listaHabitaciones.flatMap { it.caracteristicas }.groupingBy { it }.eachCount()
            .entries.sortedByDescending { it.value }.take(4).map { it.key }
}
