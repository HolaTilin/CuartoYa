package com.example.cuartoya.presentation.screens.favoritos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.usecase.AlternarFavoritoUseCase
import com.example.cuartoya.domain.usecase.GetFavoritosUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritosViewModel @Inject constructor(
    private val getFavoritosUseCase: GetFavoritosUseCase,
    private val alternarFavoritoUseCase: AlternarFavoritoUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(FavoritosUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = it.favoritos.isEmpty()) }
            getFavoritosUseCase(usuario.id)
                .onSuccess { lista ->
                    _uiState.update { it.copy(favoritos = lista.filter { f -> f.habitacion != null }, estaCargando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }

    fun quitar(idHabitacion: String) {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            alternarFavoritoUseCase(usuario.id, idHabitacion, true)
                .onSuccess {
                    _uiState.update { it.copy(favoritos = it.favoritos.filterNot { f -> f.idHabitacion == idHabitacion }) }
                    eventBus.info("Quitado de favoritos")
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }
}
