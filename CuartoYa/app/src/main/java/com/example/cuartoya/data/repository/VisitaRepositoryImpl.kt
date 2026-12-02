package com.example.cuartoya.data.repository

import com.example.cuartoya.data.remote.api.VisitaApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.EstadoDto
import com.example.cuartoya.data.remote.dto.VisitaGuardarDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.domain.repository.VisitaRepository
import javax.inject.Inject

class VisitaRepositoryImpl @Inject constructor(
    private val api: VisitaApiService
) : VisitaRepository {

    override suspend fun getVisitas(idUsuario: String): Result<List<Visita>> = llamarApi {
        api.getVisitas(idUsuario).datos("Error al cargar las visitas").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun solicitar(visita: Visita): Result<Visita> = llamarApi {
        val body = VisitaGuardarDto(visita.idUsuario, visita.idHabitacion, visita.fechaVisita, visita.horaVisita)
        api.solicitar(body).datos("No se pudo solicitar la visita").toDomain()
    }

    override suspend fun cambiarEstado(id: String, estado: String): Result<Visita> = llamarApi {
        api.cambiarEstado(id, EstadoDto(estado)).datos("No se pudo actualizar la visita").toDomain()
    }
}
