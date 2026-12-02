package com.example.cuartoya.presentation.screens.detalle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.model.Resena
import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.domain.usecase.AbrirConversacionUseCase
import com.example.cuartoya.domain.usecase.AlternarFavoritoUseCase
import com.example.cuartoya.domain.usecase.CrearResenaUseCase
import com.example.cuartoya.domain.usecase.GetFavoritosUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionUseCase
import com.example.cuartoya.domain.usecase.GetResenasUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioUseCase
import com.example.cuartoya.domain.usecase.SolicitarVisitaUseCase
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
class DetalleViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHabitacionUseCase: GetHabitacionUseCase,
    private val getUsuarioUseCase: GetUsuarioUseCase,
    private val getResenasUseCase: GetResenasUseCase,
    private val getFavoritosUseCase: GetFavoritosUseCase,
    private val alternarFavoritoUseCase: AlternarFavoritoUseCase,
    private val abrirConversacionUseCase: AbrirConversacionUseCase,
    private val solicitarVisitaUseCase: SolicitarVisitaUseCase,
    private val crearResenaUseCase: CrearResenaUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val habitacionId: String = savedStateHandle.get<String>("id").orEmpty()
    private val _detalleState = MutableStateFlow(DetalleUiState())
    val detalleState = _detalleState.asStateFlow()

    fun cargarHabitacion() {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(estaCargando = it.habitacion == null) }
            getHabitacionUseCase(habitacionId)
                .onSuccess { habitacion ->
                    _detalleState.update {
                        it.copy(habitacion = habitacion, esPropia = habitacion.idUsuario == usuario.id, estaCargando = false)
                    }
                    getUsuarioUseCase(habitacion.idUsuario).onSuccess { propietario ->
                        _detalleState.update { it.copy(propietario = propietario) }
                    }
                }
                .onFailure { error ->
                    _detalleState.update { it.copy(estaCargando = false) }
                    eventBus.error(error.message)
                }
            getFavoritosUseCase(usuario.id).onSuccess { lista ->
                _detalleState.update { it.copy(esFavorito = lista.any { f -> f.idHabitacion == habitacionId }) }
            }
            cargarResenas(usuario.id)
        }
    }

    private suspend fun cargarResenas(idUsuario: String) {
        getResenasUseCase(habitacionId).onSuccess { resenas ->
            val autores = resenas.map { it.idUsuario }.distinct()
                .map { id -> viewModelScope.async { getUsuarioUseCase(id).getOrNull() } }
                .awaitAll().filterNotNull().associateBy { it.id }
            _detalleState.update {
                it.copy(resenas = resenas, autoresResenas = autores, yaResenada = resenas.any { r -> r.idUsuario == idUsuario })
            }
        }
    }

    fun alternarFavorito() {
        val usuario = getUsuarioActualUseCase() ?: return
        val esFavorito = _detalleState.value.esFavorito
        viewModelScope.launch {
            alternarFavoritoUseCase(usuario.id, habitacionId, esFavorito)
                .onSuccess { ahora ->
                    _detalleState.update { it.copy(esFavorito = ahora) }
                    eventBus.info(if (ahora) "Guardado en favoritos" else "Quitado de favoritos")
                }
                .onFailure { error -> eventBus.error(error.message) }
        }
    }

    fun contactar(onAbrir: (String) -> Unit) {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(procesando = true) }
            abrirConversacionUseCase(usuario.id, habitacionId)
                .onSuccess { conversacion -> onAbrir(conversacion.id) }
                .onFailure { error -> eventBus.error(error.message) }
            _detalleState.update { it.copy(procesando = false) }
        }
    }

    fun solicitarVisita(fecha: String, hora: String) {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(procesando = true) }
            solicitarVisitaUseCase(Visita("", usuario.id, habitacionId, fecha, hora))
                .onSuccess { eventBus.exito("Visita solicitada. El arrendador la confirmará pronto.") }
                .onFailure { error -> eventBus.error(error.message) }
            _detalleState.update { it.copy(procesando = false) }
        }
    }

    fun mostrarResena(mostrar: Boolean) = _detalleState.update { it.copy(mostrarResena = mostrar) }

    fun publicarResena(calificacion: Int, comentario: String) {
        val usuario = getUsuarioActualUseCase() ?: return
        viewModelScope.launch {
            _detalleState.update { it.copy(procesando = true) }
            crearResenaUseCase(Resena("", usuario.id, habitacionId, calificacion, comentario, ""))
                .onSuccess {
                    _detalleState.update { it.copy(mostrarResena = false) }
                    eventBus.exito("Gracias por tu reseña")
                    cargarResenas(usuario.id)
                    getHabitacionUseCase(habitacionId).onSuccess { h -> _detalleState.update { it.copy(habitacion = h) } }
                }
                .onFailure { error -> eventBus.error(error.message) }
            _detalleState.update { it.copy(procesando = false) }
        }
    }
}
