package com.example.cuartoya.presentation.screens.publicar

import com.example.cuartoya.domain.model.Caracteristica
import com.example.cuartoya.domain.model.Coordenadas
import com.example.cuartoya.domain.model.EstadoHabitacion

data class FormUiState(
    val id: String? = null,
    val titulo: String = "",
    val descripcion: String = "",
    val precio: String = "",
    val direccion: String = "",
    val coordenadas: Coordenadas? = null,
    val estado: String = EstadoHabitacion.DISPONIBLE,
    val imagenes: List<String> = emptyList(),
    val caracteristicas: List<Caracteristica> = emptyList(),
    val seleccionadas: Set<String> = emptySet(),
    val fechaPublicacion: String = "",
    val estaCargando: Boolean = false,
    val guardando: Boolean = false,
    val subiendoFotos: Int = 0,
    val mostrarMapa: Boolean = false
) {
    val estaEditando: Boolean get() = id != null
    val valido: Boolean
        get() = titulo.trim().length >= 4 && descripcion.trim().length >= 10 &&
            (precio.toDoubleOrNull() ?: 0.0) > 0 && direccion.isNotBlank() && coordenadas != null && !guardando && subiendoFotos == 0
}
