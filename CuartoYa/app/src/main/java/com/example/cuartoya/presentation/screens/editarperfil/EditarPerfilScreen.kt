package com.example.cuartoya.presentation.screens.editarperfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.TipoUsuario
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta

@Composable
fun EditarPerfilScreen(onGuardado: () -> Unit, viewModel: EditarPerfilViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    Column(
        Modifier.fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Tarjeta {
            Subtitulo("Tipo de cuenta")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoUsuario.todos.forEach { tipo ->
                    Pildora(TipoUsuario.titulo(tipo), uiState.tipoUsuario == tipo) { viewModel.onTipoChange(tipo) }
                }
            }
            Campo("Nombre", uiState.nombre, viewModel::onNombreChange)
            Campo("Apellidos", uiState.apellidos, viewModel::onApellidosChange)
            Campo("Teléfono", uiState.telefono, viewModel::onTelefonoChange, opciones = KeyboardOptions(keyboardType = KeyboardType.Phone))
            Campo("Carrera", uiState.carrera, viewModel::onCarreraChange)
            Campo("Biografía", uiState.biografia, viewModel::onBiografiaChange, placeholder = "Cuéntanos un poco sobre ti", lineas = 3)
            Campo("Correo", uiState.correo, {}, habilitado = false)
        }
        BotonPrincipal(
            if (uiState.guardando) "Guardando..." else "Guardar perfil",
            { viewModel.guardar(onGuardado) }, Modifier.fillMaxWidth(), uiState.valido
        )
    }
}
