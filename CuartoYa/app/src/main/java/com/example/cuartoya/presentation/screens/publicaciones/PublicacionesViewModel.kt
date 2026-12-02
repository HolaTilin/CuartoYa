package com.example.cuartoya.presentation.screens.publicaciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.usecase.CambiarEstadoHabitacionUseCase
import com.example.cuartoya.domain.usecase.EliminarHabitacionUseCase
import com.example.cuartoya.domain.usecase.GetMisHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PublicacionesViewModel @Inject constructor(
    private val getMisHabitacionesUseCase: GetMisHabitacionesUseCase,
    private val cambiarEstadoHabitacionUseCase: CambiarEstadoHabitacionUseCase,
    private val eliminarHabitacionUseCase: EliminarHabitacionUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(PublicacionesUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = it.habitaciones.isEmpty()) }
            getMisHabitacionesUseCase(usuario.id)
                .onSuccess { lista -> _uiState.update { it.copy(habitaciones = lista, estaCargando = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }

    fun alternarPausa(habitacion: Habitacion) {
        val nuevo = if (habitacion.disponible) EstadoHabitacion.PAUSADA else EstadoHabitacion.DISPONIBLE
        viewModelScope.launch {
            cambiarEstadoHabitacionUseCase(habitacion.id, nuevo)
                .onSuccess { actualizada ->
                    _uiState.update { estado ->
                        estado.copy(habitaciones = estado.habitaciones.map {
                            if (it.id == habitacion.id) it.copy(estado = actualizada.estado) else it
                        })
                    }
                    eventBus.info(if (nuevo == EstadoHabitacion.DISPONIBLE) "Publicación activada" else "Publicación en pausa")
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }

    fun pedirEliminar(habitacion: Habitacion?) = _uiState.update { it.copy(porEliminar = habitacion) }

    fun confirmarEliminar() {
        val habitacion = _uiState.value.porEliminar ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(porEliminar = null) }
            eliminarHabitacionUseCase(habitacion.id)
                .onSuccess {
                    _uiState.update { estado -> estado.copy(habitaciones = estado.habitaciones.filterNot { it.id == habitacion.id }) }
                    eventBus.exito("Publicación eliminada")
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }
}
