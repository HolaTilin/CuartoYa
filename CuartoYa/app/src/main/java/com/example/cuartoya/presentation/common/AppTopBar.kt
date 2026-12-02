package com.example.cuartoya.presentation.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cuartoya.R
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.TintaSuave

@Composable
fun AppTopBar(titulo: String?, volver: () -> Unit, visitas: () -> Unit, perfil: () -> Unit) {
    Surface(color = Color.White, shadowElevation = 2.dp) {
        Row(
            Modifier.fillMaxWidth().statusBarsPadding().height(60.dp).padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (titulo == null) {
                Image(painterResource(R.drawable.ic_cuartoya), null, Modifier.size(34.dp))
                Text(
                    "CuartoYa", Modifier.weight(1f).padding(start = 6.dp),
                    style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Azul
                )
                IconButton(visitas) { Icon(Icons.Outlined.EventAvailable, "Visitas", tint = TintaSuave) }
                IconButton(perfil, Modifier.size(36.dp).clip(CircleShape).background(Azul)) {
                    Icon(Icons.Outlined.PersonOutline, "Abrir perfil", tint = Color.White)
                }
            } else {
                IconButton(volver) { Icon(Icons.AutoMirrored.Outlined.ArrowBack, "Volver") }
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
        }
    }
}
