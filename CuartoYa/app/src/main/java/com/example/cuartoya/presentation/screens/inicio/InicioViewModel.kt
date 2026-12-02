package com.example.cuartoya.presentation.screens.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.data.local.FiltrosManager
import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.usecase.AlternarFavoritoUseCase
import com.example.cuartoya.domain.usecase.FiltrarHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetFavoritosUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val getHabitacionesUseCase: GetHabitacionesUseCase,
    private val getFavoritosUseCase: GetFavoritosUseCase,
    private val alternarFavoritoUseCase: AlternarFavoritoUseCase,
    private val filtrarHabitacionesUseCase: FiltrarHabitacionesUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val filtrosManager: FiltrosManager,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _inicioState = MutableStateFlow(InicioUiState())
    val inicioState = _inicioState.asStateFlow()

    init {
        viewModelScope.launch {
            filtrosManager.filtros.collect { filtros ->
                _inicioState.update { it.copy(filtros = filtros, resultados = filtrarHabitacionesUseCase(it.listaHabitaciones, filtros)) }
            }
        }
    }

    fun cargarHabitaciones() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _inicioState.update { it.copy(estaCargando = it.listaHabitaciones.isEmpty(), nombreUsuario = usuario.nombre) }
            val favoritos = async { getFavoritosUseCase(usuario.id) }
            getHabitacionesUseCase()
                .onSuccess { lista ->
                    _inicioState.update {
                        it.copy(listaHabitaciones = lista, resultados = filtrarHabitacionesUseCase(lista, it.filtros), estaCargando = false)
                    }
                }
                .onFailure { error ->
                    _inicioState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
            favoritos.await().onSuccess { lista ->
                _inicioState.update { it.copy(favoritos = lista.map { f -> f.idHabitacion }.toSet()) }
            }
        }
    }

    fun buscar(consulta: String) = filtrosManager.actualizar(_inicioState.value.filtros.copy(consulta = consulta.take(80)))

    fun aplicar(filtros: Filtros) = filtrosManager.actualizar(filtros)

    fun alternarFavorito(idHabitacion: String) {
        val usuario = getUsuarioActualUseCase() ?: return
        val esFavorito = idHabitacion in _inicioState.value.favoritos
        viewModelScope.launch {
            alternarFavoritoUseCase(usuario.id, idHabitacion, esFavorito)
                .onSuccess { ahora ->
                    _inicioState.update {
                        it.copy(favoritos = if (ahora) it.favoritos + idHabitacion else it.favoritos - idHabitacion)
                    }
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }
}
