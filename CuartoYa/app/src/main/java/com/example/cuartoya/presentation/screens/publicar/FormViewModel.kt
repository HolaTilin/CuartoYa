package com.example.cuartoya.presentation.screens.publicar

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.cuartoya.domain.model.Coordenadas
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.ImagenHabitacion
import com.example.cuartoya.domain.model.Ubicacion
import com.example.cuartoya.domain.usecase.GetCaracteristicasUseCase
import com.example.cuartoya.domain.usecase.GetHabitacionUseCase
import com.example.cuartoya.domain.usecase.GetUsuarioActualUseCase
import com.example.cuartoya.domain.usecase.GuardarHabitacionUseCase
import com.example.cuartoya.domain.usecase.SubirImagenUseCase
import com.example.cuartoya.presentation.event.UiEventBus
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FormViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val getHabitacionUseCase: GetHabitacionUseCase,
    private val getCaracteristicasUseCase: GetCaracteristicasUseCase,
    private val guardarHabitacionUseCase: GuardarHabitacionUseCase,
    private val subirImagenUseCase: SubirImagenUseCase,
    private val getUsuarioActualUseCase: GetUsuarioActualUseCase,
    private val eventBus: UiEventBus
) : ViewModel() {
    private val _formState = MutableStateFlow(FormUiState())
    val formState = _formState.asStateFlow()

    init {
        val id = savedStateHandle.get<String>("id")?.takeIf { it.isNotBlank() && it != "{id}" }
        _formState.update { it.copy(id = id, estaCargando = true) }
        viewModelScope.launch {
            getCaracteristicasUseCase()
                .onSuccess { lista -> _formState.update { it.copy(caracteristicas = lista.sortedBy { c -> c.nombre }) } }
                .onFailure { error -> eventBus.error(error.message) }
            if (id != null) {
                getHabitacionUseCase(id)
                    .onSuccess { h ->
                        _formState.update {
                            it.copy(
                                titulo = h.titulo,
                                descripcion = h.descripcion,
                                precio = h.precio.toLong().toString(),
                                direccion = h.direccion,
                                coordenadas = h.coordenadas,
                                estado = h.estado,
                                imagenes = h.imagenes.map { i -> i.urlImagen },
                                seleccionadas = h.caracteristicas.map { c -> c.id }.toSet(),
                                fechaPublicacion = h.fechaPublicacion
                            )
                        }
                    }
                    .onFailure { error -> eventBus.error(error.message) }
            }
            _formState.update { it.copy(estaCargando = false) }
        }
    }

    fun onTituloChange(valor: String) = _formState.update { it.copy(titulo = valor.take(80)) }
    fun onDescripcionChange(valor: String) = _formState.update { it.copy(descripcion = valor.take(2000)) }
    fun onPrecioChange(valor: String) = _formState.update { it.copy(precio = valor.filter(Char::isDigit).take(7)) }
    fun onDireccionChange(valor: String) = _formState.update { it.copy(direccion = valor.replace("|", "").take(180)) }
    fun onEstadoChange(valor: String) = _formState.update { it.copy(estado = valor) }
    fun mostrarMapa(mostrar: Boolean) = _formState.update { it.copy(mostrarMapa = mostrar) }
    fun onCoordenadasChange(coordenadas: Coordenadas?) = _formState.update { it.copy(coordenadas = coordenadas, mostrarMapa = false) }
    fun quitarImagen(url: String) = _formState.update { it.copy(imagenes = it.imagenes - url) }

    fun alternarCaracteristica(id: String) = _formState.update {
        it.copy(seleccionadas = if (id in it.seleccionadas) it.seleccionadas - id else it.seleccionadas + id)
    }

    fun agregarImagenes(uris: List<String>) {
        val espacio = MAX_FOTOS - _formState.value.imagenes.size
        if (espacio <= 0) return
        uris.take(espacio).forEach { uri ->
            viewModelScope.launch {
                _formState.update { it.copy(subiendoFotos = it.subiendoFotos + 1) }
                subirImagenUseCase(uri)
                    .onSuccess { url -> _formState.update { it.copy(imagenes = (it.imagenes + url).take(MAX_FOTOS)) } }
                    .onFailure { error -> eventBus.error(error.message) }
                _formState.update { it.copy(subiendoFotos = it.subiendoFotos - 1) }
            }
        }
    }

    fun guardar(onExito: () -> Unit) {
        val estado = _formState.value
        val usuario = getUsuarioActualUseCase() ?: return
        if (!estado.valido) return
        val habitacion = Habitacion(
            id = estado.id.orEmpty(),
            idUsuario = usuario.id,
            titulo = estado.titulo,
            descripcion = estado.descripcion,
            precio = estado.precio.toDoubleOrNull() ?: 0.0,
            ubicacion = Ubicacion.armar(estado.direccion, estado.coordenadas),
            estado = estado.estado,
            fechaPublicacion = estado.fechaPublicacion,
            imagenes = estado.imagenes.map { ImagenHabitacion("", estado.id.orEmpty(), it) }
        )
        viewModelScope.launch {
            _formState.update { it.copy(guardando = true) }
            guardarHabitacionUseCase(habitacion, estado.seleccionadas.toList())
                .onSuccess {
                    _formState.update { it.copy(guardando = false) }
                    eventBus.exito(if (estado.estaEditando) "Publicación actualizada" else "Habitación publicada")
                    onExito()
                }
                .onFailure { error ->
                    _formState.update { it.copy(guardando = false) }
                    eventBus.error(error.message)
                }
        }
    }

    private companion object {
        const val MAX_FOTOS = 6
    }
}
