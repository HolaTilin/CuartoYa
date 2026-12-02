package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class RegistroDto(
    val nombre: String,
    val apellidos: String,
    val correo: String,
    val password: String,
    val telefono: String,
    @SerializedName("tipo_usuario") val tipoUsuario: String,
    val carrera: String
)
