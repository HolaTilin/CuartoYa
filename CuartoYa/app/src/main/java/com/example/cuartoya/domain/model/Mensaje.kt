package com.example.cuartoya.domain.model

data class Mensaje(
    val id: String,
    val idConversacion: String,
    val idUsuario: String,
    val contenido: String,
    val fechaEnvio: String,
    val estado: String = "enviado"
)
