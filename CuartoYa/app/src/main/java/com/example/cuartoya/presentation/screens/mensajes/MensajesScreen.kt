package com.example.cuartoya.presentation.screens.mensajes

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.presentation.common.hora
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Gris
import com.example.cuartoya.ui.theme.Menta
import com.example.cuartoya.ui.theme.Tinta
import com.example.cuartoya.ui.theme.TintaSuave
import com.example.cuartoya.ui.theme.Verde

@Composable
fun MensajesScreen(
    onConversacion: (String) -> Unit,
    onExplorar: () -> Unit,
    viewModel: MensajesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    if (uiState.estaCargando) {
        CargandoScreen()
        return
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Titulo("Mensajes")
                if (uiState.totalNoLeidos > 0) {
                    Etiqueta("${uiState.totalNoLeidos} ${if (uiState.totalNoLeidos == 1) "nuevo" else "nuevos"}", Menta, Verde)
                }
            }
        }
        item {
            Campo("", uiState.consulta, viewModel::onConsultaChange, placeholder = "Buscar por cuarto o mensaje", icono = Icons.Outlined.Search)
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pildora("Todos", !uiState.soloNoLeidos) { viewModel.onSoloNoLeidosChange(false) }
                Pildora("No leídos", uiState.soloNoLeidos) { viewModel.onSoloNoLeidosChange(true) }
            }
        }
        if (uiState.visibles.isEmpty()) item {
            Vacio("No hay mensajes aquí", "Explora habitaciones y ponte en contacto con los arrendadores.", Icons.Outlined.ChatBubbleOutline) {
                TextButton(onExplorar) { Text("Explorar cuartos") }
            }
        }
        items(uiState.visibles, key = { it.id }) { chat ->
            val ultimo = chat.ultimoMensaje
            Surface(onClick = { onConversacion(chat.id) }, shape = RoundedCornerShape(17.dp), color = Color.White, shadowElevation = 1.dp) {
                Row(
                    Modifier.fillMaxWidth().padding(13.dp), verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(Modifier.size(48.dp), shape = CircleShape, color = AzulSuave) {
                        Icon(Icons.Outlined.ChatBubbleOutline, null, Modifier.padding(12.dp), tint = Azul)
                    }
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                chat.tituloHabitacion.ifBlank { "Conversación" }, Modifier.weight(1f),
                                style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold,
                                maxLines = 1, overflow = TextOverflow.Ellipsis
                            )
                            if (ultimo != null) Text(hora(ultimo.fechaEnvio), style = MaterialTheme.typography.labelSmall, color = Gris)
                        }
                        Text(
                            ultimo?.contenido ?: "Conversación nueva", maxLines = 1, overflow = TextOverflow.Ellipsis,
                            color = if (chat.noLeidos > 0) Tinta else TintaSuave,
                            fontWeight = if (chat.noLeidos > 0) FontWeight.SemiBold else FontWeight.Normal
                        )
                    }
                    if (chat.noLeidos > 0) Badge(containerColor = Azul) { Text(chat.noLeidos.toString()) }
                }
            }
        }
    }
}
