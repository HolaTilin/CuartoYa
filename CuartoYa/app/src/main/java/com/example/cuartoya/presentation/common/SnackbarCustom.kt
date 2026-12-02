package com.example.cuartoya.presentation.common

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.Rojo
import com.example.cuartoya.ui.theme.Tinta
import com.example.cuartoya.ui.theme.Verde

@Composable
fun SnackbarCustom(hostState: SnackbarHostState, tipo: SnackbarTipo, modifier: Modifier = Modifier) {
    SnackbarHost(hostState = hostState, modifier = modifier) { data ->
        val fondo = when (tipo) {
            SnackbarTipo.SUCCESS -> Verde
            SnackbarTipo.ERROR -> Rojo
            SnackbarTipo.WARNING -> Color(0xFFF57C00)
            SnackbarTipo.INFO -> Azul
            SnackbarTipo.DEFAULT -> Tinta
        }
        Surface(
            modifier = Modifier.padding(16.dp),
            shape = RoundedCornerShape(12.dp),
            color = fondo,
            contentColor = Color.White,
            shadowElevation = 6.dp
        ) {
            Text(text = data.visuals.message, modifier = Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium)
        }
    }
}
