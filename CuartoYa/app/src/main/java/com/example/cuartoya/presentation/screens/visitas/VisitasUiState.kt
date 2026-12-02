package com.example.cuartoya.presentation.screens.visitas

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Visita

data class VisitasUiState(
    val idUsuario: String = "",
    val visitas: List<Visita> = emptyList(),
    val habitaciones: Map<String, Habitacion> = emptyMap(),
    val estaCargando: Boolean = false
) {
    val solicitadas: List<Visita> get() = visitas.filter { it.idUsuario == idUsuario }
    val recibidas: List<Visita> get() = visitas.filter { it.idUsuario != idUsuario }
}
