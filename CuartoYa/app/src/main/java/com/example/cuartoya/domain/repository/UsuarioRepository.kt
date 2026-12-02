package com.example.cuartoya.domain.repository

import com.example.cuartoya.domain.model.Usuario

interface UsuarioRepository {
    suspend fun iniciarSesion(correo: String, password: String): Result<Usuario>
    suspend fun registrar(usuario: Usuario, password: String): Result<Usuario>
    suspend fun getUsuario(id: String): Result<Usuario>
    suspend fun actualizar(usuario: Usuario): Result<Usuario>
    fun getUsuarioActual(): Usuario?
    fun cerrarSesion()
}
