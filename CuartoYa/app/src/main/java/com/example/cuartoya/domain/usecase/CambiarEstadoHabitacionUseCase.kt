package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class CambiarEstadoHabitacionUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(id: String, estado: String): Result<Habitacion> = repository.cambiarEstado(id, estado)
}
