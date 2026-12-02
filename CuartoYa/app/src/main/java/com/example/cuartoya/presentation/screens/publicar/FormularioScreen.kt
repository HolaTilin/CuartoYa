package com.example.cuartoya.presentation.screens.publicar

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Place
import androidx.compose.material.icons.outlined.Publish
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.Coordenadas
import com.example.cuartoya.domain.model.EstadoHabitacion
import com.example.cuartoya.domain.model.Ubicacion
import com.example.cuartoya.presentation.common.BotonPrincipal
import com.example.cuartoya.presentation.common.Campo
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.presentation.common.MapaOsm
import com.example.cuartoya.presentation.common.Pildora
import com.example.cuartoya.presentation.common.PuntoMapa
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.presentation.common.Titulo
import com.example.cuartoya.presentation.screens.filtros.OpcionMarcable
import com.example.cuartoya.ui.theme.Azul

@Composable
fun FormularioScreen(onExito: () -> Unit, viewModel: FormViewModel = hiltViewModel()) {
    val formState by viewModel.formState.collectAsState()
    val selectorFotos = rememberLauncherForActivityResult(ActivityResultContracts.GetMultipleContents()) { seleccion ->
        if (seleccion.isNotEmpty()) viewModel.agregarImagenes(seleccion.distinct().map { it.toString() })
    }

    if (formState.estaCargando) {
        CargandoScreen()
        return
    }

    Column(Modifier.fillMaxSize().imePadding()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Titulo(if (formState.estaEditando) "Editar publicación" else "Publicar cuarto en renta")
            TextoSecundario("Completa los datos y marca la ubicación del cuarto. Las fotos son opcionales.")
            Tarjeta {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Subtitulo("Fotos de la habitación", Modifier.weight(1f))
                    Etiqueta("${formState.imagenes.size} de 6")
                }
                if (formState.imagenes.isNotEmpty() || formState.subiendoFotos > 0) {
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        formState.imagenes.forEachIndexed { indice, url ->
                            Box(Modifier.size(width = 102.dp, height = 84.dp).clip(RoundedCornerShape(10.dp))) {
                                Foto(url, "Foto ${indice + 1}", Modifier.fillMaxSize())
                                FilledTonalIconButton({ viewModel.quitarImagen(url) }, Modifier.align(Alignment.TopEnd).size(32.dp)) {
                                    Icon(Icons.Outlined.Close, "Quitar foto ${indice + 1}", Modifier.size(16.dp))
                                }
                                if (indice == 0) Box(Modifier.align(Alignment.BottomStart).padding(4.dp)) {
                                    Etiqueta("Principal", Azul, Color.White)
                                }
                            }
                        }
                        repeat(formState.subiendoFotos) {
                            Box(Modifier.size(width = 102.dp, height = 84.dp), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(Modifier.size(28.dp))
                            }
                        }
                    }
                }
                OutlinedButton(
                    { selectorFotos.launch("image/*") }, Modifier.fillMaxWidth(),
                    enabled = formState.imagenes.size < 6, shape = RoundedCornerShape(11.dp)
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, null)
                    Spacer(Modifier.width(7.dp))
                    Text(if (formState.imagenes.isEmpty()) "Subir fotos del cuarto" else "Agregar fotos")
                }
            }
            Tarjeta {
                Campo("Título de la publicación", formState.titulo, viewModel::onTituloChange,
                    placeholder = "Ej. Habitación cerca de la universidad")
                Campo("Descripción detallada", formState.descripcion, viewModel::onDescripcionChange,
                    placeholder = "Describe el espacio y las condiciones", lineas = 4)
                Campo("Precio mensual (S/)", formState.precio, viewModel::onPrecioChange, placeholder = "650",
                    opciones = KeyboardOptions(keyboardType = KeyboardType.Number))
                if (formState.estaEditando) {
                    Subtitulo("Estado")
                    Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(EstadoHabitacion.DISPONIBLE, EstadoHabitacion.PAUSADA, EstadoHabitacion.OCUPADA).forEach { estado ->
                            Pildora(EstadoHabitacion.titulo(estado), formState.estado == estado) { viewModel.onEstadoChange(estado) }
                        }
                    }
                }
            }
            Tarjeta {
                Subtitulo("Ubicación del inmueble")
                Campo("Dirección", formState.direccion, viewModel::onDireccionChange,
                    placeholder = "Calle, número y distrito", icono = Icons.Outlined.Place)
                TextButton({ viewModel.mostrarMapa(true) }) {
                    Icon(Icons.Outlined.Place, null)
                    Spacer(Modifier.width(5.dp))
                    Text(if (formState.coordenadas == null) "Marca la ubicación en Perú" else "Cambiar punto en el mapa")
                }
                formState.coordenadas?.let { TextoSecundario("Punto marcado: %.5f, %.5f".format(it.latitud, it.longitud)) }
            }
            Tarjeta {
                Subtitulo("Servicios y normas")
                if (formState.caracteristicas.isEmpty()) TextoSecundario("No hay características registradas.")
                formState.caracteristicas.forEach { caracteristica ->
                    OpcionMarcable(caracteristica.nombre, caracteristica.id in formState.seleccionadas) {
                        viewModel.alternarCaracteristica(caracteristica.id)
                    }
                }
            }
        }
        Surface(color = Color.White, shadowElevation = 4.dp) {
            Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                formState.avisoValidacion?.let { TextoSecundario(it) }
                BotonPrincipal(
                    when {
                        formState.guardando -> "Guardando..."
                        formState.estaEditando -> "Guardar cambios"
                        else -> "Publicar habitación"
                    },
                    { viewModel.guardar(onExito) }, Modifier.fillMaxWidth(), formState.valido, Icons.Outlined.Publish
                )
            }
        }
    }

    if (formState.mostrarMapa) {
        DialogoUbicacion(formState.coordenadas, { viewModel.mostrarMapa(false) }, viewModel::onCoordenadasChange)
    }
}

@Composable
private fun DialogoUbicacion(inicial: Coordenadas?, cerrar: () -> Unit, guardar: (Coordenadas?) -> Unit) {
    var punto by remember { mutableStateOf(inicial ?: Ubicacion.CAMPUS) }
    AlertDialog(
        onDismissRequest = cerrar,
        title = { Text("Toca el mapa para marcar el cuarto") },
        text = {
            Box(Modifier.fillMaxWidth().height(320.dp).clip(RoundedCornerShape(12.dp))) {
                MapaOsm(
                    puntos = listOf(PuntoMapa("pin", punto, "Aquí")),
                    centro = punto,
                    modifier = Modifier.fillMaxSize(),
                    zoom = 16.0,
                    seleccionado = "pin",
                    alTocarMapa = { punto = it }
                )
            }
        },
        confirmButton = { TextButton({ guardar(punto) }) { Text("Guardar punto") } },
        dismissButton = {
            if (inicial != null) TextButton({ guardar(null) }) { Text("Quitar punto") }
            else TextButton(cerrar) { Text("Cancelar") }
        }
    )
}
