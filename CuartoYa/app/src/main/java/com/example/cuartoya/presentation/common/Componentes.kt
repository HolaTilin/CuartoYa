package com.example.cuartoya.presentation.common

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.SubcomposeAsyncImage
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.AzulClaro
import com.example.cuartoya.ui.theme.AzulSuave
import com.example.cuartoya.ui.theme.Gris
import com.example.cuartoya.ui.theme.Panel
import com.example.cuartoya.ui.theme.TintaSuave
import java.text.NumberFormat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private val Peru = Locale.forLanguageTag("es-PE")

fun formatearSoles(precio: Double): String = "S/ " + NumberFormat.getNumberInstance(Peru).apply { maximumFractionDigits = 2 }.format(precio)

@Composable
fun Titulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
}

@Composable
fun Subtitulo(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
fun TextoSecundario(texto: String, modifier: Modifier = Modifier) {
    Text(texto, modifier, color = TintaSuave, style = MaterialTheme.typography.bodyMedium)
}

@Composable
fun Tarjeta(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
    }
}

@Composable
fun Etiqueta(texto: String, color: Color = AzulSuave, tinta: Color = TintaSuave) {
    Surface(color = color, shape = RoundedCornerShape(8.dp)) {
        Text(
            texto, Modifier.padding(horizontal = 9.dp, vertical = 4.dp), color = tinta,
            style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun Pildora(texto: String, activa: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = if (activa) Azul else AzulSuave,
        contentColor = if (activa) Color.White else TintaSuave
    ) {
        Text(
            texto, Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
            style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun BotonPrincipal(
    texto: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true,
    icono: ImageVector? = null
) {
    Button(onClick, modifier.heightIn(min = 48.dp), enabled = habilitado, shape = RoundedCornerShape(13.dp)) {
        Text(texto, fontWeight = FontWeight.SemiBold)
        if (icono != null) {
            Spacer(Modifier.width(8.dp))
            Icon(icono, null, Modifier.size(19.dp))
        }
    }
}

@Composable
fun Campo(
    etiqueta: String,
    valor: String,
    cambiar: (String) -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = "",
    icono: ImageVector? = null,
    alFinal: @Composable (() -> Unit)? = null,
    opciones: KeyboardOptions = KeyboardOptions.Default,
    visual: VisualTransformation = VisualTransformation.None,
    lineas: Int = 1,
    habilitado: Boolean = true
) {
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        if (etiqueta.isNotEmpty()) Text(etiqueta, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.labelLarge)
        OutlinedTextField(
            value = valor, onValueChange = cambiar,
            modifier = Modifier.fillMaxWidth().semantics { if (etiqueta.isNotEmpty()) contentDescription = etiqueta },
            enabled = habilitado,
            placeholder = if (placeholder.isNotEmpty()) ({ Text(placeholder, maxLines = 1) }) else null,
            leadingIcon = icono?.let { { Icon(it, null, tint = Gris) } }, trailingIcon = alFinal,
            keyboardOptions = opciones, visualTransformation = visual, singleLine = lineas == 1,
            minLines = lineas, shape = RoundedCornerShape(13.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedContainerColor = Panel, focusedContainerColor = Panel,
                disabledContainerColor = Panel, unfocusedBorderColor = Color.Transparent,
                disabledBorderColor = Color.Transparent, focusedBorderColor = AzulClaro
            )
        )
    }
}

@Composable
fun Foto(
    referencia: String?,
    descripcion: String?,
    modifier: Modifier = Modifier,
    escala: ContentScale = ContentScale.Crop,
    icono: ImageVector = Icons.Outlined.Apartment
) {
    when {
        referencia.isNullOrBlank() -> FotoVacia(descripcion, modifier, icono)
        referencia.startsWith("asset:") -> FotoAsset(referencia.removePrefix("asset:"), descripcion, modifier, escala, icono)
        else -> SubcomposeAsyncImage(
            model = referencia,
            contentDescription = descripcion,
            modifier = modifier,
            contentScale = escala,
            loading = { FotoVacia(null, Modifier.fillMaxSize(), icono) },
            error = { FotoVacia(descripcion, Modifier.fillMaxSize(), icono) }
        )
    }
}

@Composable
private fun FotoAsset(nombre: String, descripcion: String?, modifier: Modifier, escala: ContentScale, icono: ImageVector) {
    val context = LocalContext.current
    val bitmap by produceState<ImageBitmap?>(null, nombre) {
        value = withContext(Dispatchers.IO) {
            runCatching { context.assets.open(nombre).use { BitmapFactory.decodeStream(it)?.asImageBitmap() } }.getOrNull()
        }
    }
    val imagen = bitmap
    if (imagen == null) FotoVacia(descripcion, modifier, icono)
    else Image(imagen, descripcion, modifier, contentScale = escala)
}

@Composable
private fun FotoVacia(descripcion: String?, modifier: Modifier, icono: ImageVector) {
    Box(modifier.background(AzulSuave), contentAlignment = Alignment.Center) {
        Icon(icono, descripcion, Modifier.size(28.dp), tint = AzulClaro)
    }
}

@Composable
fun Avatar(foto: String?, nombre: String, modifier: Modifier = Modifier.size(48.dp)) {
    Foto(foto?.takeIf(String::isNotBlank), nombre, modifier.clip(CircleShape), icono = Icons.Outlined.Person)
}

@Composable
fun Vacio(titulo: String, descripcion: String, icono: ImageVector, accion: @Composable (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 30.dp),
        horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(Modifier.size(54.dp).clip(CircleShape).background(AzulSuave), contentAlignment = Alignment.Center) {
            Icon(icono, null, tint = Azul)
        }
        Subtitulo(titulo)
        Text(descripcion, color = TintaSuave, textAlign = TextAlign.Center)
        accion?.invoke()
    }
}

@Composable
fun Estrellas(calificacion: Int, modifier: Modifier = Modifier, alCambiar: ((Int) -> Unit)? = null) {
    Row(modifier, verticalAlignment = Alignment.CenterVertically) {
        (1..5).forEach { valor ->
            val llena = valor <= calificacion
            if (alCambiar == null) {
                Icon(
                    if (llena) Icons.Filled.Star else Icons.Outlined.StarOutline, null,
                    Modifier.size(18.dp), tint = if (llena) Color(0xFFF5A623) else Gris
                )
            } else {
                IconButton({ alCambiar(valor) }) {
                    Icon(
                        if (llena) Icons.Filled.Star else Icons.Outlined.StarOutline, "$valor estrellas",
                        Modifier.size(30.dp), tint = if (llena) Color(0xFFF5A623) else Gris
                    )
                }
            }
        }
    }
}
