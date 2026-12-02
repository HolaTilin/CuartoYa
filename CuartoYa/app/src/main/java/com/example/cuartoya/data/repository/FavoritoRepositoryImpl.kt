package com.example.cuartoya.data.repository

import com.example.cuartoya.data.remote.api.FavoritoApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.FavoritoGuardarDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Favorito
import com.example.cuartoya.domain.repository.FavoritoRepository
import javax.inject.Inject

class FavoritoRepositoryImpl @Inject constructor(
    private val api: FavoritoApiService
) : FavoritoRepository {

    override suspend fun getFavoritos(idUsuario: String): Result<List<Favorito>> = llamarApi {
        api.getFavoritos(idUsuario).datos("Error al cargar tus favoritos").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun agregar(idUsuario: String, idHabitacion: String): Result<Favorito> = llamarApi {
        api.agregar(FavoritoGuardarDto(idUsuario, idHabitacion)).datos("No se pudo guardar en favoritos").toDomain()
    }

    override suspend fun quitar(idUsuario: String, idHabitacion: String): Result<Unit> = llamarApi {
        api.quitar(idUsuario, idHabitacion).datos("No se pudo quitar de favoritos")
        Unit
    }
}
