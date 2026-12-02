package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Conversacion
import com.example.cuartoya.domain.repository.ConversacionRepository
import javax.inject.Inject

class AbrirConversacionUseCase @Inject constructor(private val repository: ConversacionRepository) {
    suspend operator fun invoke(idUsuario: String, idHabitacion: String): Result<Conversacion> =
        repository.abrir(idUsuario, idHabitacion)
}
