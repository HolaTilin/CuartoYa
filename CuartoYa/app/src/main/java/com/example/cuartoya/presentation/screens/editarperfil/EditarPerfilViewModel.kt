package com.example.cuartoya.presentation.screens.editarperfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.usecase.ActualizarUsuarioUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditarPerfilViewModel @Inject constructor(
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val actualizarUsuarioUseCase: ActualizarUsuarioUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(EditarPerfilUiState())
    val uiState = _uiState.asStateFlow()

    init {
        getUsuarioActualUseCase()?.let { u ->
            _uiState.update {
                it.copy(
                    nombre = u.nombre, apellidos = u.apellidos, telefono = u.telefono, carrera = u.carrera,
                    biografia = u.biografia, tipoUsuario = u.tipoUsuario, correo = u.correo
                )
            }
        }
    }

    fun onNombreChange(valor: String) = _uiState.update { it.copy(nombre = valor.take(60)) }
    fun onApellidosChange(valor: String) = _uiState.update { it.copy(apellidos = valor.take(80)) }
    fun onTelefonoChange(valor: String) = _uiState.update { it.copy(telefono = valor.filter { c -> c.isDigit() || c == '+' }.take(15)) }
    fun onCarreraChange(valor: String) = _uiState.update { it.copy(carrera = valor.take(80)) }
    fun onBiografiaChange(valor: String) = _uiState.update { it.copy(biografia = valor.take(300)) }
    fun onTipoChange(valor: String) = _uiState.update { it.copy(tipoUsuario = valor) }

    fun guardar(onExito: () -> Unit) {
        val actual = getUsuarioActualUseCase() ?: return
        val estado = _uiState.value
        if (!estado.valido) return
        viewModelScope.launch {
            _uiState.update { it.copy(guardando = true) }
            val usuario = actual.copy(
                nombre = estado.nombre, apellidos = estado.apellidos, telefono = estado.telefono,
                carrera = estado.carrera, biografia = estado.biografia, tipoUsuario = estado.tipoUsuario
            )
            actualizarUsuarioUseCase(usuario)
                .onSuccess {
                    _uiState.update { it.copy(guardando = false) }
                    eventBus.exito("Perfil actualizado")
                    onExito()
                }
                .onFailure { error ->
                    _uiState.update { it.copy(guardando = false) }
                    eventBus.error(error.message)
                }
        }
    }
}
