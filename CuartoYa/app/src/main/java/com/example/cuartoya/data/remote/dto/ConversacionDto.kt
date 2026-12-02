package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Conversacion
import com.google.gson.annotations.SerializedName

data class ConversacionDto(
    val id: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    @SerializedName("fecha_creacion") val fechaCreacion: String?,
    @SerializedName("titulo_habitacion") val tituloHabitacion: String?,
    @SerializedName("id_propietario") val idPropietario: String?,
    @SerializedName("ultimo_mensaje") val ultimoMensaje: MensajeDto?,
    @SerializedName("no_leidos") val noLeidos: Int?
) {
    fun toDomain(): Conversacion = Conversacion(
        id = id.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        idHabitacion = idHabitacion.orEmpty(),
        fechaCreacion = fechaCreacion.orEmpty(),
        tituloHabitacion = tituloHabitacion.orEmpty(),
        idPropietario = idPropietario.orEmpty(),
        ultimoMensaje = ultimoMensaje?.toDomain(),
        noLeidos = noLeidos ?: 0
    )
}
