package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class GetCaracteristicasUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(): Result<List<Caracteristica>> = repository.getCaracteristicas()
}
