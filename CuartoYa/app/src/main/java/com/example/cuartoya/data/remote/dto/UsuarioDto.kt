package com.example.cuartoya.data.remote.dto

import com.example.cuartoya.domain.model.Usuario
import com.google.gson.annotations.SerializedName

data class UsuarioDto(
    val id: String?,
    val nombre: String?,
    val apellidos: String?,
    val correo: String?,
    val telefono: String?,
    @SerializedName("tipo_usuario") val tipoUsuario: String?,
    val carrera: String?,
    val biografia: String?,
    @SerializedName("foto_perfil") val fotoPerfil: String?,
    val verificado: Boolean?,
    val estado: String?,
    @SerializedName("fecha_registro") val fechaRegistro: String?,
    val token: String? = null
) {
    fun toDomain(): Usuario = Usuario(
        id = id.orEmpty(),
        nombre = nombre.orEmpty(),
        apellidos = apellidos.orEmpty(),
        correo = correo.orEmpty(),
        telefono = telefono.orEmpty(),
        tipoUsuario = tipoUsuario ?: "estudiante",
        carrera = carrera.orEmpty(),
        biografia = biografia.orEmpty(),
        fotoPerfil = fotoPerfil.orEmpty(),
        verificado = verificado ?: false,
        estado = estado ?: "activo",
        fechaRegistro = fechaRegistro.orEmpty()
    )
}
