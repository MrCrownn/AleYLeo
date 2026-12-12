package com.aleyleo.app.repository

import com.aleyleo.app.dao.UsuarioDao
import com.aleyleo.app.data.remote.RetrofitClient
import com.aleyleo.app.data.remote.aUsuario
import com.aleyleo.app.data.remote.dto.LoginRequest
import com.aleyleo.app.data.remote.dto.RegistroRequest
import com.aleyleo.app.data.remote.dto.RolRequest
import com.aleyleo.app.data.remote.dto.UsuarioAdminDto
import com.aleyleo.app.model.SesionRemota
import com.aleyleo.app.model.Usuario
import kotlinx.coroutines.flow.Flow
import com.aleyleo.app.data.remote.dto.ActualizarPerfilRequest
class UsuarioRepository(
    private val usuarioDao: UsuarioDao
) {

    val usuarios: Flow<List<Usuario>> = usuarioDao.usuarioListar()

    suspend fun usuarioActualizar(usuario: Usuario) {
        usuarioDao.usuarioActualizar(usuario)
    }

    suspend fun listarRemotos(): List<UsuarioAdminDto> =
        RetrofitClient.auth.listarUsuarios()

    suspend fun autenticarRemoto(identificador: String, pass: String): SesionRemota {
        val texto = identificador.trim()
        val request = if (texto.contains("@")) {
            LoginRequest(email = texto, password_hash = pass)
        } else {
            LoginRequest(username = texto, password_hash = pass)
        }
        val response = RetrofitClient.auth.login(request)
        return SesionRemota(
            usuario = response.aUsuario(),
            token = response.token
        )
    }
    suspend fun cambiarEstadoRemoto(id: Int, activo: Boolean){
        val valor = if (activo) "ACTIVO" else "INACTIVO"
        val response= RetrofitClient.auth.cambiarEstado(id.toLong(),valor)
        if(!response.isSuccessful){
            throw IllegalStateException(
                response.errorBody()?.string()?.trim('"')
                    ?: "No se pudo cambiar el estado"
            )
        }
    }
    suspend fun registrarRemoto(
        nombre: String,
        email: String,
        password: String,
        direccion: String,
        telefono: String
    ): String? {
        val request = RegistroRequest(
            nombre = nombre,
            username = email.substringBefore('@'),
            email = email,
            password_hash = password,
            direccionEnvio = direccion,
            telefono = telefono
        )
        val response = RetrofitClient.auth.registrar(request)
        return if (response.isSuccessful) {
            null
        } else {
            response.errorBody()?.string()?.trim('"') ?: "No se pudo crear la cuenta."
        }
    }
    suspend fun actualizarPerfilRemoto(
        id: Int,
        nombre: String,
        email: String,
        direccion: String,
        telefono: String,
        password: String
    ): UsuarioAdminDto {
        val request = ActualizarPerfilRequest(
            nombre = nombre,
            email = email,
            direccionEnvio = direccion,
            telefono = telefono,
            password_hash = password.ifBlank { null }
        )
        return RetrofitClient.auth.actualizarPerfil(id.toLong(), request)
    }
}
