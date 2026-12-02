package com.example.cuartoya.data.repository

import com.example.cuartoya.data.local.SesionManager
import com.example.cuartoya.data.remote.api.UsuarioApiService
import com.example.cuartoya.data.remote.datos
import com.example.cuartoya.data.remote.dto.LoginDto
import com.example.cuartoya.data.remote.dto.RegistroDto
import com.example.cuartoya.data.remote.dto.UsuarioActualizarDto
import com.example.cuartoya.data.remote.dto.UsuarioDto
import com.example.cuartoya.data.remote.llamarApi
import com.example.cuartoya.domain.model.Usuario
import com.example.cuartoya.domain.repository.UsuarioRepository
import javax.inject.Inject

class UsuarioRepositoryImpl @Inject constructor(
    private val api: UsuarioApiService,
    private val sesion: SesionManager
) : UsuarioRepository {

    override suspend fun iniciarSesion(correo: String, password: String): Result<Usuario> = llamarApi {
        val dto = api.iniciarSesion(LoginDto(correo.trim().lowercase(), password))
            .datos("Correo o contraseña incorrectos")
        abrirSesion(dto)
    }

    override suspend fun registrar(usuario: Usuario, password: String): Result<Usuario> = llamarApi {
        val body = RegistroDto(
            nombre = usuario.nombre.trim(),
            apellidos = usuario.apellidos.trim(),
            correo = usuario.correo.trim().lowercase(),
            password = password,
            telefono = usuario.telefono.trim(),
            tipoUsuario = usuario.tipoUsuario,
            carrera = usuario.carrera.trim()
        )
        abrirSesion(api.registrar(body).datos("No se pudo crear la cuenta"))
    }

    override suspend fun getUsuario(id: String): Result<Usuario> = llamarApi {
        api.getUsuario(id).datos("Usuario no encontrado").toDomain()
    }

    override suspend fun actualizar(usuario: Usuario): Result<Usuario> = llamarApi {
        val body = UsuarioActualizarDto(
            nombre = usuario.nombre.trim(),
            apellidos = usuario.apellidos.trim(),
            telefono = usuario.telefono.trim(),
            tipoUsuario = usuario.tipoUsuario,
            carrera = usuario.carrera.trim(),
            biografia = usuario.biografia.trim(),
            fotoPerfil = usuario.fotoPerfil
        )
        val actualizado = api.actualizar(usuario.id, body).datos("No se pudo actualizar el perfil").toDomain()
        sesion.actualizarPerfil(actualizado)
        actualizado
    }

    override fun getUsuarioActual(): Usuario? = sesion.getUsuario()

    override fun cerrarSesion() = sesion.cerrar()

    private fun abrirSesion(dto: UsuarioDto): Usuario {
        val token = dto.token?.takeIf(String::isNotBlank)
            ?: error("La API no devolvió una sesión válida.")
        val usuario = dto.toDomain()
        sesion.guardar(usuario, token)
        return usuario
    }
}
