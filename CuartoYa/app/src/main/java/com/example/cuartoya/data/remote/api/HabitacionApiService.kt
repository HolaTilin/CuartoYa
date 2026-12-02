package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.EstadoDto
import com.example.cuartoya.data.remote.dto.HabitacionDto
import com.example.cuartoya.data.remote.dto.HabitacionGuardarDto
import com.example.cuartoya.data.remote.dto.ListaDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface HabitacionApiService {
    @GET("habitaciones")
    suspend fun getHabitaciones(
        @Query("estado") estado: String? = null,
        @Query("id_usuario") idUsuario: String? = null
    ): ApiResponseDto<ListaDto<HabitacionDto>>

    @GET("habitaciones/{id}")
    suspend fun getHabitacion(@Path("id") id: String): ApiResponseDto<HabitacionDto>

    @POST("habitaciones")
    suspend fun insertar(@Body body: HabitacionGuardarDto): ApiResponseDto<HabitacionDto>

    @PUT("habitaciones/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body body: HabitacionGuardarDto): ApiResponseDto<HabitacionDto>

    @PATCH("habitaciones/{id}/estado")
    suspend fun cambiarEstado(@Path("id") id: String, @Body body: EstadoDto): ApiResponseDto<HabitacionDto>

    @DELETE("habitaciones/{id}")
    suspend fun eliminar(@Path("id") id: String): ApiResponseDto<Any>
}
