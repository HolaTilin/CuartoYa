package com.example.cuartoya.presentation.screens.registro

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.TipoUsuario
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.presentation.screens.login.CampoClave
import com.example.cuartoya.ui.theme.Rojo

@Composable
fun RegistroScreen(
    onRegistroExitoso: () -> Unit,
    onVolver: () -> Unit,
    viewModel: RegistroViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val siguiente = KeyboardOptions(imeAction = ImeAction.Next)
    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onVolver) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
            Subtitulo("Registro")
        }
        Titulo("Crea tu cuenta")
        TextoSecundario("Encuentra una habitación cerca de tu campus o publica tu espacio.")
        Tarjeta {
            Subtitulo("¿Cómo usarás CuartoYa?")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoUsuario.todos.forEach { tipo ->
                    Pildora(TipoUsuario.titulo(tipo), uiState.tipoUsuario == tipo) { viewModel.onTipoChange(tipo) }
                }
            }
            Campo("Nombre", uiState.nombre, viewModel::onNombreChange, icono = Icons.Outlined.PersonOutline, opciones = siguiente)
            Campo("Apellidos", uiState.apellidos, viewModel::onApellidosChange, icono = Icons.Outlined.PersonOutline, opciones = siguiente)
            Campo(
                "Correo", uiState.correo, viewModel::onCorreoChange, icono = Icons.Outlined.Email,
                opciones = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )
            Campo(
                "Teléfono", uiState.telefono, viewModel::onTelefonoChange, icono = Icons.Outlined.Phone,
                opciones = KeyboardOptions(keyboardType = KeyboardType.Phone, imeAction = ImeAction.Next)
            )
            Campo("Carrera", uiState.carrera, viewModel::onCarreraChange, placeholder = "Ej. Ingeniería Civil",
                icono = Icons.Outlined.School, opciones = siguiente)
            CampoClave("Contraseña", uiState.password, viewModel::onPasswordChange, ImeAction.Next)
            TextoSecundario("Usa al menos 8 caracteres.")
            CampoClave("Confirmar contraseña", uiState.confirmar, viewModel::onConfirmarChange, ImeAction.Done)
            if (uiState.confirmar.isNotEmpty() && !uiState.coinciden) Text("Las contraseñas deben coincidir.", color = Rojo)
            BotonPrincipal(
                if (uiState.estaCargando) "Creando cuenta..." else "Registrarse",
                { viewModel.registrar(onRegistroExitoso) }, Modifier.fillMaxWidth(), uiState.valido
            )
        }
        TextButton(onVolver, Modifier.align(Alignment.CenterHorizontally)) { Text("Ya tengo cuenta") }
    }
}
