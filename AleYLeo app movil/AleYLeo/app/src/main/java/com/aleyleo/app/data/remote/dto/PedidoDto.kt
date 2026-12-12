package com.aleyleo.app.data.remote.dto

data class CrearSolicitudRequest(
    val idUsuario: Long,
    val clienteNombre: String,
    val clienteMail: String,
    val direccionDespacho: String,
    val metodoPagoSimulado: String ="TARJETA_DEBITO",
    val detalles: List<CrearDetalleRequest>
)
data class CrearDetalleRequest(
    val idProducto: Long,
    val nombreProducto: String,
    val cantidad: Int,
    val precioUnitario: Int,
    val subtotal: Int
)
data class SolicitudDto (
    val idSolicitud: Long?=null,
    val idUsuario: Long?=null,
    val clienteNombre: String?=null,
    val clienteMail: String?=null,
    val fechaSolicitud: String?=null,
    val estado: String?=null,
    val direccionDespacho: String?=null,
    val metodoPagoSimulado: String?=null,
    val total: Int?=null,
    val detalles: List <DetalleSolicitudDto>? =null
)
data class DetalleSolicitudDto(
    val idDetalle: Long?=null,
    val idProducto: Long?=null,
    val nombreProducto: String?=null,
    val cantidad: Int?=null,
    val precioUnitario: Int?=null,
    val subtotal: Int?=null
)