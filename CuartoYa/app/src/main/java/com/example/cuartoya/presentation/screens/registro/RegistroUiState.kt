package com.example.cuartoya.presentation.screens.registro

import com.example.cuartoya.domain.model.TipoUsuario

data class RegistroUiState(
    val nombre: String = "",
    val apellidos: String = "",
    val correo: String = "",
    val telefono: String = "",
    val carrera: String = "",
    val tipoUsuario: String = TipoUsuario.ESTUDIANTE,
    val password: String = "",
    val confirmar: String = "",
    val estaCargando: Boolean = false
) {
    val coinciden: Boolean get() = password == confirmar
    val valido: Boolean
        get() = nombre.isNotBlank() && apellidos.isNotBlank() && correo.isNotBlank() &&
            password.length >= 8 && coinciden && !estaCargando
}
