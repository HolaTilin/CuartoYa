package com.example.cuartoya.data.remote.dto

data class ListaDto<T>(
    val items: List<T>?,
    val nextKey: String?
)
