package com.example.cuartoya.presentation.screens.mensajes

import com.example.cuartoya.domain.model.Conversacion

data class MensajesUiState(
    val conversaciones: List<Conversacion> = emptyList(),
    val consulta: String = "",
    val soloNoLeidos: Boolean = false,
    val estaCargando: Boolean = false
) {
    val visibles: List<Conversacion>
        get() = conversaciones.filter { chat ->
            "${chat.tituloHabitacion} ${chat.ultimoMensaje?.contenido.orEmpty()}".contains(consulta.trim(), ignoreCase = true) &&
                (!soloNoLeidos || chat.noLeidos > 0)
        }
    val totalNoLeidos: Int get() = conversaciones.sumOf { it.noLeidos }
}
