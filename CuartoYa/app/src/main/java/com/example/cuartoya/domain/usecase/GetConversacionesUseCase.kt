package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Conversacion
import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class GetConversacionesUseCase @Inject constructor(private val repository: ConversacionRepository) {
    suspend operator fun invoke(idUsuario: String): Result<List<Conversacion>> = repository.getConversaciones(idUsuario)
}
