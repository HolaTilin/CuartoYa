package com.example.cuartoya.presentation.screens.conversacion

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.usecase.EnviarMensajeUseCase
import com.example.cuartoya.domain.usecase.GetConversacionesUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionUseCase
import com.example.cuartoya.domain.usecase.GetMensajesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioUseCase
import com.example.cuartoya.domain.usecase.MarcarLeidoUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ConversacionViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getConversacionesUseCase: GetConversacionesUseCase,
    private val getMensajesUseCase: GetMensajesUseCase,
    private val enviarMensajeUseCase: EnviarMensajeUseCase,
    private val marcarLeidoUseCase: MarcarLeidoUseCase,
    private val getUsuarioUseCase: GetUsuarioUseCase,
    private val getHabitacionUseCase: GetHabitacionUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val conversacionId: String = savedStateHandle.get<String>("id").orEmpty()
    private val _uiState = MutableStateFlow(ConversacionUiState())
    val uiState = _uiState.asStateFlow()
    private var actualizacion: Job? = null

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(idUsuario = usuario.id, estaCargando = it.conversacion == null) }
            getConversacionesUseCase(usuario.id)
                .onSuccess { lista ->
                    val conversacion = lista.firstOrNull { it.id == conversacionId }
                    _uiState.update { it.copy(conversacion = conversacion) }
                    if (conversacion != null) {
                        getUsuarioUseCase(conversacion.contraparte(usuario.id)).onSuccess { persona ->
                            _uiState.update { it.copy(contraparte = persona) }
                        }
                        getHabitacionUseCase(conversacion.idHabitacion).onSuccess { habitacion ->
                            _uiState.update { it.copy(habitacion = habitacion) }
                        }
                    }
                }
                .onFailure { error -> eventBus.error(error.message) }
            actualizarMensajes()
            _uiState.update { it.copy(estaCargando = false) }
            iniciarActualizacion()
        }
    }

    private fun iniciarActualizacion() {
        actualizacion?.cancel()
        actualizacion = viewModelScope.launch {
            while (isActive) {
                delay(5000)
                actualizarMensajes()
            }
        }
    }

    private suspend fun actualizarMensajes() {
        val idUsuario = _uiState.value.idUsuario
        getMensajesUseCase(conversacionId).onSuccess { mensajes ->
            val nuevos = mensajes.size != _uiState.value.mensajes.size
            _uiState.update { it.copy(mensajes = mensajes) }
            if (nuevos && mensajes.any { it.idUsuario != idUsuario && it.estado != "leido" }) {
                marcarLeidoUseCase(conversacionId, idUsuario)
            }
        }
    }

    fun onTextoChange(valor: String) = _uiState.update { it.copy(texto = valor.take(2000)) }

    fun usarSugerencia(texto: String) = _uiState.update { it.copy(texto = texto) }

    fun enviar() {
        val estado = _uiState.value
        if (estado.enviando || estado.texto.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(enviando = true) }
            enviarMensajeUseCase(conversacionId, estado.idUsuario, estado.texto)
                .onSuccess { mensaje ->
                    _uiState.update { it.copy(texto = "", mensajes = it.mensajes + mensaje, enviando = false) }
                }
                .onFailure { error ->
                    _uiState.update { it.copy(enviando = false) }
                    eventBus.error(error.message)
                }
        }
    }
}
