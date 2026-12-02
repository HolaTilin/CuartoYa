package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Caracteristica

data class CaracteristicaDto(
    val id: String?,
    val nombre: String?
) {
    fun toDomain(): Caracteristica = Caracteristica(id.orEmpty(), nombre.orEmpty())
}
