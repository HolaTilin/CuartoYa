package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class CerrarSesionUseCase @Inject constructor(private val repository: UsuarioRepository) {
    operator fun invoke() = repository.cerrarSesion()
}
