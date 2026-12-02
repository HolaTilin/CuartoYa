package com.example.cuartoya.data.local

import com.example.cuartoya.domain.model.Filtros
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FiltrosManager @Inject constructor() {
    private val _filtros = MutableStateFlow(Filtros())
    val filtros: StateFlow<Filtros> = _filtros.asStateFlow()

    fun actualizar(filtros: Filtros) {
        _filtros.value = filtros
    }

    fun limpiar() {
        _filtros.value = Filtros()
    }
}
