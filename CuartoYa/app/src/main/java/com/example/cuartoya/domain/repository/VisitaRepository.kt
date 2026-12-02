package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Visita

interface VisitaRepository {
    suspend fun getVisitas(idUsuario: String): Result<List<Visita>>
    suspend fun solicitar(visita: Visita): Result<Visita>
    suspend fun cambiarEstado(id: String, estado: String): Result<Visita>
}
