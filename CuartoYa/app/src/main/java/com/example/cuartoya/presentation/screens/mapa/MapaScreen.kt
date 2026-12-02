package com.example.cuartoya.presentation.screens.mapa

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.automirrored.outlined.List
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.MyLocation
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.Coordenadas
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.domain.model.Ubicacion
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.FavoritoBoton
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.MapaOsm
import com.example.cuartoya.presentation.common.PuntoMapa
import com.example.cuartoya.presentation.common.Precio
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.formatearSoles
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulSuave
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView

@Composable
fun MapaScreen(
    onVolver: () -> Unit,
    onLista: () -> Unit,
    onFiltros: () -> Unit,
    onDetalle: (String) -> Unit,
    onConversacion: (String) -> Unit,
    viewModel: MapaViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    var vista by remember { mutableStateOf<MapView?>(null) }
    val campus = Ubicacion.CAMPUS
    val puntos = remember(uiState.habitaciones) { puntosMapa(uiState.habitaciones) }
    val centro = puntos.firstOrNull { it.id == viewModel.idInicial }?.coordenadas ?: campus
    val actual = uiState.actual

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    LaunchedEffect(puntos.isNotEmpty()) {
        val destino = puntos.firstOrNull { it.id == viewModel.idInicial }?.coordenadas
        if (destino != null) vista?.controller?.animateTo(GeoPoint(destino.latitud, destino.longitud), 16.0, 600L)
    }

    Box(Modifier.fillMaxSize().background(AzulSuave)) {
        MapaOsm(
            puntos = puntos + PuntoMapa("campus", campus, "Campus de referencia", esCampus = true),
            centro = centro,
            modifier = Modifier.fillMaxSize(),
            zoom = if (viewModel.idInicial != null) 16.0 else 14.0,
            seleccionado = actual?.id,
            alSeleccionar = viewModel::seleccionar,
            alCrear = { vista = it }
        )
        Surface(
            Modifier.align(Alignment.TopCenter).statusBarsPadding().padding(13.dp).fillMaxWidth(),
            color = Color.White, shape = RoundedCornerShape(14.dp), shadowElevation = 3.dp
        ) {
            Row(Modifier.padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconButton(onVolver) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
                Icon(Icons.Outlined.School, null, tint = Azul)
                Text("Alojamientos en Perú", Modifier.weight(1f).padding(start = 7.dp), fontWeight = FontWeight.SemiBold)
                IconButton(onFiltros) { Icon(Icons.Outlined.Tune, "Filtros de búsqueda", tint = Azul) }
            }
        }
        Column(
            Modifier.align(Alignment.BottomCenter).navigationBarsPadding().padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FilledTonalIconButton({ vista?.controller?.zoomIn() }) { Icon(Icons.Outlined.Add, "Acercar mapa") }
                FilledTonalIconButton({ vista?.controller?.zoomOut() }) { Icon(Icons.Outlined.Remove, "Alejar mapa") }
                FilledTonalIconButton({
                    vista?.controller?.animateTo(GeoPoint(campus.latitud, campus.longitud), 14.0, 600L)
                }) { Icon(Icons.Outlined.MyLocation, "Centrar en el campus") }
                FilledTonalButton(onLista) {
                    Icon(Icons.AutoMirrored.Outlined.List, null)
                    Spacer(Modifier.width(4.dp))
                    Text("Lista")
                }
            }
            if (actual != null) {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Foto(actual.fotoPrincipal, null, Modifier.size(76.dp).clip(RoundedCornerShape(10.dp)))
                        Column(Modifier.weight(1f)) {
                            Text(actual.titulo, fontWeight = FontWeight.Bold, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            TextoSecundario(actual.direccion)
                            Precio(actual.precio)
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalAlignment = Alignment.CenterVertically) {
                        BotonPrincipal("Ver detalles", { onDetalle(actual.id) }, Modifier.weight(1f))
                        FilledTonalIconButton({ viewModel.contactar(actual.id, onConversacion) }) {
                            Icon(Icons.Outlined.ChatBubbleOutline, "Contactar arrendador")
                        }
                        FavoritoBoton(actual.id in uiState.favoritos, { viewModel.alternarFavorito(actual.id) })
                    }
                }
            } else if (!uiState.estaCargando) {
                Tarjeta { TextoSecundario("No hay cuartos que coincidan con los filtros.") }
            }
        }
    }
}

private fun puntosMapa(habitaciones: List<Habitacion>): List<PuntoMapa> =
    habitaciones.groupBy { it.coordenadas ?: Ubicacion.CAMPUS }.flatMap { (base, grupo) ->
        grupo.mapIndexed { indice, habitacion ->
            val separacion = 0.0009 * indice
            PuntoMapa(habitacion.id, Coordenadas(base.latitud - separacion, base.longitud + separacion), formatearSoles(habitacion.precio))
        }
    }
