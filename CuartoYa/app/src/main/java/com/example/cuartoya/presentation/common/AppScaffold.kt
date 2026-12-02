package com.example.cuartoya.presentation.common

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.example.cuartoya.presentation.event.UiEvent
import com.example.cuartoya.presentation.event.UiEventBus
import com.example.cuartoya.presentation.navigation.BottomNavItem
import com.example.cuartoya.presentation.navigation.RutasNav
import com.example.cuartoya.ui.theme.Fondo
import kotlinx.coroutines.flow.collectLatest

@Composable
fun AppScaffold(
    navHostController: NavHostController,
    eventBus: UiEventBus,
    puedePublicar: Boolean,
    navegar: (BottomNavItem) -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var snackbarTipo by remember { mutableStateOf(SnackbarTipo.DEFAULT) }
    val entrada by navHostController.currentBackStackEntryAsState()
    val ruta = entrada?.destination?.route
    val conBarras = ruta != null && ruta !in RutasNav.sinBarras

    LaunchedEffect(Unit) {
        eventBus.eventos.collectLatest { evento ->
            if (evento is UiEvent.MostrarSnackbar) {
                snackbarTipo = evento.tipo
                snackbarHostState.showSnackbar(evento.mensaje)
            }
        }
    }

    Scaffold(
        containerColor = Fondo,
        contentWindowInsets = if (conBarras) ScaffoldDefaults.contentWindowInsets else WindowInsets(0),
        snackbarHost = { SnackbarCustom(snackbarHostState, snackbarTipo, Modifier.navigationBarsPadding().imePadding()) },
        topBar = {
            if (conBarras && ruta !in RutasNav.sinBarraSuperior) {
                AppTopBar(
                    RutasNav.titulo(ruta),
                    { navHostController.popBackStack() },
                    { navHostController.navigate(RutasNav.VISITAS) { launchSingleTop = true } },
                    { navegar(BottomNavItem.Perfil) }
                )
            }
        },
        bottomBar = {
            if (conBarras && ruta !in RutasNav.sinBarraInferior) AppBottomBar(ruta, puedePublicar, navegar)
        },
        content = content
    )
}
