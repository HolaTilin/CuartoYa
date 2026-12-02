package com.example.cuartoya.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.cuartoya.presentation.screens.conversacion.ConversacionScreen
import com.example.cuartoya.presentation.screens.detalle.DetalleScreen
import com.example.cuartoya.presentation.screens.editarperfil.EditarPerfilScreen
import com.example.cuartoya.presentation.screens.favoritos.FavoritosScreen
import com.example.cuartoya.presentation.screens.filtros.FiltrosScreen
import com.example.cuartoya.presentation.screens.inicio.InicioScreen
import com.example.cuartoya.presentation.screens.login.LoginScreen
import com.example.cuartoya.presentation.screens.mapa.MapaScreen
import com.example.cuartoya.presentation.screens.mensajes.MensajesScreen
import com.example.cuartoya.presentation.screens.perfil.PerfilScreen
import com.example.cuartoya.presentation.screens.publicaciones.PublicacionesScreen
import com.example.cuartoya.presentation.screens.publicar.FormularioScreen
import com.example.cuartoya.presentation.screens.registro.RegistroScreen
import com.example.cuartoya.presentation.screens.visitas.VisitasScreen

@Composable
fun AppNavigation(
    navHostController: NavHostController,
    startDestination: String,
    permitePublicar: Boolean,
    modifier: Modifier = Modifier
) {
    val puedePublicar by rememberUpdatedState(permitePublicar)
    val abrir: (String) -> Unit = { ruta -> navHostController.navigate(ruta) { launchSingleTop = true } }
    val volver: () -> Unit = { navHostController.popBackStack() }
    val irAlInicio: () -> Unit = {
        navHostController.navigate(RutasNav.INICIO) {
            popUpTo(navHostController.graph.id) { inclusive = true }
        }
    }
    val detalle: (String) -> Unit = { abrir(RutasNav.detalle(it)) }
    val conversacion: (String) -> Unit = { abrir(RutasNav.conversacion(it)) }
    val editarPublicacion: (String) -> Unit = { abrir(RutasNav.publicar(it)) }
    val idOpcional = remember {
        listOf(navArgument("id") {
            type = NavType.StringType
            nullable = true
            defaultValue = null
        })
    }
    val idObligatorio = remember { listOf(navArgument("id") { type = NavType.StringType }) }

    NavHost(navController = navHostController, startDestination = startDestination, modifier = modifier) {
        composable(RutasNav.LOGIN) {
            LoginScreen(onLoginExitoso = irAlInicio, onIrARegistro = { abrir(RutasNav.REGISTRO) })
        }
        composable(RutasNav.REGISTRO) {
            RegistroScreen(onRegistroExitoso = irAlInicio, onVolver = volver)
        }
        composable(RutasNav.INICIO) {
            InicioScreen(onDetalle = detalle, onFiltros = { abrir(RutasNav.FILTROS) }, onMapa = { abrir(RutasNav.mapa()) })
        }
        composable(RutasNav.FILTROS) {
            FiltrosScreen(onAplicado = volver)
        }
        composable(RutasNav.MAPA, arguments = idOpcional) {
            MapaScreen(
                onVolver = volver,
                onLista = { navHostController.popBackStack(RutasNav.INICIO, false) },
                onFiltros = { abrir(RutasNav.FILTROS) },
                onDetalle = detalle,
                onConversacion = conversacion
            )
        }
        composable(RutasNav.DETALLE, arguments = idObligatorio) {
            DetalleScreen(
                onMapa = { abrir(RutasNav.mapa(it)) },
                onConversacion = conversacion,
                onEditar = editarPublicacion.takeIf { puedePublicar },
                onVolver = volver
            )
        }
        composable(RutasNav.FAVORITOS) {
            FavoritosScreen(onDetalle = detalle, onExplorar = { navHostController.popBackStack(RutasNav.INICIO, false) })
        }
        composable(RutasNav.PUBLICAR, arguments = idOpcional) {
            if (puedePublicar) {
                FormularioScreen(onExito = {
                    navHostController.navigate(RutasNav.PUBLICACIONES) {
                        popUpTo(RutasNav.PUBLICAR) { inclusive = true }
                        launchSingleTop = true
                    }
                })
            } else {
                LaunchedEffect(Unit) { irAlInicio() }
            }
        }
        composable(RutasNav.PUBLICACIONES) {
            if (puedePublicar) {
                PublicacionesScreen(
                    onNueva = { abrir(RutasNav.publicar()) },
                    onDetalle = detalle,
                    onEditar = editarPublicacion
                )
            } else {
                LaunchedEffect(Unit) { irAlInicio() }
            }
        }
        composable(RutasNav.MENSAJES) {
            MensajesScreen(onConversacion = conversacion, onExplorar = { navHostController.popBackStack(RutasNav.INICIO, false) })
        }
        composable(RutasNav.CONVERSACION, arguments = idObligatorio) {
            ConversacionScreen(onDetalle = detalle)
        }
        composable(RutasNav.VISITAS) {
            VisitasScreen(onDetalle = detalle)
        }
        composable(RutasNav.PERFIL) {
            PerfilScreen(
                onPublicaciones = { abrir(RutasNav.PUBLICACIONES) },
                onEditar = { abrir(RutasNav.EDITAR_PERFIL) },
                onFavoritos = { abrir(RutasNav.FAVORITOS) },
                onVisitas = { abrir(RutasNav.VISITAS) },
                onCerrarSesion = {
                    navHostController.navigate(RutasNav.LOGIN) {
                        popUpTo(navHostController.graph.id) { inclusive = true }
                    }
                }
            )
        }
        composable(RutasNav.EDITAR_PERFIL) {
            EditarPerfilScreen(onGuardado = volver)
        }
    }
}

fun NavHostController.irATab(item: BottomNavItem) {
    if (currentDestination?.route == item.ruta) return
    if (item != BottomNavItem.Publicar && popBackStack(item.ruta, false)) return
    navigate(item.destino) {
        popUpTo(RutasNav.INICIO) { saveState = item != BottomNavItem.Publicar }
        launchSingleTop = true
        restoreState = item != BottomNavItem.Publicar
    }
}
