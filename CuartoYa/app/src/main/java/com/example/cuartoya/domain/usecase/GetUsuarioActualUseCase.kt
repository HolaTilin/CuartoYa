package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class GetUsuarioActualUseCase @Inject constructor(private val repository: UsuarioRepository) {
    operator fun invoke(): Usuario? = repository.getUsuarioActual()
}
