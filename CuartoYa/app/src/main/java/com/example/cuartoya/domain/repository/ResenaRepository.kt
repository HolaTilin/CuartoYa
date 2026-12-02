package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Resena

interface ResenaRepository {
    suspend fun getResenas(idHabitacion: String): Result<List<Resena>>
    suspend fun crear(resena: Resena): Result<Resena>
}
