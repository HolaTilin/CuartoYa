package com.example.cuartoya.presentation.screens.detalle

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.RateReview
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.domain.model.TipoUsuario
import com.example.cuartoya.domain.model.Ubicacion
import com.example.cuartoya.presentation.common.Avatar
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Estrellas
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.FavoritoBoton
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.MapaOsm
import com.example.cuartoya.presentation.common.Precio
import com.example.cuartoya.presentation.common.PuntoMapa
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.presentation.common.Vacio
import com.example.cuartoya.presentation.common.fechaCorta
import com.example.cuartoya.presentation.common.formatearSoles
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Coral
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.Verde
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DetalleScreen(
    onMapa: (String) -> Unit,
    onConversacion: (String) -> Unit,
    onEditar: ((String) -> Unit)?,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = hiltViewModel()
) {
    val detalleState by viewModel.detalleState.collectAsState()
    val contexto = LocalContext.current

    LaunchedEffect(Unit) {
        viewModel.cargarHabitacion()
    }

    if (detalleState.estaCargando) {
        CargandoScreen()
        return
    }

    val habitacion = detalleState.habitacion
    if (habitacion == null) {
        Vacio("Contenido no disponible", "Esta publicación ya no se puede abrir.", Icons.Outlined.Apartment) {
            TextButton(onVolver) { Text("Volver") }
        }
        return
    }

    val galeria = rememberPagerState { maxOf(1, habitacion.imagenes.size) }
    val coordenadas = habitacion.coordenadas ?: Ubicacion.CAMPUS
    val pedirVisita = {
        val ahora = Calendar.getInstance()
        DatePickerDialog(contexto, { _, anio, mes, dia ->
            TimePickerDialog(contexto, { _, horaDia, minuto ->
                val fecha = String.format(Locale.US, "%04d-%02d-%02d", anio, mes + 1, dia)
                val hora = String.format(Locale.US, "%02d:%02d", horaDia, minuto)
                viewModel.solicitarVisita(fecha, hora)
            }, 16, 0, true).show()
        }, ahora.get(Calendar.YEAR), ahora.get(Calendar.MONTH), ahora.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = ahora.timeInMillis
        }.show()
    }

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(13.dp)) {
            Box(Modifier.fillMaxWidth().aspectRatio(1.45f)) {
                HorizontalPager(galeria, Modifier.fillMaxSize()) { pagina ->
                    Foto(habitacion.imagenes.getOrNull(pagina)?.urlImagen, "Foto ${pagina + 1} de ${habitacion.titulo}", Modifier.fillMaxSize())
                }
                Box(Modifier.align(Alignment.TopStart).padding(12.dp)) {
                    Etiqueta(
                        EstadoHabitacion.titulo(habitacion.estado),
                        if (habitacion.disponible) Verde else Coral, if (habitacion.disponible) Color.White else Rojo
                    )
                }
                if (habitacion.imagenes.size > 1) {
                    Box(Modifier.align(Alignment.BottomEnd).padding(12.dp)) {
                        Etiqueta("${galeria.currentPage + 1} / ${habitacion.imagenes.size}", Color.White, Azul)
                    }
                }
            }
            Column(Modifier.padding(horizontal = 15.dp), verticalArrangement = Arrangement.spacedBy(13.dp)) {
                Titulo(habitacion.titulo)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Precio(habitacion.precio, Modifier.weight(1f))
                    habitacion.calificacionPromedio?.let { promedio ->
                        Estrellas(promedio.toInt())
                        Text(" $promedio (${habitacion.totalResenas})")
                    }
                }
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                        Icon(Icons.Outlined.Place, null, tint = Azul)
                        Column(Modifier.weight(1f)) {
                            Subtitulo("Ubicación")
                            TextoSecundario(habitacion.direccion)
                        }
                        TextButton({
                            val uri = Uri.parse("https://www.google.com/maps/dir/?api=1&destination=${coordenadas.latitud},${coordenadas.longitud}")
                            runCatching { contexto.startActivity(Intent(Intent.ACTION_VIEW, uri)) }
                        }) { Text("Ver ruta") }
                    }
                    Surface(shape = RoundedCornerShape(12.dp)) {
                        Box(Modifier.fillMaxWidth().height(150.dp)) {
                            MapaOsm(
                                puntos = listOf(PuntoMapa(habitacion.id, coordenadas, formatearSoles(habitacion.precio))),
                                centro = coordenadas,
                                modifier = Modifier.fillMaxSize(),
                                zoom = 16.0,
                                seleccionado = habitacion.id,
                                interactivo = false
                            )
                            Box(Modifier.matchParentSize().clickable { onMapa(habitacion.id) })
                            Box(Modifier.align(Alignment.BottomEnd).padding(8.dp)) { Etiqueta("Explorar zona", Azul, Color.White) }
                        }
                    }
                }
                Tarjeta {
                    Subtitulo("Sobre la habitación")
                    TextoSecundario(habitacion.descripcion)
                    TextoSecundario("Publicado el ${fechaCorta(habitacion.fechaPublicacion)}")
                }
                Tarjeta {
                    Subtitulo("Servicios y normas")
                    if (habitacion.caracteristicas.isEmpty()) TextoSecundario("Consulta los servicios con el arrendador.")
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        habitacion.caracteristicas.forEach { Etiqueta(it.nombre) }
                    }
                }
                detalleState.propietario?.let { propietario ->
                    Tarjeta {
                        Subtitulo("Arrendador")
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Avatar(propietario.fotoPerfil, propietario.nombreCompleto, Modifier.size(52.dp))
                            Column(Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(propietario.nombreCompleto, fontWeight = FontWeight.Bold)
                                    if (propietario.verificado) Icon(Icons.Outlined.Verified, "Verificado", Modifier.size(17.dp), tint = Verde)
                                }
                                TextoSecundario(TipoUsuario.titulo(propietario.tipoUsuario))
                            }
                        }
                        if (propietario.biografia.isNotBlank()) TextoSecundario(propietario.biografia)
                    }
                }
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Subtitulo("Reseñas (${detalleState.resenas.size})", Modifier.weight(1f))
                        if (!detalleState.esPropia && !detalleState.yaResenada) {
                            TextButton({ viewModel.mostrarResena(true) }) {
                                Icon(Icons.Outlined.RateReview, null, Modifier.size(18.dp))
                                Text(" Escribir")
                            }
                        }
                    }
                    if (detalleState.resenas.isEmpty()) TextoSecundario("Aún no hay reseñas para esta habitación.")
                    detalleState.resenas.forEachIndexed { indice, resena ->
                        if (indice > 0) HorizontalDivider(color = AzulSuave)
                        val autor = detalleState.autoresResenas[resena.idUsuario]
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Avatar(autor?.fotoPerfil, autor?.nombre ?: "Usuario", Modifier.size(34.dp))
                            Column(Modifier.weight(1f)) {
                                Text(autor?.nombreCompleto ?: "Usuario", fontWeight = FontWeight.SemiBold)
                                Estrellas(resena.calificacion)
                            }
                            TextoSecundario(fechaCorta(resena.fecha))
                        }
                        if (resena.comentario.isNotBlank()) TextoSecundario(resena.comentario)
                    }
                }
            }
        }
        Surface(color = Color.White, shadowElevation = 4.dp) {
            Row(
                Modifier.fillMaxWidth().navigationBarsPadding().padding(11.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (detalleState.esPropia) {
                    if (onEditar != null) {
                        BotonPrincipal("Editar publicación", { onEditar(habitacion.id) }, Modifier.weight(1f), icono = Icons.Outlined.Edit)
                    }
                } else {
                    FavoritoBoton(detalleState.esFavorito, viewModel::alternarFavorito)
                    FilledTonalIconButton({ viewModel.contactar(onConversacion) }, enabled = !detalleState.procesando) {
                        Icon(Icons.Outlined.ChatBubbleOutline, "Contactar al arrendador")
                    }
                    BotonPrincipal(
                        "Solicitar visita", pedirVisita, Modifier.weight(1f),
                        habitacion.disponible && !detalleState.procesando, Icons.Outlined.Event
                    )
                }
            }
        }
    }

    if (detalleState.mostrarResena) {
        DialogoResena(detalleState.procesando, { viewModel.mostrarResena(false) }, viewModel::publicarResena)
    }
}

@Composable
private fun DialogoResena(procesando: Boolean, cerrar: () -> Unit, publicar: (Int, String) -> Unit) {
    var calificacion by remember { mutableIntStateOf(5) }
    var comentario by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("Tu reseña") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Estrellas(calificacion, alCambiar = { calificacion = it })
                Campo("Comentario", comentario, { comentario = it.take(500) }, placeholder = "¿Cómo fue tu experiencia?", lineas = 3)
            }
        },
        confirmButton = { TextButton({ publicar(calificacion, comentario) }, enabled = !procesando) { Text("Publicar") } },
        dismissButton = { OutlinedButton(cerrar) { Text("Cancelar") } }
    )
}
