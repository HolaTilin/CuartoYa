package com.example.cuartoya.data.remote

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

suspend fun <T> llamarApi(bloque: suspend () -> T): Result<T> {
    return try {
        Result.success(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val mensaje = try {
            JSONObject(e.response()?.errorBody()?.string().orEmpty()).optString("mensaje")
        } catch (ignorado: Exception) {
            ""
        }
        Result.failure(Exception(mensaje.ifBlank { "Error del servidor (${e.code()})" }))
    } catch (e: IOException) {
        Result.failure(Exception("No hay conexión con el servidor. Revisa tu internet."))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Ocurrió un error inesperado"))
    }
}

fun <T> ApiResponseDto<T>.datos(mensajeError: String): T {
    val contenido = data
    if (!success || contenido == null) throw Exception(mensaje ?: mensajeError)
    return contenido
}
