package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.ConversacionAbrirDto
import com.example.cuartoya.data.remote.dto.ConversacionDto
import com.example.cuartoya.data.remote.dto.LeidoDto
import com.example.cuartoya.data.remote.dto.ListaDto
import com.example.cuartoya.data.remote.dto.MensajeDto
import com.example.cuartoya.data.remote.dto.MensajeEnviarDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface ConversacionApiService {
    @GET("usuarios/{id}/conversaciones")
    suspend fun getConversaciones(@Path("id") idUsuario: String): ApiResponseDto<ListaDto<ConversacionDto>>

    @POST("conversaciones")
    suspend fun abrir(@Body body: ConversacionAbrirDto): ApiResponseDto<ConversacionDto>

    @GET("conversaciones/{id}/mensajes")
    suspend fun getMensajes(@Path("id") idConversacion: String): ApiResponseDto<ListaDto<MensajeDto>>

    @POST("conversaciones/{id}/mensajes")
    suspend fun enviar(@Path("id") idConversacion: String, @Body body: MensajeEnviarDto): ApiResponseDto<MensajeDto>

    @PATCH("conversaciones/{id}/leido")
    suspend fun marcarLeido(@Path("id") idConversacion: String, @Body body: LeidoDto): ApiResponseDto<Any>
}
