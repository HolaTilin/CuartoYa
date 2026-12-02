package com.example.cuartoya.presentation.screens.conversacion

import com.example.cuartoya.domain.model.Conversacion
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Mensaje
import com.example.cuartoya.domain.model.Usuario

data class ConversacionUiState(
    val idUsuario: String = "",
    val conversacion: Conversacion? = null,
    val contraparte: Usuario? = null,
    val habitacion: Habitacion? = null,
    val mensajes: List<Mensaje> = emptyList(),
    val texto: String = "",
    val enviando: Boolean = false,
    val estaCargando: Boolean = false
)
