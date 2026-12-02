package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.domain.repository.VisitaRepository
import javax.inject.Inject

class CambiarEstadoVisitaUseCase @Inject constructor(private val repository: VisitaRepository) {
    suspend operator fun invoke(id: String, estado: String): Result<Visita> = repository.cambiarEstado(id, estado)
}
