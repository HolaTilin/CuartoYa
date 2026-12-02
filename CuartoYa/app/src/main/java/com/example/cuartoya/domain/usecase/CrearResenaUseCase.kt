package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Resena
import com.example.cuartoya.domain.repository.ResenaRepository
import javax.inject.Inject

class CrearResenaUseCase @Inject constructor(private val repository: ResenaRepository) {
    suspend operator fun invoke(resena: Resena): Result<Resena> {
        if (resena.calificacion !in 1..5) return Result.failure(Exception("Elige una calificación de 1 a 5"))
        return repository.crear(resena)
    }
}
