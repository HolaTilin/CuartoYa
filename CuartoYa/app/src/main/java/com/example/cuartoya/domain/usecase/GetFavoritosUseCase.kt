package com.example.cuartoya.domain.usecase

import com.example.cuartoya.domain.model.Favorito
import com.example.cuartoya.domain.repository.FavoritoRepository
import javax.inject.Inject

class GetFavoritosUseCase @Inject constructor(private val repository: FavoritoRepository) {
    suspend operator fun invoke(idUsuario: String): Result<List<Favorito>> = repository.getFavoritos(idUsuario)
}
