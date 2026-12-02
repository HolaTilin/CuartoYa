package com.example.cuartoya.presentation.screens.visitas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.model.EstadoVisita
import com.example.cuartoya.domain.usecase.CambiarEstadoVisitaUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.domain.usecase.GetVisitasUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class VisitasViewModel @Inject constructor(
    private val getVisitasUseCase: GetVisitasUseCase,
    private val getHabitacionUseCase: GetHabitacionUseCase,
    private val cambiarEstadoVisitaUseCase: CambiarEstadoVisitaUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(VisitasUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(idUsuario = usuario.id, estaCargando = it.visitas.isEmpty()) }
            getVisitasUseCase(usuario.id)
                .onSuccess { visitas ->
                    val habitaciones = visitas.map { it.idHabitacion }.distinct()
                        .map { id -> async { getHabitacionUseCase(id).getOrNull() } }
                        .awaitAll().filterNotNull().associateBy { it.id }
                    _uiState.update { it.copy(visitas = visitas, habitaciones = habitaciones, estaCargando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }

    fun cambiarEstado(id: String, estado: String) {
        viewModelScope.launch {
            cambiarEstadoVisitaUseCase(id, estado)
                .onSuccess { visita ->
                    _uiState.update { s -> s.copy(visitas = s.visitas.map { if (it.id == id) visita else it }) }
                    eventBus.info("Visita ${EstadoVisita.titulo(estado).lowercase()}")
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }
}
