package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class GuardarHabitacionUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(habitacion: Habitacion, idsCaracteristicas: List<String>): Result<Habitacion> {
        if (habitacion.titulo.trim().length < 4) return Result.failure(Exception("Escribe un título de al menos 4 caracteres"))
        if (habitacion.descripcion.trim().length < 10) return Result.failure(Exception("Describe el espacio con al menos 10 caracteres"))
        if (habitacion.precio <= 0) return Result.failure(Exception("Escribe un precio válido"))
        if (habitacion.direccion.isBlank()) return Result.failure(Exception("Escribe la dirección"))
        return if (habitacion.id.isBlank()) repository.insertar(habitacion, idsCaracteristicas)
        else repository.actualizar(habitacion, idsCaracteristicas)
    }
}
