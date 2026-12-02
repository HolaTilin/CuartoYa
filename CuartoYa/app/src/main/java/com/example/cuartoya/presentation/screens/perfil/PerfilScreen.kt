package com.example.cuartoya.presentation.screens.perfil

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.ManageAccounts
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.cuartoya.domain.model.TipoUsuario
import com.example.cuartoya.presentation.common.Avatar
import com.example.cuartoya.presentation.common.CargandoScreen
import com.example.cuartoya.presentation.common.Etiqueta
import com.example.cuartoya.presentation.common.Subtitulo
import com.example.cuartoya.presentation.common.Tarjeta
import com.example.cuartoya.presentation.common.TextoSecundario
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Coral
import com.example.cuartoya.ui.theme.Gris
import com.example.cuartoya.ui.theme.Menta
import com.example.cuartoya.ui.theme.Panel
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.TintaSuave
import com.example.cuartoya.ui.theme.Verde

@Composable
fun PerfilScreen(
    onPublicaciones: () -> Unit,
    onEditar: () -> Unit,
    onFavoritos: () -> Unit,
    onVisitas: () -> Unit,
    onCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val selector = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) viewModel.cambiarFoto(uri.toString())
    }

    LaunchedEffect(Unit) {
        viewModel.cargar()
    }

    val usuario = uiState.usuario
    if (usuario == null) {
        CargandoScreen()
        return
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(15.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Surface(shape = RoundedCornerShape(18.dp), shadowElevation = 1.dp) {
            Column(
                Modifier.fillMaxWidth()
                    .background(Brush.linearGradient(listOf(Color.White, Color.White, Color(0xFFE4FFF4))))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Box {
                    Avatar(usuario.fotoPerfil, usuario.nombre, Modifier.size(96.dp))
                    FilledIconButton(
                        { selector.launch("image/*") }, Modifier.align(Alignment.BottomEnd).size(38.dp),
                        enabled = !uiState.subiendoFoto
                    ) {
                        if (uiState.subiendoFoto) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Icon(Icons.Outlined.PhotoCamera, "Cambiar foto de perfil", Modifier.size(18.dp))
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(usuario.nombreCompleto, textAlign = TextAlign.Center, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    if (usuario.verificado) Icon(Icons.Outlined.Verified, "Cuenta verificada", tint = Verde)
                }
                TextoSecundario(usuario.correo)
                Etiqueta(
                    listOf(TipoUsuario.titulo(usuario.tipoUsuario), usuario.carrera).filter { it.isNotBlank() }.joinToString(" · "),
                    Menta, Verde
                )
                if (usuario.biografia.isNotBlank()) Text(usuario.biografia, textAlign = TextAlign.Center, color = TintaSuave)
            }
        }
        Tarjeta {
            Subtitulo("Mi actividad")
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                Estadistica(uiState.totalFavoritos, "Favoritos", Icons.Outlined.FavoriteBorder, onFavoritos, Modifier.weight(1f))
                if (usuario.puedePublicar) {
                    Estadistica(uiState.totalPublicaciones, "Publicaciones", Icons.Outlined.Home, onPublicaciones, Modifier.weight(1f))
                }
                Estadistica(uiState.totalVisitas, "Visitas", Icons.Outlined.Event, onVisitas, Modifier.weight(1f))
            }
        }
        Tarjeta {
            if (usuario.puedePublicar) {
                FilaPerfil("Mis publicaciones", "Gestiona tus cuartos", Icons.Outlined.Home, onPublicaciones)
            }
            FilaPerfil("Visitas", "Solicitudes enviadas y recibidas", Icons.Outlined.Event, onVisitas)
            FilaPerfil("Editar perfil", "Nombre, carrera, teléfono y biografía", Icons.Outlined.ManageAccounts, onEditar)
        }
        Button(
            { viewModel.mostrarSalir(true) }, Modifier.fillMaxWidth().heightIn(min = 48.dp), shape = RoundedCornerShape(13.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Coral, contentColor = Rojo)
        ) {
            Icon(Icons.AutoMirrored.Outlined.Logout, null)
            Spacer(Modifier.width(8.dp))
            Text("Cerrar sesión", fontWeight = FontWeight.Bold)
        }
        Text("CuartoYa · v1.0", Modifier.align(Alignment.CenterHorizontally), color = Gris, style = MaterialTheme.typography.labelMedium)
    }

    if (uiState.mostrarSalir) {
        AlertDialog(
            onDismissRequest = { viewModel.mostrarSalir(false) },
            title = { Text("¿Cerrar sesión?") },
            text = { Text("Podrás volver a entrar con tu correo y contraseña.") },
            confirmButton = { TextButton({ viewModel.cerrarSesion(onCerrarSesion) }) { Text("Cerrar sesión") } },
            dismissButton = { TextButton({ viewModel.mostrarSalir(false) }) { Text("Cancelar") } }
        )
    }
}

@Composable
fun FilaPerfil(titulo: String, descripcion: String, icono: ImageVector, abrir: () -> Unit) {
    Surface(onClick = abrir, color = Color.White, shape = RoundedCornerShape(10.dp)) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(Modifier.size(40.dp).clip(CircleShape).background(AzulSuave), contentAlignment = Alignment.Center) {
                Icon(icono, null, tint = Azul, modifier = Modifier.size(21.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(titulo, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.titleSmall)
                TextoSecundario(descripcion)
            }
            Icon(Icons.Outlined.ChevronRight, null, tint = TintaSuave)
        }
    }
}

@Composable
private fun Estadistica(cantidad: Int, titulo: String, icono: ImageVector, abrir: () -> Unit, modifier: Modifier) {
    Surface(onClick = abrir, modifier = modifier, shape = RoundedCornerShape(10.dp), color = Panel) {
        Column(
            Modifier.padding(horizontal = 4.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(icono, null, tint = Azul, modifier = Modifier.size(20.dp))
            Text(cantidad.toString(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(titulo, textAlign = TextAlign.Center, style = MaterialTheme.typography.labelMedium)
        }
    }
}
