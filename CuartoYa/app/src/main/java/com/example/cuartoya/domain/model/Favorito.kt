package com.example.cuartoya.domain.model

data class Favorito(
    val id: String,
    val idUsuario: String,
    val idHabitacion: String,
    val fechaAgregado: String,
    val habitacion: Habitacion? = null
)
