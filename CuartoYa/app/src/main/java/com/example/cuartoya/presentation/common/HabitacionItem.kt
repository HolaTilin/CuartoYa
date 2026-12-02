package com.example.cuartoya.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.domain.model.Habitacion
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulClaro
import com.example.cuartoya.ui.theme.Coral
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.TintaSuave
import com.example.cuartoya.ui.theme.Verde

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HabitacionItem(habitacion: Habitacion, favorito: Boolean, abrir: () -> Unit, alternar: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Box(Modifier.fillMaxWidth().aspectRatio(1.65f).clickable(onClick = abrir)) {
            Foto(habitacion.fotoPrincipal, habitacion.titulo, Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.TopStart).padding(12.dp)) {
                Etiqueta(
                    EstadoHabitacion.titulo(habitacion.estado),
                    if (habitacion.disponible) Verde else Coral, if (habitacion.disponible) Color.White else Rojo
                )
            }
            FavoritoBoton(favorito, alternar, Modifier.align(Alignment.TopEnd).padding(9.dp))
        }
        Column(Modifier.padding(15.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                habitacion.titulo, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.titleMedium,
                maxLines = 2, overflow = TextOverflow.Ellipsis
            )
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Icon(Icons.Outlined.Place, null, Modifier.size(16.dp), tint = AzulClaro)
                Text(
                    habitacion.direccion, Modifier.weight(1f), color = TintaSuave,
                    style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                habitacion.calificacionPromedio?.let { promedio ->
                    Icon(Icons.Filled.Star, null, Modifier.size(15.dp), tint = Color(0xFFF5A623))
                    Text("$promedio (${habitacion.totalResenas})", style = MaterialTheme.typography.labelMedium)
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(5.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                habitacion.caracteristicas.take(4).forEach { Etiqueta(it.nombre) }
            }
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Precio(habitacion.precio, Modifier.weight(1f))
                BotonPrincipal("Ver detalles", abrir)
            }
        }
    }
}

@Composable
fun Precio(precio: Double, modifier: Modifier = Modifier) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(formatearSoles(precio), color = Azul, fontSize = 21.sp, fontWeight = FontWeight.Bold, maxLines = 1)
        Text("al mes", color = TintaSuave, style = MaterialTheme.typography.labelSmall)
    }
}

@Composable
fun FavoritoBoton(favorito: Boolean, alternar: () -> Unit, modifier: Modifier = Modifier) {
    IconButton(alternar, modifier.clip(CircleShape).background(Color.White.copy(alpha = .95f))) {
        Icon(
            if (favorito) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            if (favorito) "Quitar de favoritos" else "Guardar en favoritos",
            tint = if (favorito) Rojo else TintaSuave
        )
    }
}
