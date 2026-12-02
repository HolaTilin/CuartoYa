package com.example.cuartoya.presentation.screens.conversacion

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.TipoUsuario
import com.example.cuartoya.presentation.common.Avatar
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.presentation.common.hora
import com.example.cuartoya.presentation.common.formatearSoles
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Gris
import com.example.cuartoya.ui.theme.Panel
import com.example.cuartoya.ui.theme.Tinta

@Composable
fun ConversacionScreen(
    onDetalle: (String) -> Unit,
    viewModel: ConversacionViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val desplazamiento = rememberLazyListState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(uiState.mensajes.size) {
        if (uiState.mensajes.isNotEmpty()) desplazamiento.animateScrollToItem(uiState.mensajes.lastIndex)
    }

    if (uiState.estaCargando) {
        CargandoScreen()
        return
    }

    val persona = uiState.contraparte
    val habitacion = uiState.habitacion
    Column(Modifier.fillMaxSize().imePadding()) {
        Surface(color = Color.White, shadowElevation = 1.dp) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                    Avatar(persona?.fotoPerfil, persona?.nombre ?: "Contacto")
                    Column {
                        Subtitulo(persona?.nombreCompleto ?: "Contacto")
                        TextoSecundario(persona?.let { TipoUsuario.titulo(it.tipoUsuario) } ?: "CuartoYa")
                    }
                }
                if (habitacion != null) {
                    Surface(onClick = { onDetalle(habitacion.id) }, color = Panel, shape = RoundedCornerShape(11.dp)) {
                        Row(
                            Modifier.fillMaxWidth().padding(7.dp), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Foto(habitacion.fotoPrincipal, null, Modifier.size(50.dp).clip(RoundedCornerShape(8.dp)))
                            Column(Modifier.weight(1f)) {
                                Text(habitacion.titulo, maxLines = 1, overflow = TextOverflow.Ellipsis, fontWeight = FontWeight.SemiBold)
                                Text("${formatearSoles(habitacion.precio)} al mes", color = Azul, style = MaterialTheme.typography.labelMedium)
                            }
                            Text("Ver anuncio", color = Azul, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        LazyColumn(
            Modifier.weight(1f).fillMaxWidth(), state = desplazamiento,
            contentPadding = PaddingValues(13.dp), verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (uiState.mensajes.isEmpty()) item {
                Vacio("Empieza la conversación", "Pregunta por el cuarto o coordina una visita.", Icons.Outlined.ChatBubbleOutline)
            }
            items(uiState.mensajes, key = { it.id }) { mensaje ->
                val propio = mensaje.idUsuario == uiState.idUsuario
                Box(Modifier.fillMaxWidth(), contentAlignment = if (propio) Alignment.CenterEnd else Alignment.CenterStart) {
                    Surface(
                        shape = RoundedCornerShape(15.dp), color = if (propio) Azul else Color.White,
                        contentColor = if (propio) Color.White else Tinta
                    ) {
                        Column(
                            Modifier.widthIn(max = 285.dp).padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(mensaje.contenido, style = MaterialTheme.typography.bodyMedium)
                            Row(Modifier.align(Alignment.End), verticalAlignment = Alignment.CenterVertically) {
                                Text(hora(mensaje.fechaEnvio), color = if (propio) AzulSuave else Gris, style = MaterialTheme.typography.labelSmall)
                                if (propio && mensaje.estado == "leido") {
                                    Icon(Icons.Outlined.DoneAll, "Leído", Modifier.padding(start = 3.dp).size(14.dp), tint = AzulSuave)
                                }
                            }
                        }
                    }
                }
            }
        }
        Surface(color = Color.White, shadowElevation = 4.dp) {
            Column(Modifier.fillMaxWidth().navigationBarsPadding().padding(9.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (uiState.texto.isBlank()) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("¿Sigue disponible?", "¿Puedo visitarlo?", "¿Pide depósito?").forEach { sugerencia ->
                            Pildora(sugerencia, false) { viewModel.usarSugerencia(sugerencia) }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Campo("", uiState.texto, viewModel::onTextoChange, Modifier.weight(1f), "Escribe un mensaje", habilitado = !uiState.enviando)
                    FilledIconButton(viewModel::enviar, enabled = uiState.texto.isNotBlank() && !uiState.enviando) {
                        Icon(Icons.AutoMirrored.Outlined.Send, "Enviar mensaje")
                    }
                }
            }
        }
    }
}
