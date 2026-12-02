package com.example.cuartoya.domain.model

enum class Orden(val titulo: String) {
    RECIENTES("Más recientes"),
    PRECIO("Menor precio"),
    CALIFICACION("Mejor calificadas")
}

data class Filtros(
    val consulta: String = "",
    val minimo: Int? = null,
    val maximo: Int? = null,
    val caracteristicas: Set<String> = emptySet(),
    val orden: Orden = Orden.RECIENTES
) {
    val activos: Int get() = (if (minimo != null || maximo != null) 1 else 0) + caracteristicas.size
}
