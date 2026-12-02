package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.ListaDto
import com.example.cuartoya.data.remote.dto.ResenaDto
import com.example.cuartoya.data.remote.dto.ResenaGuardarDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface ResenaApiService {
    @GET("habitaciones/{id}/resenas")
    suspend fun getResenas(@Path("id") idHabitacion: String): ApiResponseDto<ListaDto<ResenaDto>>

    @POST("resenas")
    suspend fun crear(@Body body: ResenaGuardarDto): ApiResponseDto<ResenaDto>
}
