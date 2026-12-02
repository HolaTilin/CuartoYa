package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Favorito
import com.google.gson.annotations.SerializedName

data class FavoritoDto(
    val id: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    @SerializedName("fecha_agregado") val fechaAgregado: String?,
    val habitacion: HabitacionDto?
) {
    fun toDomain(): Favorito = Favorito(
        id = id.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        idHabitacion = idHabitacion.orEmpty(),
        fechaAgregado = fechaAgregado.orEmpty(),
        habitacion = habitacion?.toDomain()
    )
}
