package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class MarcarLeidoUseCase @Inject constructor(private val repository: ConversacionRepository) {
    suspend operator fun invoke(idConversacion: String, idUsuario: String): Result<Unit> =
        repository.marcarLeido(idConversacion, idUsuario)
}
