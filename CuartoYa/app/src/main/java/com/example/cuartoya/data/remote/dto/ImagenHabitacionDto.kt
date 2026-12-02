package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.ImagenHabitacion
import com.google.gson.annotations.SerializedName

data class ImagenHabitacionDto(
    val id: String?,
    @SerializedName("id_habitacion") val idHabitacion: String?,
    @SerializedName("url_imagen") val urlImagen: String?
) {
    fun toDomain(): ImagenHabitacion = ImagenHabitacion(id.orEmpty(), idHabitacion.orEmpty(), urlImagen.orEmpty())
}
