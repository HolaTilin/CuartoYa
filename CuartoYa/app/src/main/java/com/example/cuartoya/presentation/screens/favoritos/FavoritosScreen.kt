package com.example.cuartoya.presentation.screens.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.HabitacionItem
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.presentation.common.Vacio

@Composable
fun FavoritosScreen(
    onDetalle: (String) -> Unit,
    onExplorar: () -> Unit,
    viewModel: FavoritosViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    if (uiState.estaCargando) {
        CargandoScreen()
        return
    }

    LazyColumn(Modifier.fillMaxSize(), contentPadding = PaddingValues(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        item {
            Column {
                Titulo("Favoritos")
                TextoSecundario("${uiState.favoritos.size} cuartos guardados")
            }
        }
        if (uiState.favoritos.isEmpty()) item {
            Vacio("Aún no tienes favoritos", "Toca el corazón de un cuarto para guardarlo aquí.", Icons.Outlined.FavoriteBorder) {
                TextButton(onExplorar) { Text("Explorar cuartos") }
            }
        }
        items(uiState.favoritos, key = { it.id }) { favorito ->
            val habitacion = favorito.habitacion ?: return@items
            HabitacionItem(habitacion, true, { onDetalle(habitacion.id) }, { viewModel.quitar(habitacion.id) })
        }
    }
}
