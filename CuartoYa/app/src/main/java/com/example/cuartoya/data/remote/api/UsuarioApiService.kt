package com.example.cuartoya.data.remote.api

import com.example.cuartoya.data.remote.dto.ApiResponseDto
import com.example.cuartoya.data.remote.dto.LoginDto
import com.example.cuartoya.data.remote.dto.RegistroDto
import com.example.cuartoya.data.remote.dto.UsuarioActualizarDto
import com.example.cuartoya.data.remote.dto.UsuarioDto
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuarioApiService {
    @POST("usuarios/login")
    suspend fun iniciarSesion(@Body body: LoginDto): ApiResponseDto<UsuarioDto>

    @POST("usuarios/registro")
    suspend fun registrar(@Body body: RegistroDto): ApiResponseDto<UsuarioDto>

    @GET("usuarios/{id}")
    suspend fun getUsuario(@Path("id") id: String): ApiResponseDto<UsuarioDto>

    @PUT("usuarios/{id}")
    suspend fun actualizar(@Path("id") id: String, @Body body: UsuarioActualizarDto): ApiResponseDto<UsuarioDto>
}
