package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class VisitaGuardarDto(
    @SerializedName("id_usuario") val idUsuario: String,
    @SerializedName("id_habitacion") val idHabitacion: String,
    @SerializedName("fecha_visita") val fechaVisita: String,
    @SerializedName("hora_visita") val horaVisita: String
)
