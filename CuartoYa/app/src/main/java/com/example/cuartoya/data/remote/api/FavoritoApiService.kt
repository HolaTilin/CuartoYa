package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.FavoritoDto
import com.example.cuartoya.data.remote.dto.FavoritoGuardarDto
import com.example.cuartoya.data.remote.dto.ListaDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface FavoritoApiService {
    @GET("usuarios/{id}/favoritos")
    suspend fun getFavoritos(@Path("id") idUsuario: String): ApiResponseDto<ListaDto<FavoritoDto>>

    @POST("favoritos")
    suspend fun agregar(@Body body: FavoritoGuardarDto): ApiResponseDto<FavoritoDto>

    @DELETE("favoritos")
    suspend fun quitar(
        @Query("id_usuario") idUsuario: String,
        @Query("id_habitacion") idHabitacion: String
    ): ApiResponseDto<Any>
}
