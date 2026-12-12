package com.aleyleo.app.data.remote.dto

data class CategoriaDto(
    val idCategoria: Int? =null,
    val nombre: String?=null
)

data class ImagenProductoDto(
    val ruta: String? = null,
    val orden: Int? = null
)

data class ProductoDto(
    val idProducto: Long? =null,
    val nombre: String?=null,
    val descripcion: String?=null,
    val materialesTecnica: String?=null,
    val precio:Int?=null,
    val stock: Int?=null,
    val imagenUrl: String?=null,
    val codigoQr: String?=null,
    val disponible: Boolean?=null,
    val categoria: CategoriaDto?=null,
    val imagenes: List<ImagenProductoDto>? = null,
    val activo: Boolean?=null
)
data class CategoriaRefDto(
    val idCategoria: Int? =null,
)
data class ProductoRequest(
    val nombre: String,
    val descripcion: String,
    val materialesTecnica: String,
    val precio: Int,
    val stock: Int,
    val codigoQr: String,
    val imagenUrl: String?=null,
    val categoria: CategoriaRefDto,
)

data class CategoriaRequest(
    val nombre: String,
    val descripcion: String = "",
    val imagenUrl: String = ""
)