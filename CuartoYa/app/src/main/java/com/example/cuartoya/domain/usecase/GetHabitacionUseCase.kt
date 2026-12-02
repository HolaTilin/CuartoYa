package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class GetHabitacionUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(id: String): Result<Habitacion> = repository.getHabitacion(id)
}
