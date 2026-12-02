package com.example.cuartoya.presentation.screens.detalle

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Resena
import com.example.cuartoya.domain.model.Usuario

data class DetalleUiState(
    val habitacion: Habitacion? = null,
    val propietario: Usuario? = null,
    val resenas: List<Resena> = emptyList(),
    val autoresResenas: Map<String, Usuario> = emptyMap(),
    val esFavorito: Boolean = false,
    val esPropia: Boolean = false,
    val yaResenada: Boolean = false,
    val estaCargando: Boolean = false,
    val procesando: Boolean = false,
    val mostrarResena: Boolean = false
)
