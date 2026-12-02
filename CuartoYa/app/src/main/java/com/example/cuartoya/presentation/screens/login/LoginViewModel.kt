package com.example.cuartoya.presentation.screens.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.usecase.IniciarSesionUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val iniciarSesionUseCase: IniciarSesionUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor.take(180)) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor.take(128)) }

    fun iniciarSesion(onExito: () -> Unit) {
        val estado = _uiState.value
        if (estado.estaCargando) return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            iniciarSesionUseCase(estado.correo, estado.password)
                .onSuccess { usuario ->
                    _uiState.update { it.copy(estaCargando = false, password = "") }
                    eventBus.exito("Bienvenido, ${usuario.nombre}")
                    onExito()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }
}
