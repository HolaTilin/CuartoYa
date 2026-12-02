package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.domain.repository.VisitaRepository
import javax.inject.Inject

class GetVisitasUseCase @Inject constructor(private val repository: VisitaRepository) {
    suspend operator fun invoke(idUsuario: String): Result<List<Visita>> = repository.getVisitas(idUsuario)
}
