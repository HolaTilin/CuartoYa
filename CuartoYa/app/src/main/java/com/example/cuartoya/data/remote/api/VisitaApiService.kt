package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.EstadoDto
import com.example.cuartoya.data.remote.dto.ListaDto
import com.example.cuartoya.data.remote.dto.VisitaDto
import com.example.cuartoya.data.remote.dto.VisitaGuardarDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface VisitaApiService {
    @GET("usuarios/{id}/visitas")
    suspend fun getVisitas(@Path("id") idUsuario: String): ApiResponseDto<ListaDto<VisitaDto>>

    @POST("visitas")
    suspend fun solicitar(@Body body: VisitaGuardarDto): ApiResponseDto<VisitaDto>

    @PATCH("visitas/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: String, @Body body: EstadoDto): ApiResponseDto<VisitaDto>
}
