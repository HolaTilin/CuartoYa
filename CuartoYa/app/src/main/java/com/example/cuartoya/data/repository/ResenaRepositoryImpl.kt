package com.example.cuartoya.data.repository

import com.example.cuartoya.data.remote.api.ResenaApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.ResenaGuardarDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Resena
import com.example.cuartoya.domain.repository.ResenaRepository
import javax.inject.Inject

class ResenaRepositoryImpl @Inject constructor(
    private val api: ResenaApiService
) : ResenaRepository {

    override suspend fun getResenas(idHabitacion: String): Result<List<Resena>> = llamarApi {
        api.getResenas(idHabitacion).datos("Error al cargar las reseñas").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun crear(resena: Resena): Result<Resena> = llamarApi {
        val body = ResenaGuardarDto(resena.idUsuario, resena.idHabitacion, resena.calificacion, resena.comentario.trim())
        api.crear(body).datos("No se pudo publicar la reseña").toDomain()
    }
}
