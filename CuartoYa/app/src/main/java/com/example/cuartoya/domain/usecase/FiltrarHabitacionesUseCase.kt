package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Orden
import java.text.Normalizer
import java.util.Locale
import javax.inject.Inject

class FiltrarHabitacionesUseCase @Inject constructor() {
    operator fun invoke(habitaciones: List<Habitacion>, filtros: Filtros): List<Habitacion> {
        val palabras = normalizar(filtros.consulta).split(' ').filter(String::isNotBlank)
        val resultado = habitaciones.filter { habitacion ->
            val texto = normalizar("${habitacion.titulo} ${habitacion.descripcion} ${habitacion.direccion} ${habitacion.precio.toInt()}")
            palabras.all { it in texto } &&
                (filtros.minimo == null || habitacion.precio >= filtros.minimo) &&
                (filtros.maximo == null || habitacion.precio <= filtros.maximo) &&
                habitacion.caracteristicas.map { it.id }.containsAll(filtros.caracteristicas)
        }
        return when (filtros.orden) {
            Orden.RECIENTES -> resultado.sortedByDescending { it.fechaPublicacion }
            Orden.PRECIO -> resultado.sortedBy { it.precio }
            Orden.CALIFICACION -> resultado.sortedByDescending { it.calificacionPromedio ?: 0.0 }
        }
    }

    private fun normalizar(texto: String): String = Normalizer
        .normalize(texto.lowercase(Locale.ROOT), Normalizer.Form.NFD)
        .replace(Regex("\\p{M}+"), "")
}
