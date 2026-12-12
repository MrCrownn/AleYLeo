package com.aleyleo.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "usuario")
data class Usuario(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val nombre: String = "",
    val mail: String,
    val pass: String,
    val direccion: String = "",
    val rol: String = Rol.CLIENTE,
    val username: String = "",
    val telefono: String = ""
)


object Rol {
    const val ADMIN = "Admin"
    const val CLIENTE = "Cliente"

    fun esAdmin(usuario: Usuario?): Boolean {
        return usuario?.rol == ADMIN
    }

    fun etiqueta(rol: String): String = when (rol) {
        ADMIN -> "Administrador"
        else -> "Cliente"
    }
}
