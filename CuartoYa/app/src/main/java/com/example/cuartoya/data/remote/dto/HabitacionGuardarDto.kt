package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Habitacion
import com.google.gson.annotations.SerializedName

data class HabitacionGuardarDto(
    @SerializedName("id_usuario") val idUsuario: String,
    val titulo: String,
    val descripcion: String,
    val precio: Double,
    val ubicacion: String,
    val estado: String,
    val imagenes: List<String>,
    val caracteristicas: List<String>
)

fun Habitacion.toGuardarDto(idsCaracteristicas: List<String>) = HabitacionGuardarDto(
    idUsuario = idUsuario,
    titulo = titulo.trim(),
    descripcion = descripcion.trim(),
    precio = precio,
    ubicacion = ubicacion,
    estado = estado,
    imagenes = imagenes.map { it.urlImagen },
    caracteristicas = idsCaracteristicas
)
