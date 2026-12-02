package com.example.cuartoya.presentation.event

import com.example.cuartoya.presentation.common.SnackbarTipo
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UiEventBus @Inject constructor() {
    private val _eventos = MutableSharedFlow<UiEvent>(extraBufferCapacity = 8)
    val eventos = _eventos.asSharedFlow()

    suspend fun lanzarEvento(evento: UiEvent) {
        _eventos.emit(evento)
    }

    suspend fun exito(mensaje: String) = lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.SUCCESS))

    suspend fun error(mensaje: String?) =
        lanzarEvento(UiEvent.MostrarSnackbar(mensaje ?: "Ocurrió un error", SnackbarTipo.ERROR))

    suspend fun info(mensaje: String) = lanzarEvento(UiEvent.MostrarSnackbar(mensaje, SnackbarTipo.INFO))
}
