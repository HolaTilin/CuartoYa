package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class GetHabitacionesUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(): Result<List<Habitacion>> = repository.getHabitaciones(EstadoHabitacion.DISPONIBLE)
}
