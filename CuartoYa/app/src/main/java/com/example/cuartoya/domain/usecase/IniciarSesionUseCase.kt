package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class IniciarSesionUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(correo: String, password: String): Result<Usuario> =
        repository.iniciarSesion(correo, password)
}
