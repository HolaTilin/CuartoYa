package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class RegistrarUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(usuario: Usuario, password: String): Result<Usuario> =
        repository.registrar(usuario, password)
}
