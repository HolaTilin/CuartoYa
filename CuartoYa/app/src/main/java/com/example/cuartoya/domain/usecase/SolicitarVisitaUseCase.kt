package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.domain.repository.VisitaRepository
import javax.inject.Inject

class SolicitarVisitaUseCase @Inject constructor(private val repository: VisitaRepository) {
    suspend operator fun invoke(visita: Visita): Result<Visita> = repository.solicitar(visita)
}
