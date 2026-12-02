package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.ImagenSubidaDto
import com.example.cuartoya.data.remote.dto.ImagenSubirDto
import retrofit2.http.Body
import retrofit2.http.POST

interface ImagenApiService {
    @POST("imagenes")
    suspend fun subir(@Body body: ImagenSubirDto): ApiResponseDto<ImagenSubidaDto>
}
