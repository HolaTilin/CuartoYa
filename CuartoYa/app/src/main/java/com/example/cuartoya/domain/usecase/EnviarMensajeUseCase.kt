package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Mensaje
import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class EnviarMensajeUseCase @Inject constructor(private val repository: ConversacionRepository) {
    suspend operator fun invoke(idConversacion: String, idUsuario: String, contenido: String): Result<Mensaje> {
        val texto = contenido.trim()
        if (texto.isEmpty()) return Result.failure(Exception("Escribe un mensaje"))
        return repository.enviar(idConversacion, idUsuario, texto)
    }
}
