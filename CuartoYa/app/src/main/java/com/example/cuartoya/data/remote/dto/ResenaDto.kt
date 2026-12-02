package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Resena
import com.google.gson.annotations.SerializedName

data class ResenaDto(
    val id: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    val calificacion: Int?,
    val comentario: String?,
    val fecha: String?
) {
    fun toDomain(): Resena = Resena(
        id = id.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        idHabitacion = idHabitacion.orEmpty(),
        calificacion = calificacion ?: 0,
        comentario = comentario.orEmpty(),
        fecha = fecha.orEmpty()
    )
}
