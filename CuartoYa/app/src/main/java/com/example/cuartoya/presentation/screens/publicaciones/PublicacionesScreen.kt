package com.example.cuartoya.presentation.screens.publicaciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.Precio
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.ui.theme.Coral
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.Verde

@Composable
fun PublicacionesScreen(
    onNueva: () -> Unit,
    onDetalle: (String) -> Unit,
    onEditar: (String) -> Unit,
    viewModel: PublicacionesViewModel = hiltViewModel()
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
        item { BotonPrincipal("Publicar otro cuarto", onNueva, Modifier.fillMaxWidth(), icono = Icons.Outlined.Add) }
        if (uiState.habitaciones.isEmpty()) item {
            Vacio("Sin publicaciones", "Publica tu primer cuarto para que los estudiantes puedan encontrarlo.", Icons.Outlined.Home)
        }
        items(uiState.habitaciones, key = { it.id }) { habitacion ->
            Tarjeta(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Foto(habitacion.fotoPrincipal, null, Modifier.size(72.dp).clip(RoundedCornerShape(10.dp)))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(habitacion.titulo, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                        Precio(habitacion.precio)
                        Etiqueta(
                            EstadoHabitacion.titulo(habitacion.estado),
                            if (habitacion.disponible) Verde else Coral, if (habitacion.disponible) Color.White else Rojo
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton({ onDetalle(habitacion.id) }, Modifier.weight(1f)) { Text("Ver anuncio") }
                    IconButton({ onEditar(habitacion.id) }) { Icon(Icons.Outlined.Edit, "Editar") }
                    IconButton({ viewModel.alternarPausa(habitacion) }) {
                        Icon(
                            if (habitacion.disponible) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                            if (habitacion.disponible) "Pausar" else "Activar"
                        )
                    }
                    IconButton({ viewModel.pedirEliminar(habitacion) }) { Icon(Icons.Outlined.DeleteOutline, "Eliminar", tint = Rojo) }
                }
            }
        }
    }

    uiState.porEliminar?.let { habitacion ->
        AlertDialog(
            onDismissRequest = { viewModel.pedirEliminar(null) },
            title = { Text("¿Eliminar publicación?") },
            text = { Text("Se eliminará \"${habitacion.titulo}\" con sus fotos y características.") },
            confirmButton = { TextButton(viewModel::confirmarEliminar) { Text("Eliminar", color = Rojo) } },
            dismissButton = { TextButton({ viewModel.pedirEliminar(null) }) { Text("Cancelar") } }
        )
    }
}
