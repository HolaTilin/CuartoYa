package com.example.cuartoya.data.local

import android.content.Context
import com.example.cuartoya.domain.model.Usuario
import com.google.gson.Gson
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SesionManager @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("sesion_cuartoya", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val _usuarioActual = MutableStateFlow(getUsuario())
    val usuarioActual = _usuarioActual.asStateFlow()
    private val _sesionInvalidada = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val sesionInvalidada = _sesionInvalidada.asSharedFlow()

    @Synchronized
    fun guardar(usuario: Usuario, token: String) {
        prefs.edit()
            .putString(KEY_USUARIO, gson.toJson(usuario))
            .putString(KEY_TOKEN, token)
            .apply()
        _usuarioActual.value = usuario
    }

    fun getToken(): String? = prefs.getString(KEY_TOKEN, null)?.takeIf(String::isNotBlank)

    fun getUsuario(): Usuario? {
        if (getToken() == null) return null
        val json = prefs.getString(KEY_USUARIO, null) ?: return null
        return runCatching { gson.fromJson(json, Usuario::class.java) }.getOrNull()?.takeIf { it.id.isNotBlank() }
    }

    @Synchronized
    fun actualizarPerfil(usuario: Usuario) {
        if (getUsuario()?.id == usuario.id) {
            prefs.edit().putString(KEY_USUARIO, gson.toJson(usuario)).apply()
            _usuarioActual.value = usuario
        }
    }

    @Synchronized
    fun invalidar(token: String) {
        if (getToken() != token) return
        cerrar()
        _sesionInvalidada.tryEmit(Unit)
    }

    @Synchronized
    fun cerrar() {
        prefs.edit().remove(KEY_USUARIO).remove(KEY_TOKEN).apply()
        _usuarioActual.value = null
    }

    private companion object {
        const val KEY_USUARIO = "usuario"
        const val KEY_TOKEN = "token"
    }
}
