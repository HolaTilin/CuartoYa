package com.example.cuartoya.presentation.screens.visitas

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Event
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
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.EstadoVisita
import com.example.cuartoya.domain.model.Visita
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.presentation.common.fechaVisitaTexto
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Coral
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.TintaSuave
import com.example.cuartoya.ui.theme.Verde

@Composable
fun VisitasScreen(onDetalle: (String) -> Unit, viewModel: VisitasViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    if (uiState.estaCargando) {
        CargandoScreen()
        return
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        if (uiState.visitas.isEmpty()) item {
            Vacio("Sin visitas", "Cuando solicites o recibas una visita aparecerá aquí.", Icons.Outlined.Event)
        }
        if (uiState.recibidas.isNotEmpty()) {
            item { Subtitulo("Solicitudes recibidas") }
            items(uiState.recibidas, key = { it.id }) { visita ->
                FilaVisita(visita, uiState.habitaciones[visita.idHabitacion]?.titulo, true, onDetalle, viewModel::cambiarEstado)
            }
        }
        if (uiState.solicitadas.isNotEmpty()) {
            item { Subtitulo("Mis solicitudes") }
            items(uiState.solicitadas, key = { it.id }) { visita ->
                FilaVisita(visita, uiState.habitaciones[visita.idHabitacion]?.titulo, false, onDetalle, viewModel::cambiarEstado)
            }
        }
    }
}

@Composable
private fun FilaVisita(
    visita: Visita,
    titulo: String?,
    recibida: Boolean,
    onDetalle: (String) -> Unit,
    cambiarEstado: (String, String) -> Unit
) {
    val (fondo, tinta) = when (visita.estado) {
        EstadoVisita.CONFIRMADA -> Verde to Color.White
        EstadoVisita.CANCELADA -> Coral to Rojo
        else -> AzulSuave to TintaSuave
    }
    Tarjeta {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(titulo ?: "Habitación", fontWeight = FontWeight.Bold)
                TextoSecundario(fechaVisitaTexto(visita.fechaVisita, visita.horaVisita))
            }
            Etiqueta(EstadoVisita.titulo(visita.estado), fondo, tinta)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            TextButton({ onDetalle(visita.idHabitacion) }) { Text("Ver cuarto") }
            if (visita.estado == EstadoVisita.PENDIENTE) {
                if (recibida) TextButton({ cambiarEstado(visita.id, EstadoVisita.CONFIRMADA) }) { Text("Confirmar", color = Verde) }
                TextButton({ cambiarEstado(visita.id, EstadoVisita.CANCELADA) }) {
                    Text(if (recibida) "Rechazar" else "Cancelar", color = Rojo)
                }
            }
        }
    }
}
