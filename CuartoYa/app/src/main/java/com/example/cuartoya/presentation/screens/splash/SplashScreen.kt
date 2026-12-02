package com.example.cuartoya.presentation.screens.splash

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.cuartoya.presentation.common.Foto
import com.example.cuartoya.ui.theme.*

@Composable
fun SplashScreen() {
    Box(
        Modifier.fillMaxSize().background(Brush.linearGradient(listOf(AzulClaro, Azul, Color(0xFF28619D))))
            .systemBarsPadding(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Foto("asset:logo.jpg", "Logo CuartoYa", Modifier.size(110.dp).clip(CircleShape).background(Color.White), ContentScale.Fit)
            Text("CuartoYa", style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold, color = Color.White)
            Text(
                "Encuentra tu espacio ideal cerca de tu universidad", Modifier.widthIn(max = 300.dp),
                textAlign = TextAlign.Center, color = AzulSuave, style = MaterialTheme.typography.bodyLarge
            )
        }
    }
}
