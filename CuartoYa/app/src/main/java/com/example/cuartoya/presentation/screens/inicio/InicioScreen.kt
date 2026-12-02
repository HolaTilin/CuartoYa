package com.example.cuartoya.presentation.screens.inicio

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Map
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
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
import com.example.cuartoya.domain.model.Filtros
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Orden
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.HabitacionItem
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.Selector
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.Verde

@Composable
fun InicioScreen(
    onDetalle: (String) -> Unit,
    onFiltros: () -> Unit,
    onMapa: () -> Unit,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val inicioState by viewModel.inicioState.collectAsState()
    val filtros = inicioState.filtros

    LaunchedEffect(Unit) {
        viewModel.cargarHabitaciones()
    }

    if (inicioState.estaCargando) {
        CargandoScreen()
        return
    }

    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 15.dp, end = 15.dp, top = 12.dp, bottom = 18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Hola, ${inicioState.nombreUsuario}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        }
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Campo(
                    "", filtros.consulta, viewModel::buscar, Modifier.weight(1f), "Zona, dirección o precio",
                    Icons.Outlined.Search,
                    alFinal = if (filtros.consulta.isNotEmpty()) ({
                        IconButton({ viewModel.buscar("") }) { Icon(Icons.Outlined.Close, "Limpiar búsqueda") }
                    }) else null
                )
                FilledIconButton(
                    onFiltros, shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = Azul)
                ) {
                    BadgedBox(badge = { if (filtros.activos > 0) Badge(containerColor = Verde) }) {
                        Icon(Icons.Outlined.Tune, "Filtros de búsqueda")
                    }
                }
                FilledIconButton(
                    onMapa, shape = CircleShape,
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.White, contentColor = Azul)
                ) {
                    Icon(Icons.Outlined.Map, "Ver mapa")
                }
            }
        }
        item {
            Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Pildora("Todo", filtros.activos == 0) {
                    viewModel.aplicar(Filtros(consulta = filtros.consulta, orden = filtros.orden))
                }
                Pildora("Hasta S/ 800", filtros.maximo == 800) {
                    viewModel.aplicar(filtros.copy(maximo = if (filtros.maximo == 800) null else 800))
                }
                inicioState.caracteristicasRapidas.forEach { caracteristica ->
                    val activa = caracteristica.id in filtros.caracteristicas
                    Pildora(caracteristica.nombre, activa) {
                        viewModel.aplicar(
                            filtros.copy(
                                caracteristicas = if (activa) filtros.caracteristicas - caracteristica.id
                                else filtros.caracteristicas + caracteristica.id
                            )
                        )
                    }
                }
            }
        }
        item {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                Column(Modifier.weight(1.25f)) {
                    Text("Cuartos disponibles para ti", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    val total = inicioState.resultados.size
                    TextoSecundario("$total ${if (total == 1) "resultado encontrado" else "resultados encontrados"}")
                }
                Selector(filtros.orden, Orden.entries, Orden::titulo, { viewModel.aplicar(filtros.copy(orden = it)) }, Modifier.weight(.85f))
            }
        }
        if (inicioState.resultados.isEmpty()) {
            item {
                Vacio("No encontramos cuartos", "Prueba con otra búsqueda o ajusta tus filtros.", Icons.Outlined.Search) {
                    TextButton({ viewModel.aplicar(Filtros()) }) { Text("Restablecer búsqueda") }
                }
            }
        }
        items(inicioState.resultados, key = Habitacion::id) { habitacion ->
            HabitacionItem(
                habitacion, habitacion.id in inicioState.favoritos,
                { onDetalle(habitacion.id) }, { viewModel.alternarFavorito(habitacion.id) }
            )
        }
    }
}
