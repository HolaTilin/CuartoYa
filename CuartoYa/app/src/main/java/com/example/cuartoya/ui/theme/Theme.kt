package com.example.cuartoya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Esquema = lightColorScheme(
    primary = Azul,
    onPrimary = Color.White,
    primaryContainer = AzulSuave,
    onPrimaryContainer = Azul,
    secondary = Verde,
    onSecondary = Color.White,
    secondaryContainer = Menta,
    onSecondaryContainer = Verde,
    background = Fondo,
    onBackground = Tinta,
    surface = Color.White,
    onSurface = Tinta,
    surfaceVariant = Panel,
    onSurfaceVariant = TintaSuave,
    outline = Gris,
    outlineVariant = AzulSuave,
    error = Rojo,
    errorContainer = Coral
)

@Composable
fun CuartoYaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Esquema, typography = CuartoYaTypography, content = content)
}
