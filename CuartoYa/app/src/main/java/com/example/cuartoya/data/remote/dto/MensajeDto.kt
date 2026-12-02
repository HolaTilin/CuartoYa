package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Mensaje
import com.google.gson.annotations.SerializedName

data class MensajeDto(
    val id: String?,
    @SerializedName("id_conversacion") val idConversacion: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    val contenido: String?,
    @SerializedName("fecha_envio") val fechaEnvio: String?,
    val estado: String?
) {
    fun toDomain(): Mensaje = Mensaje(
        id = id.orEmpty(),
        idConversacion = idConversacion.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        contenido = contenido.orEmpty(),
        fechaEnvio = fechaEnvio.orEmpty(),
        estado = estado ?: "enviado"
    )
}
