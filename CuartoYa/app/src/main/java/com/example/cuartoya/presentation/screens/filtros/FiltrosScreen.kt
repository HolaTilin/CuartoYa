package com.example.cuartoya.presentation.screens.filtros

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.Orden
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.Selector
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario

@Composable
fun FiltrosScreen(onAplicado: () -> Unit, viewModel: FiltrosViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    val numeros = KeyboardOptions(keyboardType = KeyboardType.Number)
    Column(Modifier.fillMaxSize().imePadding()) {
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Subtitulo("Precio mensual (S/)", Modifier.weight(1f))
                    TextButton(viewModel::limpiar) { Text("Limpiar todo") }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Campo("Mínimo", uiState.minimo, viewModel::onMinimoChange, Modifier.weight(1f), "0", opciones = numeros)
                    Campo("Máximo", uiState.maximo, viewModel::onMaximoChange, Modifier.weight(1f), "Sin límite", opciones = numeros)
                }
            }
            Tarjeta {
                Subtitulo("Servicios y normas")
                if (uiState.caracteristicas.isEmpty()) {
                    TextoSecundario(if (uiState.estaCargando) "Cargando características..." else "No hay características registradas.")
                }
                uiState.caracteristicas.forEach { caracteristica ->
                    OpcionMarcable(caracteristica.nombre, caracteristica.id in uiState.filtros.caracteristicas) {
                        viewModel.alternarCaracteristica(caracteristica.id)
                    }
                }
            }
            Tarjeta {
                Selector(uiState.filtros.orden, Orden.entries, Orden::titulo, viewModel::onOrdenChange, etiqueta = "Ordenar por")
            }
        }
        Surface(color = Color.White, shadowElevation = 4.dp) {
            BotonPrincipal(
                "Ver ${uiState.totalResultados} ${if (uiState.totalResultados == 1) "resultado" else "resultados"}",
                { viewModel.aplicar(onAplicado) }, Modifier.fillMaxWidth().padding(11.dp)
            )
        }
    }
}

@Composable
fun OpcionMarcable(titulo: String, marcado: Boolean, alternar: () -> Unit) {
    Surface(onClick = alternar, shape = RoundedCornerShape(10.dp), color = Color.White) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Checkbox(marcado, { alternar() })
            Text(titulo, style = MaterialTheme.typography.bodyLarge)
        }
    }
}
