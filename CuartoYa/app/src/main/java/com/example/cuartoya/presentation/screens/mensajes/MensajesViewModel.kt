package com.example.cuartoya.presentation.screens.mensajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.usecase.GetConversacionesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MensajesViewModel @Inject constructor(
    private val getConversacionesUseCase: GetConversacionesUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(MensajesUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = it.conversaciones.isEmpty()) }
            getConversacionesUseCase(usuario.id)
                .onSuccess { lista -> _uiState.update { it.copy(conversaciones = lista, estaCargando = false) } }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }

    fun onConsultaChange(valor: String) = _uiState.update { it.copy(consulta = valor.take(80)) }
    fun onSoloNoLeidosChange(valor: Boolean) = _uiState.update { it.copy(soloNoLeidos = valor) }
}
