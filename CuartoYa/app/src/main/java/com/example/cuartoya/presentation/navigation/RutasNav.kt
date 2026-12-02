package com.example.cuartoya.presentation.navigation

object RutasNav {
    const val LOGIN = "login"
    const val REGISTRO = "registro"
    const val INICIO = "inicio"
    const val FILTROS = "filtros"
    const val MAPA = "mapa?id={id}"
    const val DETALLE = "detalle/{id}"
    const val FAVORITOS = "favoritos"
    const val PUBLICAR = "publicar?id={id}"
    const val PUBLICACIONES = "publicaciones"
    const val MENSAJES = "mensajes"
    const val CONVERSACION = "conversacion/{id}"
    const val VISITAS = "visitas"
    const val PERFIL = "perfil"
    const val EDITAR_PERFIL = "editar-perfil"

    fun mapa(id: String? = null) = if (id == null) "mapa" else "mapa?id=$id"
    fun detalle(id: String) = "detalle/$id"
    fun publicar(id: String? = null) = if (id == null) "publicar" else "publicar?id=$id"
    fun conversacion(id: String) = "conversacion/$id"

    val sinBarras = setOf(LOGIN, REGISTRO)
    val sinBarraInferior = setOf(DETALLE, CONVERSACION, EDITAR_PERFIL, MAPA, FILTROS)
    val sinBarraSuperior = setOf(MAPA)

    fun titulo(ruta: String?): String? = when (ruta) {
        DETALLE -> "Detalle del cuarto"
        CONVERSACION -> "Conversación"
        EDITAR_PERFIL -> "Editar perfil"
        FILTROS -> "Filtros"
        PUBLICACIONES -> "Mis publicaciones"
        VISITAS -> "Visitas"
        else -> null
    }
}
