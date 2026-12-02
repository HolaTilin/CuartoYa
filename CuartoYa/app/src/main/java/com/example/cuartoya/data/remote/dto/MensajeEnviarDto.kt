package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MensajeEnviarDto(
    @SerializedName("id_usuario") val idUsuario: String,
    val contenido: String
)
