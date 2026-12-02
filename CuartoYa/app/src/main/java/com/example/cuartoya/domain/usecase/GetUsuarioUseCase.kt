package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class GetUsuarioUseCase @Inject constructor(private val repository: UsuarioRepository) {
    suspend operator fun invoke(id: String): Result<Usuario> = repository.getUsuario(id)
}
