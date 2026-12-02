package com.example.cuartoya.presentation.screens.editarperfil

import com.example.cuartoya.domain.model.TipoUsuario

data class EditarPerfilUiState(
    val nombre: String = "",
    val apellidos: String = "",
    val telefono: String = "",
    val carrera: String = "",
    val biografia: String = "",
    val tipoUsuario: String = TipoUsuario.ESTUDIANTE,
    val correo: String = "",
    val guardando: Boolean = false
) {
    val valido: Boolean get() = nombre.isNotBlank() && apellidos.isNotBlank() && !guardando
}
