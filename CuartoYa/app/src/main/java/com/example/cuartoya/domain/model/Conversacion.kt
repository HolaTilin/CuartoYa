package com.example.cuartoya.domain.model

data class Conversacion(
    val id: String,
    val idUsuario: String,
    val idHabitacion: String,
    val fechaCreacion: String,
    val tituloHabitacion: String = "",
    val idPropietario: String = "",
    val ultimoMensaje: Mensaje? = null,
    val noLeidos: Int = 0
) {
    fun contraparte(usuarioId: String): String = if (usuarioId == idUsuario) idPropietario else idUsuario
}
