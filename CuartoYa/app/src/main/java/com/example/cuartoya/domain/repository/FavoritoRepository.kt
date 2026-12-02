package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Favorito

interface FavoritoRepository {
    suspend fun getFavoritos(idUsuario: String): Result<List<Favorito>>
    suspend fun agregar(idUsuario: String, idHabitacion: String): Result<Favorito>
    suspend fun quitar(idUsuario: String, idHabitacion: String): Result<Unit>
}
