package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.HabitacionCaracteristica
import com.google.gson.annotations.SerializedName

data class HabitacionCaracteristicaDto(
    val id: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    @SerializedName("id_caracteristica") val idCaracteristica: String?
) {
    fun toDomain(): HabitacionCaracteristica =
        HabitacionCaracteristica(id.orEmpty(), idHabitacion.orEmpty(), idCaracteristica.orEmpty())
}
