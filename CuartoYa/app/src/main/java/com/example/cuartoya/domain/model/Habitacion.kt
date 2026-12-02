package com.example.cuartoya.domain.model

data class Habitacion(
    val id: String,
    val idUsuario: String,
    val titulo: String,
    val descripcion: String,
    val precio: Double,
    val ubicacion: String,
    val estado: String = EstadoHabitacion.DISPONIBLE,
    val fechaPublicacion: String = "",
    val imagenes: List<ImagenHabitacion> = emptyList(),
    val caracteristicas: List<Caracteristica> = emptyList(),
    val calificacionPromedio: Double? = null,
    val totalResenas: Int = 0
) {
    val disponible: Boolean get() = estado == EstadoHabitacion.DISPONIBLE
    val direccion: String get() = Ubicacion.direccion(ubicacion)
    val coordenadas: Coordenadas? get() = Ubicacion.coordenadas(ubicacion)
    val fotoPrincipal: String? get() = imagenes.firstOrNull()?.urlImagen
}

object EstadoHabitacion {
    const val DISPONIBLE = "disponible"
    const val PAUSADA = "pausada"
    const val OCUPADA = "ocupada"
    fun titulo(estado: String): String = when (estado) {
        DISPONIBLE -> "Disponible"
        OCUPADA -> "Ocupada"
        else -> "En pausa"
    }
}
