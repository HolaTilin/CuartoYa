package com.example.cuartoya.presentation.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.ui.graphics.vector.ImageVector

enum class BottomNavItem(val titulo: String, val ruta: String, val icono: ImageVector) {
    Inicio("Inicio", RutasNav.INICIO, Icons.Outlined.Home),
    Favoritos("Favoritos", RutasNav.FAVORITOS, Icons.Outlined.FavoriteBorder),
    Publicar("Publicar", RutasNav.PUBLICAR, Icons.Outlined.AddCircleOutline),
    Mensajes("Mensajes", RutasNav.MENSAJES, Icons.Outlined.ChatBubbleOutline),
    Perfil("Perfil", RutasNav.PERFIL, Icons.Outlined.PersonOutline);

    fun seleccionada(rutaActual: String?): Boolean = when (this) {
        Inicio -> rutaActual in setOf(ruta, RutasNav.FILTROS, RutasNav.MAPA, RutasNav.DETALLE)
        Publicar -> rutaActual == ruta
        Mensajes -> rutaActual in setOf(ruta, RutasNav.CONVERSACION)
        Perfil -> rutaActual in setOf(ruta, RutasNav.EDITAR_PERFIL, RutasNav.PUBLICACIONES, RutasNav.VISITAS)
        Favoritos -> rutaActual == ruta
    }

    val destino: String get() = if (this == Publicar) RutasNav.publicar() else ruta
}
