package com.example.cuartoya.domain.model

data class Usuario(
    val id: String,
    val nombre: String,
    val apellidos: String,
    val correo: String,
    val telefono: String = "",
    val tipoUsuario: String = TipoUsuario.ESTUDIANTE,
    val carrera: String = "",
    val biografia: String = "",
    val fotoPerfil: String = "",
    val verificado: Boolean = false,
    val estado: String = "activo",
    val fechaRegistro: String = ""
) {
    val nombreCompleto: String get() = "$nombre $apellidos".trim()
    val puedePublicar: Boolean get() = tipoUsuario == TipoUsuario.ARRENDADOR
}

object TipoUsuario {
    const val ESTUDIANTE = "estudiante"
    const val ARRENDADOR = "arrendador"
    val todos = listOf(ESTUDIANTE, ARRENDADOR)
    fun titulo(tipo: String): String = if (tipo == ARRENDADOR) "Arrendador" else "Estudiante"
}
