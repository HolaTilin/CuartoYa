package com.example.cuartoya.presentation.screens.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.data.local.FiltrosManager
import com.example.cuartoya.domain.usecase.ActualizarUsuarioUseCase
import com.example.cuartoya.domain.usecase.CerrarSesionUseCase
import com.example.cuartoya.domain.usecase.GetFavoritosUseCase
import com.example.cuartoya.domain.usecase.GetMisHabitacionesUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioUseCase
import com.example.cuartoya.domain.usecase.GetVisitasUseCase
import com.example.cuartoya.domain.usecase.SubirImagenUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class PerfilViewModel @Inject constructor(
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val getUsuarioUseCase: GetUsuarioUseCase,
    private val getFavoritosUseCase: GetFavoritosUseCase,
    private val getMisHabitacionesUseCase: GetMisHabitacionesUseCase,
    private val getVisitasUseCase: GetVisitasUseCase,
    private val subirImagenUseCase: SubirImagenUseCase,
    private val actualizarUsuarioUseCase: ActualizarUsuarioUseCase,
    private val cerrarSesionUseCase: CerrarSesionUseCase,
    private val filtrosManager: FiltrosManager,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _uiState = MutableStateFlow(PerfilUiState())
    val uiState = _uiState.asStateFlow()

    fun cargar() {
        val usuario = getUsuarioActualUseCase() ?: return
        _uiState.update { it.copy(usuario = usuario) }
        viewModelScope.launch {
            getUsuarioUseCase(usuario.id).onSuccess { actual -> _uiState.update { it.copy(usuario = actual) } }
            getFavoritosUseCase(usuario.id).onSuccess { lista -> _uiState.update { it.copy(totalFavoritos = lista.size) } }
            getMisHabitacionesUseCase(usuario.id).onSuccess { lista -> _uiState.update { it.copy(totalPublicaciones = lista.size) } }
            getVisitasUseCase(usuario.id).onSuccess { lista -> _uiState.update { it.copy(totalVisitas = lista.size) } }
        }
    }

    fun cambiarFoto(uri: String) {
        val usuario = _uiState.value.usuario ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(subiendoFoto = true) }
            subirImagenUseCase(uri)
                .onSuccess { url ->
                    actualizarUsuarioUseCase(usuario.copy(fotoPerfil = url))
                        .onSuccess { actualizado ->
                            _uiState.update { it.copy(usuario = actualizado) }
                            eventBus.exito("Foto de perfil actualizada")
                        }
                        .onFailure { error -> eventBus.error(error.message) }
                }
                .onFailure { error -> eventBus.error(error.message) }
            _uiState.update { it.copy(subiendoFoto = false) }
        }
    }

    fun mostrarSalir(mostrar: Boolean) = _uiState.update { it.copy(mostrarSalir = mostrar) }

    fun cerrarSesion(onSalir: () -> Unit) {
        cerrarSesionUseCase()
        filtrosManager.limpiar()
        _uiState.update { PerfilUiState() }
        onSalir()
    }
}
