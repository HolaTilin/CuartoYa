package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class ResenaGuardarDto(
    @SerializedName("id_usuario") val idUsuario: String,
    @SerializedName("id_habitacion") val idHabitacion: String,
    val calificacion: Int,
    val comentario: String
)
