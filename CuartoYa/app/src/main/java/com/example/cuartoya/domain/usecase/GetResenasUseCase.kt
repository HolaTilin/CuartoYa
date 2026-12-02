package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Resena
import com.example.cuartoya.domain.repository.ResenaRepository
import javax.inject.Inject

class GetResenasUseCase @Inject constructor(private val repository: ResenaRepository) {
    suspend operator fun invoke(idHabitacion: String): Result<List<Resena>> = repository.getResenas(idHabitacion)
}
