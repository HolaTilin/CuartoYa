package com.example.cuartoya.data.repository

import com.example.cuartoya.data.local.ImagenProcesador
import com.example.cuartoya.data.remote.api.CaracteristicaApiService
import com.example.cuartoya.data.remote.api.HabitacionApiService
import com.example.cuartoya.data.remote.api.ImagenApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.EstadoDto
import com.example.cuartoya.data.remote.dto.ImagenSubirDto
import com.example.cuartoya.data.remote.dto.toGuardarDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.repository.HabitacionRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

class HabitacionRepositoryImpl @Inject constructor(
    private val api: HabitacionApiService,
    private val apiCaracteristica: CaracteristicaApiService,
    private val apiImagen: ImagenApiService,
    private val imagenProcesador: ImagenProcesador
) : HabitacionRepository {

    override suspend fun getHabitaciones(estado: String?): Result<List<Habitacion>> = llamarApi {
        api.getHabitaciones(estado = estado).datos("Error al cargar las habitaciones").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun getHabitacionesPorUsuario(idUsuario: String): Result<List<Habitacion>> = llamarApi {
        api.getHabitaciones(idUsuario = idUsuario).datos("Error al cargar tus publicaciones").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun getHabitacion(id: String): Result<Habitacion> = llamarApi {
        api.getHabitacion(id).datos("Habitación no encontrada").toDomain()
    }

    override suspend fun insertar(habitacion: Habitacion, idsCaracteristicas: List<String>): Result<Habitacion> = llamarApi {
        api.insertar(habitacion.toGuardarDto(idsCaracteristicas)).datos("No se pudo publicar la habitación").toDomain()
    }

    override suspend fun actualizar(habitacion: Habitacion, idsCaracteristicas: List<String>): Result<Habitacion> = llamarApi {
        api.actualizar(habitacion.id, habitacion.toGuardarDto(idsCaracteristicas))
            .datos("No se pudo actualizar la habitación").toDomain()
    }

    override suspend fun cambiarEstado(id: String, estado: String): Result<Habitacion> = llamarApi {
        api.cambiarEstado(id, EstadoDto(estado)).datos("No se pudo cambiar el estado").toDomain()
    }

    override suspend fun eliminar(id: String): Result<Unit> = llamarApi {
        api.eliminar(id).datos("No se pudo eliminar la habitación")
        Unit
    }

    override suspend fun getCaracteristicas(): Result<List<Caracteristica>> = llamarApi {
        apiCaracteristica.getCaracteristicas().datos("Error al cargar las características").items.orEmpty().map { it.toDomain() }
    }

    override suspend fun subirImagen(uri: String): Result<String> = llamarApi {
        val base64 = withContext(Dispatchers.IO) { imagenProcesador.aBase64(uri) }
        apiImagen.subir(ImagenSubirDto(base64)).datos("No se pudo subir la imagen").urlImagen
            ?: throw Exception("No se pudo subir la imagen")
    }
}
