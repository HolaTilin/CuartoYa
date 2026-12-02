package com.example.cuartoya.domain.model

data class Visita(
    val id: String,
    val idUsuario: String,
    val idHabitacion: String,
    val fechaVisita: String,
    val horaVisita: String,
    val estado: String = EstadoVisita.PENDIENTE
)

object EstadoVisita {
    const val PENDIENTE = "pendiente"
    const val CONFIRMADA = "confirmada"
    const val CANCELADA = "cancelada"
    fun titulo(estado: String): String = when (estado) {
        CONFIRMADA -> "Confirmada"
        CANCELADA -> "Cancelada"
        else -> "Pendiente"
    }
}
