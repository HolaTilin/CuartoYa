package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.repository.HabitacionRepository
import javax.inject.Inject

class SubirImagenUseCase @Inject constructor(private val repository: HabitacionRepository) {
    suspend operator fun invoke(uri: String): Result<String> = repository.subirImagen(uri)
}
