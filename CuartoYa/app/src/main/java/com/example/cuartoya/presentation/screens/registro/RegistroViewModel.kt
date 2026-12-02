package com.example.cuartoya.presentation.screens.registro

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.usecase.RegistrarUsuarioUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RegistroViewModel @Inject constructor(
    private val registrarUsuarioUseCase: RegistrarUsuarioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(RegistroUiState())
    val uiState = _uiState.asStateFlow()

    fun onNombreChange(valor: String) = _uiState.update { it.copy(nombre = valor.take(60)) }
    fun onApellidosChange(valor: String) = _uiState.update { it.copy(apellidos = valor.take(80)) }
    fun onCorreoChange(valor: String) = _uiState.update { it.copy(correo = valor.take(180)) }
    fun onTelefonoChange(valor: String) = _uiState.update { it.copy(telefono = valor.filter { c -> c.isDigit() || c == '+' }.take(15)) }
    fun onCarreraChange(valor: String) = _uiState.update { it.copy(carrera = valor.take(80)) }
    fun onTipoChange(valor: String) = _uiState.update { it.copy(tipoUsuario = valor) }
    fun onPasswordChange(valor: String) = _uiState.update { it.copy(password = valor.take(128)) }
    fun onConfirmarChange(valor: String) = _uiState.update { it.copy(confirmar = valor.take(128)) }

    fun registrar(onExito: () -> Unit) {
        val estado = _uiState.value
        if (!Patterns.EMAIL_ADDRESS.matcher(estado.correo.trim()).matches()) {
            viewModelScope.launch { eventBus.error("Escribe un correo válido") }
            return
        }
        if (!estado.valido) return
        viewModelScope.launch {
            _uiState.update { it.copy(estaCargando = true) }
            val usuario = Usuario(
                id = "",
                nombre = estado.nombre,
                apellidos = estado.apellidos,
                correo = estado.correo,
                telefono = estado.telefono,
                tipoUsuario = estado.tipoUsuario,
                carrera = estado.carrera
            )
            registrarUsuarioUseCase(usuario, estado.password)
                .onSuccess {
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.exito("Cuenta creada con éxito")
                    onExito()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
        }
    }
}
