package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class EliminarHabitacionUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(id: String): Result<Unit> = repository.eliminar(id)
}
