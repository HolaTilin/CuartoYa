package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.repository.FavoritoRepository
import javax.inject.Inject

class AlternarFavoritoUseCase @Inject constructor(private val repository: FavoritoRepository) {
    suspend operator fun invoke(idUsuario: String, idHabitacion: String, esFavorito: Boolean): Result<Boolean> =
        if (esFavorito) repository.quitar(idUsuario, idHabitacion).map { false }
        else repository.agregar(idUsuario, idHabitacion).map { true }
}
