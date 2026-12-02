package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class FavoritoGuardarDto(
    @SerializedName("id_usuario") val idUsuario: String,
    @SerializedName("id_habitacion") val idHabitacion: String
)
