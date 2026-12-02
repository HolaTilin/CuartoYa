package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Habitacion
import com.google.gson.annotations.SerializedName

data class HabitacionDto(
    val id: String?,
    @SerializedName("id_usuario") val idUsuario: String?,
    val titulo: String?,
    val descripcion: String?,
    val precio: Double?,
    val ubicacion: String?,
    val estado: String?,
    @SerializedName("fecha_publicacion") val fechaPublicacion: String?,
    val imagenes: List<ImagenHabitacionDto>?,
    val caracteristicas: List<CaracteristicaDto>?,
    @SerializedName("calificacion_promedio") val calificacionPromedio: Double?,
    @SerializedName("total_resenas") val totalResenas: Int?
) {
    fun toDomain(): Habitacion = Habitacion(
        id = id.orEmpty(),
        idUsuario = idUsuario.orEmpty(),
        titulo = titulo.orEmpty(),
        descripcion = descripcion.orEmpty(),
        precio = precio ?: 0.0,
        ubicacion = ubicacion.orEmpty(),
        estado = estado ?: "disponible",
        fechaPublicacion = fechaPublicacion.orEmpty(),
        imagenes = imagenes.orEmpty().map { it.toDomain() },
        caracteristicas = caracteristicas.orEmpty().map { it.toDomain() },
        calificacionPromedio = calificacionPromedio,
        totalResenas = totalResenas ?: 0
    )
}
