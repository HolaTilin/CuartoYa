package com.example.cuartoya.data.remote.dto

import com.google.gson.annotations.SerializedName

data class UsuarioActualizarDto(
    val nombre: String,
    val apellidos: String,
    val telefono: String,
    val carrera: String,
    val biografia: String,
    @SerializedName("foto_perfil") val fotoPerfil: String
)
