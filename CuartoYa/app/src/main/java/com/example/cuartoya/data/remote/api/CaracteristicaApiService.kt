package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.CaracteristicaDto
import com.example.cuartoya.data.remote.dto.ListaDto
import retrofit2.http.GET

interface CaracteristicaApiService {
    @GET("caracteristicas")
    suspend fun getCaracteristicas(): ApiResponseDto<ListaDto<CaracteristicaDto>>
}
