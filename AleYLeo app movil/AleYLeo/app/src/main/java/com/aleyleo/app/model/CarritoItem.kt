package com.aleyleo.app.model

import androidx.room.Entity
import androidx.room.PrimaryKey


@Entity(tableName = "carrito")
data class CarritoItem (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val productoId: Int,
    val nombre: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val categoria: String = "",
    /** Cuenta dueña del carrito. `0` corresponde al carrito de invitado. */
    val usuarioId: Int = 0,
    /** Foto de portada al momento de agregar la pieza, para mostrarla en el carrito. */
    val imagenRuta: String = ""
){
}
