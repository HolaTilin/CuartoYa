package com.example.cuartoya.presentation.screens.mapa

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.data.local.FiltrosManager
import com.example.cuartoya.domain.usecase.AbrirConversacionUseCase
import com.example.cuartoya.domain.usecase.AlternarFavoritoUseCase
import com.example.cuartoya.domain.usecase.FiltrarHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetFavoritosUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHabitacionesUseCase: GetHabitacionesUseCase,
    private val getFavoritosUseCase: GetFavoritosUseCase,
    private val alternarFavoritoUseCase: AlternarFavoritoUseCase,
    private val filtrarHabitacionesUseCase: FiltrarHabitacionesUseCase,
    private val abrirConversacionUseCase: AbrirConversacionUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val filtrosManager: FiltrosManager,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val inicial: String? = savedStateHandle.get<String>("id")
    private val _uiState = MutableStateFlow(MapaUiState(seleccionada = inicial))
    val uiState = _uiState.asStateFlow()
    val idInicial: String? get() = inicial

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = it.habitaciones.isEmpty()) }
            getHabitacionesUseCase()
                .onSuccess { lista ->
                    val filtradas = filtrarHabitacionesUseCase(lista, filtrosManager.filtros.value)
                    val fija = lista.firstOrNull { it.id == inicial }
                    val visibles = if (fija != null && filtradas.none { it.id == inicial }) filtradas + fija else filtradas
                    _uiState.update { it.copy(habitaciones = visibles, estaCargando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
            getFavoritosUseCase(usuario.id).onSuccess { lista ->
                _uiState.update { it.copy(favoritos = lista.map { f -> f.idHabitacion }.toSet()) }
            }
        }
    }

    fun seleccionar(id: String) = _uiState.update { it.copy(seleccionada = id) }

    fun alternarFavorito(idHabitacion: String) {
        val usuario = getUsuarioActualUseCase() ?: return
        val esFavorito = idHabitacion in _uiState.value.favoritos
        viewModelScope.launch {
            alternarFavoritoUseCase(usuario.id, idHabitacion, esFavorito)
                .onSuccess { ahora ->
                    _uiState.update { it.copy(favoritos = if (ahora) it.favoritos + idHabitacion else it.favoritos - idHabitacion) }
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }

    fun contactar(idHabitacion: String, onAbrir: (String) -> Unit) {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            abrirConversacionUseCase(usuario.id, idHabitacion)
                .onSuccess { conversacion -> onAbrir(conversacion.id) }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }
}
