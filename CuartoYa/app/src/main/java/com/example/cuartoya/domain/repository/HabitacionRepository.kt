package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.model.Habitacion

interface HabitacionRepository {
    suspend fun getHabitaciones(estado: String? = null): Result<List<Habitacion>>
    suspend fun getHabitacionesPorUsuario(idUsuario: String): Result<List<Habitacion>>
    suspend fun getHabitacion(id: String): Result<Habitacion>
    suspend fun insertar(habitacion: Habitacion, idsCaracteristicas: List<String>): Result<Habitacion>
    suspend fun actualizar(habitacion: Habitacion, idsCaracteristicas: List<String>): Result<Habitacion>
    suspend fun cambiarEstado(id: String, estado: String): Result<Habitacion>
    suspend fun eliminar(id: String): Result<Unit>
    suspend fun getCaracteristicas(): Result<List<Caracteristica>>
    suspend fun subirImagen(uri: String): Result<String>
}
