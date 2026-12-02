package com.example.cuartoya.presentation.common

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.cuartoya.presentation.navigation.BottomNavItem
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.Menta
import com.example.cuartoya.ui.theme.TintaSuave
import com.example.cuartoya.ui.theme.Verde

@Composable
fun AppBottomBar(ruta: String?, puedePublicar: Boolean, navegar: (BottomNavItem) -> Unit) {
    Surface(shadowElevation = 6.dp, color = Color.White) {
        Row(Modifier.fillMaxWidth().navigationBarsPadding().heightIn(min = 62.dp).padding(horizontal = 3.dp)) {
            BottomNavItem.entries.filter { puedePublicar || it != BottomNavItem.Publicar }.forEach { item ->
                val activa = item.seleccionada(ruta)
                val publicar = item == BottomNavItem.Publicar
                val tinta = when {
                    publicar -> Verde
                    activa -> Azul
                    else -> TintaSuave
                }
                Column(
                    Modifier.weight(1f).height(62.dp)
                        .semantics { selected = activa }
                        .clickable(role = Role.Tab, onClick = { navegar(item) })
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Box(
                        Modifier.width(44.dp).height(32.dp).clip(CircleShape)
                            .background(if (publicar) Menta else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(item.icono, null, Modifier.size(if (publicar) 27.dp else 23.dp), tint = tinta)
                    }
                    Text(item.titulo, color = tinta, style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }
        }
    }
}
