package com.example.cuartoya

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.example.cuartoya.data.local.SesionManager
import com.example.cuartoya.presentation.common.AppScaffold
import com.example.cuartoya.presentation.event.UiEventBus
import com.example.cuartoya.presentation.navigation.AppNavigation
import com.example.cuartoya.presentation.navigation.RutasNav
import com.example.cuartoya.presentation.navigation.irATab
import com.example.cuartoya.presentation.screens.splash.SplashScreen
import com.example.cuartoya.ui.theme.CuartoYaTheme
import com.example.cuartoya.ui.theme.Fondo
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject
    lateinit var eventBus: UiEventBus

    @Inject
    lateinit var sesionManager: SesionManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CuartoYaTheme {
                Surface(Modifier.fillMaxSize(), color = Fondo) {
                    var listo by rememberSaveable { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        delay(850)
                        listo = true
                    }
                    if (!listo) {
                        SplashScreen()
                    } else {
                        val navHostController = rememberNavController()
                        val inicio = remember { if (sesionManager.getUsuario() != null) RutasNav.INICIO else RutasNav.LOGIN }
                        val usuario by sesionManager.usuarioActual.collectAsStateWithLifecycle()
                        val puedePublicar = usuario?.puedePublicar == true
                        LaunchedEffect(navHostController) {
                            sesionManager.sesionInvalidada.collect {
                                navHostController.navigate(RutasNav.LOGIN) {
                                    popUpTo(navHostController.graph.id)
                                    launchSingleTop = true
                                }
                                eventBus.error("Tu sesión expiró. Vuelve a iniciar sesión.")
                            }
                        }
                        AppScaffold(navHostController, eventBus, puedePublicar, navHostController::irATab) { paddingValues ->
                            AppNavigation(
                                navHostController, inicio, puedePublicar,
                                Modifier.fillMaxSize().padding(paddingValues).consumeWindowInsets(paddingValues)
                            )
                        }
                    }
                }
            }
        }
    }
}
