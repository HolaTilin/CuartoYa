package com.example.cuartoya.presentation.event

import com.example.cuartoya.presentation.common.SnackbarTipo

interface UiEvent {
    data class MostrarSnackbar(val mensaje: String, val tipo: SnackbarTipo) : UiEvent
}
