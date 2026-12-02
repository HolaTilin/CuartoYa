package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Mensaje
import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class GetMensajesUseCase @Inject constructor(private val repository: ConversacionRepository) {
    suspend operator fun invoke(idConversacion: String): Result<List<Mensaje>> = repository.getMensajes(idConversacion)
}
