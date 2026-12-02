package com.example.cuartoya.presentation.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.BitmapDrawable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.cuartoya.domain.model.Coordenadas
import com.example.cuartoya.ui.theme.Azul
import com.example.cuartoya.ui.theme.Menta
import com.example.cuartoya.ui.theme.Tinta
import com.example.cuartoya.ui.theme.Verde
import org.osmdroid.tileprovider.tilesource.XYTileSource
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import org.osmdroid.views.overlay.CopyrightOverlay

data class PuntoMapa(
    val id: String,
    val coordenadas: Coordenadas,
    val etiqueta: String,
    val esCampus: Boolean = false
)

@Composable
fun MapaOsm(
    puntos: List<PuntoMapa>,
    centro: Coordenadas,
    modifier: Modifier = Modifier,
    zoom: Double = 15.0,
    seleccionado: String? = null,
    interactivo: Boolean = true,
    alSeleccionar: (String) -> Unit = {},
    alTocarMapa: ((Coordenadas) -> Unit)? = null,
    alCrear: (MapView) -> Unit = {}
) {
    val context = LocalContext.current
    val ciclo = LocalLifecycleOwner.current.lifecycle
    val mapa = remember {
        MapView(context).apply {
            // Usa otra clave de caché para evitar reutilizar las imágenes del bloqueo.
            setTileSource(
                XYTileSource(
                    "OpenStreetMap-CuartoYa", 0, 19, 256, ".png",
                    arrayOf("https://tile.openstreetmap.org/"),
                    "© OpenStreetMap contributors"
                )
            )
            overlays.add(CopyrightOverlay(context).apply {
                setAlignBottom(false)
                setOffset(8, 62)
            })
            setMultiTouchControls(interactivo)
            zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
            minZoomLevel = 5.0
            maxZoomLevel = 19.0
            isTilesScaledToDpi = true
            controller.setZoom(zoom)
            controller.setCenter(GeoPoint(centro.latitud, centro.longitud))
            if (!interactivo) setOnTouchListener { _, _ -> true }
            if (alTocarMapa != null) {
                overlays.add(MapEventsOverlay(object : MapEventsReceiver {
                    override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                        alTocarMapa(Coordenadas(p.latitude, p.longitude))
                        return true
                    }

                    override fun longPressHelper(p: GeoPoint): Boolean = false
                }))
            }
            alCrear(this)
        }
    }
    DisposableEffect(ciclo, mapa) {
        val observador = LifecycleEventObserver { _, evento ->
            when (evento) {
                Lifecycle.Event.ON_RESUME -> mapa.onResume()
                Lifecycle.Event.ON_PAUSE -> mapa.onPause()
                else -> Unit
            }
        }
        ciclo.addObserver(observador)
        if (ciclo.currentState.isAtLeast(Lifecycle.State.RESUMED)) mapa.onResume()
        onDispose {
            ciclo.removeObserver(observador)
            mapa.onPause()
            mapa.onDetach()
        }
    }
    AndroidView(factory = { mapa }, modifier = modifier, update = { vista ->
        vista.overlays.removeAll { it is Marker }
        puntos.sortedBy { it.id == seleccionado }.forEach { punto ->
            val activo = punto.id == seleccionado
            vista.overlays.add(Marker(vista).apply {
                position = GeoPoint(punto.coordenadas.latitud, punto.coordenadas.longitud)
                setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                icon = if (punto.esCampus) iconoEtiqueta(context, punto.etiqueta, Menta, Verde)
                else if (activo) iconoEtiqueta(context, punto.etiqueta, Azul, Color.White)
                else iconoEtiqueta(context, punto.etiqueta, Color.White, Tinta)
                title = punto.etiqueta
                infoWindow = null
                setOnMarkerClickListener { _, _ ->
                    if (!punto.esCampus) alSeleccionar(punto.id)
                    true
                }
            })
        }
        vista.invalidate()
    })
}

private fun iconoEtiqueta(context: Context, texto: String, fondo: Color, tinta: Color): BitmapDrawable {
    val densidad = context.resources.displayMetrics.density
    val letra = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textSize = 13f * densidad
        typeface = Typeface.DEFAULT_BOLD
        color = tinta.toArgb()
    }
    val margen = 12f * densidad
    val punta = 6f * densidad
    val sombra = 2f * densidad
    val ancho = letra.measureText(texto) + margen * 2
    val alto = 30f * densidad
    val bitmap = Bitmap.createBitmap(
        (ancho + sombra * 2).toInt(), (alto + punta + sombra * 2).toInt(), Bitmap.Config.ARGB_8888
    )
    val lienzo = Canvas(bitmap)
    val caja = RectF(sombra, sombra, sombra + ancho, sombra + alto)
    val relleno = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = fondo.toArgb()
        setShadowLayer(sombra, 0f, sombra / 2, 0x55000000)
    }
    lienzo.drawRoundRect(caja, alto / 2, alto / 2, relleno)
    val flecha = android.graphics.Path().apply {
        moveTo(caja.centerX() - punta, caja.bottom - 1)
        lineTo(caja.centerX() + punta, caja.bottom - 1)
        lineTo(caja.centerX(), caja.bottom + punta)
        close()
    }
    lienzo.drawPath(flecha, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fondo.toArgb() })
    val borde = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = densidad
        color = 0x22000000
    }
    lienzo.drawRoundRect(caja, alto / 2, alto / 2, borde)
    val base = caja.centerY() - (letra.descent() + letra.ascent()) / 2
    lienzo.drawText(texto, caja.left + margen, base, letra)
    return BitmapDrawable(context.resources, bitmap)
}
