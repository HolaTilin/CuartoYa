package com.example.cuartoya.domain.model

data class Coordenadas(val latitud: Double, val longitud: Double)

object Ubicacion {
    val CAMPUS = Coordenadas(-12.0565, -77.0827)

    fun direccion(ubicacion: String): String = ubicacion.substringBefore("|").trim()

    fun coordenadas(ubicacion: String): Coordenadas? {
        val partes = ubicacion.substringAfter("|", "").split(",")
        if (partes.size != 2) return null
        val latitud = partes[0].trim().toDoubleOrNull() ?: return null
        val longitud = partes[1].trim().toDoubleOrNull() ?: return null
        if (latitud !in -90.0..90.0 || longitud !in -180.0..180.0) return null
        return Coordenadas(latitud, longitud)
    }

    fun armar(direccion: String, coordenadas: Coordenadas?): String =
        if (coordenadas == null) direccion.trim()
        else "${direccion.trim()}|${"%.6f".format(java.util.Locale.US, coordenadas.latitud)},${"%.6f".format(java.util.Locale.US, coordenadas.longitud)}"
}
