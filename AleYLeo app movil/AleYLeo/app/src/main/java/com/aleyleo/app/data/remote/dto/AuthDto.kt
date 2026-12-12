package com.aleyleo.app.data.remote.dto

data class LoginRequest(
    val username: String? = null,
    val email: String? = null,
    val password_hash: String
)

data class LoginResponse(
    val token: String? = null,
    val id: Long? = null,
    val nombre: String? = null,
    val username: String? = null,
    val email: String? = null,
    val direccionEnvio: String? = null,
    val telefono: String? = null,
    val rol: String? = null
)

data class RolRequest(val id: Int)

data class RegistroRequest(
    val nombre: String,
    val username: String,
    val email: String,
    val password_hash: String,
    val direccionEnvio: String,
    val telefono: String = "",
)

data class UsuarioAdminDto(
    val id: Long? = null,
    val nombre: String? = null,
    val username: String? = null,
    val email: String? = null,
    val direccionEnvio: String? = null,
    val telefono: String? = null,
    val estadoCuenta: String? = null,
    val rolNombre: String? = null
)
data class ActualizarPerfilRequest(
    val nombre: String,
    val email: String,
    val direccionEnvio: String,
    val telefono: String,
    val password_hash: String? = null
)