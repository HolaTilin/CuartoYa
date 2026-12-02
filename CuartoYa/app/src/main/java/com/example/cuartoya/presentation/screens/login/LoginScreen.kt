package com.example.cuartoya.presentation.screens.login

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.ui.theme.Verde

@Composable
fun LoginScreen(
    onLoginExitoso: () -> Unit,
    onIrARegistro: () -> Unit,
    viewModel: LoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    Column(
        Modifier.fillMaxSize().systemBarsPadding().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Spacer(Modifier.height(8.dp))
        Foto("asset:logo.jpg", "Logo CuartoYa", Modifier.size(78.dp).clip(RoundedCornerShape(18.dp)), ContentScale.Fit)
        Titulo("¡Bienvenido de nuevo!")
        Text(
            "Ingresa a tu cuenta para buscar o gestionar cuartos", textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Tarjeta {
            Campo(
                "Correo", uiState.correo, viewModel::onCorreoChange, placeholder = "ejemplo@universidad.edu",
                icono = Icons.Outlined.Email,
                opciones = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next)
            )
            CampoClave("Contraseña", uiState.password, viewModel::onPasswordChange, ImeAction.Done)
            BotonPrincipal(
                if (uiState.estaCargando) "Ingresando..." else "Iniciar sesión",
                { viewModel.iniciarSesion(onLoginExitoso) }, Modifier.fillMaxWidth(),
                !uiState.estaCargando && uiState.correo.isNotBlank() && uiState.password.isNotBlank(),
                Icons.AutoMirrored.Outlined.ArrowForward
            )

        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            TextoSecundario("¿No tienes una cuenta?")
            TextButton(onIrARegistro) { Text("Crear cuenta", color = Verde) }
        }
    }
}

@Composable
fun CampoClave(etiqueta: String, clave: String, cambiar: (String) -> Unit, ime: ImeAction) {
    var mostrar by remember { mutableStateOf(false) }
    Campo(
        etiqueta, clave, cambiar, placeholder = "••••••••", icono = Icons.Outlined.Lock,
        opciones = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ime),
        visual = if (mostrar) VisualTransformation.None else PasswordVisualTransformation(),
        alFinal = {
            IconButton({ mostrar = !mostrar }) {
                Icon(
                    if (mostrar) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                    if (mostrar) "Ocultar contraseña" else "Mostrar contraseña"
                )
            }
        }
    )
}
