package com.example.cuartoya.domain.model

data class Resena(
    val id: String,
    val idUsuario: String,
    val idHabitacion: String,
    val calificacion: Int,
    val comentario: String,
    val fecha: String
)
