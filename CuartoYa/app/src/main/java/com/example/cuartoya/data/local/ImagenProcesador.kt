package com.example.cuartoya.data.local

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImagenProcesador @Inject constructor(@ApplicationContext private val context: Context) {

    fun aBase64(uriTexto: String): String {
        val uri = Uri.parse(uriTexto)
        val resolver = context.contentResolver
        val limites = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, limites) }
        if (limites.outWidth <= 0 || limites.outHeight <= 0) throw Exception("No se pudo leer la foto")
        val opciones = BitmapFactory.Options().apply {
            inSampleSize = 1
            while (maxOf(limites.outWidth, limites.outHeight) / (inSampleSize * 2) >= MAX_LADO) inSampleSize *= 2
        }
        val original = resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opciones) }
            ?: throw Exception("No se pudo abrir la foto")
        val giro = runCatching {
            resolver.openInputStream(uri)?.use {
                when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            }
        }.getOrNull() ?: 0f
        val escala = minOf(1f, MAX_LADO.toFloat() / maxOf(original.width, original.height))
        val matriz = Matrix().apply {
            postScale(escala, escala)
            postRotate(giro)
        }
        val final = if (escala == 1f && giro == 0f) original
        else Bitmap.createBitmap(original, 0, 0, original.width, original.height, matriz, true)
        val salida = ByteArrayOutputStream()
        final.compress(Bitmap.CompressFormat.JPEG, 80, salida)
        if (final !== original) final.recycle()
        original.recycle()
        return Base64.encodeToString(salida.toByteArray(), Base64.NO_WRAP)
    }

    private companion object {
        const val MAX_LADO = 1280
    }
}
