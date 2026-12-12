package com.aleyleo.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "producto")
data class Producto (
    @PrimaryKey(autoGenerate = true)
    val id: Int  = 0,
    val remoteId:Long?=null,
    val nombre: String,
    val categoria: String,
    val descripcion: String,
    val materialesTecnica: String,
    val precio: Int,
    val stock: Int,
    val codigoQr: String ="",
    val esFavorito:Boolean = false,
    /*Imagen de portada que viene del backend*/
    val imagenUrl:String= "",
    val activo: Boolean= true
){
}