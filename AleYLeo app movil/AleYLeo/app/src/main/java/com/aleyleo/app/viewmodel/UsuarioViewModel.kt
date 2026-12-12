package com.aleyleo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.data.remote.dto.UsuarioAdminDto
import com.aleyleo.app.database.AppDatabase
import com.aleyleo.app.model.CuentaRecordada
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.repository.UsuarioRepository
import com.aleyleo.app.session.CuentasStore
import com.aleyleo.app.session.SesionActual
import com.aleyleo.app.session.TokenStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import retrofit2.HttpException

class UsuarioViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UsuarioRepository

    /** Sesión activa. `null` significa que se navega como invitado. */
    val usuarioActual: StateFlow<Usuario?> = SesionActual.usuario

    private val _cargandoSesion = MutableStateFlow(false)
    val cargandoSesion: StateFlow<Boolean> = _cargandoSesion.asStateFlow()

    private val _clientes = MutableStateFlow(0)
    val clientes: StateFlow<Int> = _clientes.asStateFlow()

    private val _usuariosAdmin = MutableStateFlow<List<UsuarioAdminDto>>(emptyList())

    val usuariosAdmin: StateFlow <List<UsuarioAdminDto>> =_usuariosAdmin.asStateFlow()

    fun cargarUsuarios() {
        viewModelScope.launch {
            runCatching { repository.listarRemotos() }
                .onSuccess { lista ->
                    _usuariosAdmin.value = lista
                    _clientes.value = lista.count {
                        it.rolNombre == Rol.CLIENTE
                    }
                }
        }
    }
    fun cambiarEstado(id: Int, activo: Boolean, onResultado: (String?) -> Unit){
        viewModelScope.launch {
            try {
                repository.cambiarEstadoRemoto(id,activo)
                cargarUsuarios()
                onResultado(null)
            }catch (e: Exception){
                onResultado(e.message ?: "No se pudo cambiar el estado")
            }
        }

    }
    init {
        val usuarioDao = AppDatabase.getDatabase(application).usuarioDao()
        repository = UsuarioRepository(usuarioDao)
        cargarClientes()
    }

    val esAdmin: Boolean
        get() = Rol.esAdmin(SesionActual.usuario.value)

    fun cerrarSesion() {
        TokenStore.limpiar()
        SesionActual.cerrar()
    }

    /**
     * Actualiza los datos del perfil. Devuelve un mensaje de error o null si todo salió bien.
     */
    fun actualizarPerfil(
        original: Usuario,
        nombre: String,
        mail: String,
        direccion: String,
        telefono: String,
        password: String,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val dto = repository.actualizarPerfilRemoto(
                    id = original.id,
                    nombre = nombre.trim(),
                    email = mail.trim(),
                    direccion = direccion.trim(),
                    telefono = telefono.trim(),
                    password = password
                )

                val actualizado = original.copy(
                    nombre = dto.nombre.orEmpty().ifBlank { original.nombre },
                    mail = dto.email.orEmpty().ifBlank { original.mail },
                    direccion = dto.direccionEnvio.orEmpty(),
                    telefono = dto.telefono.orEmpty()
                )

                SesionActual.actualizar(actualizado)
                TokenStore.guardar(TokenStore.token(), actualizado)
                CuentasStore.guardar(
                    CuentaRecordada(
                        nombre = actualizado.nombre,
                        mail = actualizado.mail,
                        username = actualizado.username,
                        rol = actualizado.rol
                    )
                )
                onResultado(null)
            } catch (e: HttpException) {
                val mensaje = if (e.code() == 409) {
                    "Ese correo ya está registrado."
                } else {
                    "No se pudo actualizar el perfil."
                }
                onResultado(mensaje)
            } catch (e: Exception) {
                onResultado("No se pudo conectar con el servidor.")
            }
        }
    }

    fun iniciarSesionRemota(
        identificador: String,
        pass: String,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            _cargandoSesion.value = true
            try {
                val sesion = repository.autenticarRemoto(identificador, pass)
                TokenStore.guardar(sesion.token, sesion.usuario)
                CuentasStore.guardar(
                    CuentaRecordada(
                        nombre = sesion.usuario.nombre,
                        mail = sesion.usuario.mail,
                        username = sesion.usuario.username,
                        rol = sesion.usuario.rol
                    )
                )
                SesionActual.iniciar(sesion.usuario)
                onResultado(null)
            } catch (e: Exception) {
                onResultado(mensajeError(e))
            } finally {
                _cargandoSesion.value = false
            }
        }
    }

    fun registrarRemoto(
        nombre: String,
        email: String,
        password: String,
        direccion: String,
        telefono: String,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            _cargandoSesion.value = true
            try {
                val error = repository.registrarRemoto(nombre, email, password, direccion, telefono)
                if (error == null) {
                    cargarClientes()
                }
                onResultado(error)
            } catch (e: Exception) {
                onResultado(mensajeError(e))
            } finally {
                _cargandoSesion.value = false
            }
        }
    }

    private fun cargarClientes() {
        viewModelScope.launch {
            runCatching { repository.listarRemotos() }
                .onSuccess { lista ->
                    _clientes.value = lista.count { it.rolNombre == Rol.CLIENTE }
                }
        }
    }

    private fun mensajeError(e: Exception): String = when (e) {
        is HttpException -> when (e.code()) {
            401 -> "Usuario o contraseña incorrectos."
            400 -> "Revisa los datos ingresados."
            403 -> "Tu cuenta está desactivada. Contacta con el administrador"
            else -> "Error del servidor (${e.code()})."
        }
        else -> "No se pudo conectar con el servidor."
    }
}
