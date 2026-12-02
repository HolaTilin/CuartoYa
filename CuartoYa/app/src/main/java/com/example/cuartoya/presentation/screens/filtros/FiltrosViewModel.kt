package com.example.cuartoya.presentation.screens.filtros

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.data.local.FiltrosManager
import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.model.Orden
import com.example.cuartoya.domain.usecase.FiltrarHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetCaracteristicasUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionesUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FiltrosViewModel @Inject constructor(
    private val getCaracteristicasUseCase: GetCaracteristicasUseCase,
    private val getHabitacionesUseCase: GetHabitacionesUseCase,
    private val filtrarHabitacionesUseCase: FiltrarHabitacionesUseCase,
    private val filtrosManager: FiltrosManager,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(FiltrosUiState())
    val uiState = _uiState.asStateFlow()

    init {
        val actuales = filtrosManager.filtros.value
        _uiState.update {
            it.copy(
                filtros = actuales,
                minimo = actuales.minimo?.toString().orEmpty(),
                maximo = actuales.maximo?.toString().orEmpty(),
                estaCargando = true
            )
        }
        viewModelScope.launch {
            getCaracteristicasUseCase()
                .onSuccess { lista -> _uiState.update { it.copy(caracteristicas = lista.sortedBy { c -> c.nombre }) } }
                .onFailure { error -> eventBus.error(error.message) }
            getHabitacionesUseCase().onSuccess { lista -> _uiState.update { it.copy(habitaciones = lista) } }
            _uiState.update { it.copy(estaCargando = false) }
            recalcular()
        }
    }

    fun onMinimoChange(valor: String) {
        val limpio = valor.filter(Char::isDigit).take(6)
        _uiState.update { it.copy(minimo = limpio, filtros = it.filtros.copy(minimo = limpio.toIntOrNull())) }
        recalcular()
    }

    fun onMaximoChange(valor: String) {
        val limpio = valor.filter(Char::isDigit).take(6)
        _uiState.update { it.copy(maximo = limpio, filtros = it.filtros.copy(maximo = limpio.toIntOrNull())) }
        recalcular()
    }

    fun alternarCaracteristica(id: String) {
        _uiState.update {
            val actuales = it.filtros.caracteristicas
            it.copy(filtros = it.filtros.copy(caracteristicas = if (id in actuales) actuales - id else actuales + id))
        }
        recalcular()
    }

    fun onOrdenChange(orden: Orden) {
        _uiState.update { it.copy(filtros = it.filtros.copy(orden = orden)) }
    }

    fun limpiar() {
        _uiState.update { it.copy(filtros = Filtros(consulta = it.filtros.consulta), minimo = "", maximo = "") }
        recalcular()
    }

    fun aplicar(onAplicado: () -> Unit) {
        val filtros = _uiState.value.filtros
        val minimo = filtros.minimo
        val maximo = filtros.maximo
        if (minimo != null && maximo != null && minimo > maximo) {
            viewModelScope.launch { eventBus.error("El precio mínimo no puede ser mayor que el máximo") }
            return
        }
        filtrosManager.actualizar(filtros)
        onAplicado()
    }

    private fun recalcular() {
        _uiState.update { it.copy(totalResultados = filtrarHabitacionesUseCase(it.habitaciones, it.filtros).size) }
    }
}
