package com.aleyleo.app.data.remote.dto

data class AuditoriaDto(
    val idLog: Long?=null,
    val idUsuario:Long?=null,
    val descripcionAccion: String? = null,
    val tablaAfectada: String?=null,
    val fechaHora: String?=null
)