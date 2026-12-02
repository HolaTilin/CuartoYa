package com.example.cuartoya.data.repository

import com.example.cuartoya.data.remote.api.ConversacionApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.ConversacionAbrirDto
import com.example.cuartoya.data.remote.dto.LeidoDto
import com.example.cuartoya.data.remote.dto.MensajeEnviarDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Conversacion
import com.example.cuartoya.domain.model.Mensaje
import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class ConversacionRepositoryImpl @Inject constructor(
    private val api: ConversacionApiService
) : ConversacionRepository {

    override suspend fun getConversaciones(idUsuario: String): Result<List<Conversacion>> = llamarApi {
        api.getConversaciones(idUsuario).datos("Error al cargar tus mensajes").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun abrir(idUsuario: String, idHabitacion: String): Result<Conversacion> = llamarApi {
        api.abrir(ConversacionAbrirDto(idUsuario, idHabitacion)).datos("No se pudo abrir la conversación").toDomain()
    }

    override suspend fun getMensajes(idConversacion: String): Result<List<Mensaje>> = llamarApi {
        api.getMensajes(idConversacion).datos("Error al cargar los mensajes").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun enviar(idConversacion: String, idUsuario: String, contenido: String): Result<Mensaje> = llamarApi {
        api.enviar(idConversacion, MensajeEnviarDto(idUsuario, contenido)).datos("No se pudo enviar el mensaje").toDomain()
    }

    override suspend fun marcarLeido(idConversacion: String, idUsuario: String): Result<Unit> = llamarApi {
        api.marcarLeido(idConversacion, LeidoDto(idUsuario)).datos("No se pudo actualizar la conversación")
        Unit
    }
}
