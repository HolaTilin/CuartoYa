package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Conversacion
import com.example.cuartoya.domain.model.Mensaje

interface ConversacionRepository {
    suspend fun getConversaciones(idUsuario: String): Result<List<Conversacion>>
    suspend fun abrir(idUsuario: String, idHabitacion: String): Result<Conversacion>
    suspend fun getMensajes(idConversacion: String): Result<List<Mensaje>>
    suspend fun enviar(idConversacion: String, idUsuario: String, contenido: String): Result<Mensaje>
    suspend fun marcarLeido(idConversacion: String, idUsuario: String): Result<Unit>
}
