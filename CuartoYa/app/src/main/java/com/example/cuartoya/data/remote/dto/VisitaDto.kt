package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Visita
import com.google.gson.annotations.SerializedName

data class VisitaDto(
    val id: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    @SerializedName("fecha_visita") val fechaVisita: String?,
    @SerializedName("hora_visita") val horaVisita: String?,
    val estado: String?
) {
    fun toDomain(): Visita = Visita(
        id = id.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        idHabitacion = idHabitacion.orEmpty(),
        fechaVisita = fechaVisita.orEmpty(),
        horaVisita = horaVisita.orEmpty(),
        estado = estado ?: "pendiente"
    )
}
