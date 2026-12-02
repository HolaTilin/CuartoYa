package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class GetMisHabitacionesUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(idUsuario: String): Result<List<Habitacion>> =
        repository.getHabitacionesPorUsuario(idUsuario).map { lista -> lista.sortedByDescending { it.fechaPublicacion } }
}
