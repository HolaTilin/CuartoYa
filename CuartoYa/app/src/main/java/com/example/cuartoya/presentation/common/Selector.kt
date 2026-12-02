package com.example.cuartoya.presentation.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.TintaSuave

@Composable
fun <T> Selector(
    actual: T,
    opciones: List<T>,
    texto: (T) -> String,
    seleccionar: (T) -> Unit,
    modifier: Modifier = Modifier,
    etiqueta: String = ""
) {
    var abierto by remember { mutableStateOf(false) }
    Column(modifier, verticalArrangement = Arrangement.spacedBy(5.dp)) {
        if (etiqueta.isNotEmpty()) Text(etiqueta, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        Box {
            Surface(onClick = { abierto = true }, color = AzulSuave, shape = RoundedCornerShape(13.dp)) {
                Row(
                    Modifier.heightIn(min = 44.dp).padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        texto(actual), color = TintaSuave, style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Icon(Icons.Outlined.ExpandMore, null, Modifier.size(18.dp), tint = TintaSuave)
                }
            }
            DropdownMenu(abierto, { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(text = { Text(texto(opcion)) }, onClick = { seleccionar(opcion); abierto = false })
                }
            }
        }
    }
}
