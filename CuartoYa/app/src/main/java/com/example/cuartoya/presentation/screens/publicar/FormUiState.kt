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

    val avisoValidacion: String?
        get() {
            val precioValido = (precio.toDoubleOrNull() ?: 0.0) > 0
            return when {
                titulo.trim().length < 4 -> "Escribe un título de al menos 4 caracteres."
                descripcion.trim().length < 10 -> "Escribe una descripción de al menos 10 caracteres."
                !precioValido -> "Ingresa un precio mensual mayor que S/ 0."
                direccion.isBlank() -> "Escribe la dirección del cuarto."
                coordenadas == null -> "Marca una ubicación en Perú y pulsa Guardar punto."
                subiendoFotos > 0 -> "Espera a que terminen de subir las fotos."
                else -> null
            }
        }

    val valido: Boolean get() = !guardando && avisoValidacion == null
}
