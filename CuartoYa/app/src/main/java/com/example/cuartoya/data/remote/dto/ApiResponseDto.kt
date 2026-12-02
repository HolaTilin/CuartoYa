package com.example.cuartoya.data.remote.dto

data class ApiResponseDto<T>(
    val success: Boolean,
    val data: T?,
    val mensaje: String?,
    val timestamp: String?
)
