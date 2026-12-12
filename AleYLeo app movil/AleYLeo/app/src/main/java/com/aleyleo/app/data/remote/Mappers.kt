package com.aleyleo.app.data.remote

import com.aleyleo.app.data.remote.dto.ProductoDto
import com.aleyleo.app.model.Producto
import com.aleyleo.app.data.remote.dto.LoginResponse
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.data.remote.dto.DetalleSolicitudDto
import com.aleyleo.app.data.remote.dto.SolicitudDto
import com.aleyleo.app.model.Pedido
import com.aleyleo.app.model.PedidoDetalle
import java.time.LocalDateTime
import java.time.ZoneId

fun SolicitudDto.aPedido(): Pedido = Pedido(
    id = idSolicitud?.toInt() ?: 0,
    usuarioId = idUsuario?.toInt() ?: 0,
    clienteNombre = clienteNombre.orEmpty().ifBlank { "Cliente" },
    clienteMail = clienteMail.orEmpty(),
    fecha = fechaSolicitud.fechaAMillis(),
    estado = estado.orEmpty().ifBlank { "GENERADA" },
    total = total ?: 0,
    direccion = direccionDespacho.orEmpty(),
    metodoPagoSimulado = metodoPagoSimulado.orEmpty().ifBlank { "TARJETA_DEBITO" }
)
fun DetalleSolicitudDto.aDetalle(pedidoId: Int): PedidoDetalle = PedidoDetalle(
    id = idDetalle?.toInt() ?: 0,
    pedidoId = pedidoId,
    productoId = idProducto?.toInt() ?: 0,
    nombre = nombreProducto.orEmpty(),
    categoria = "",
    precioUnitario = precioUnitario ?: 0,
    cantidad = cantidad ?: 0,
    subtotal = subtotal ?: ((precioUnitario ?: 0) * (cantidad ?: 0))
)

private fun String?.fechaAMillis(): Long {
    if (this.isNullOrBlank()) return System.currentTimeMillis()
    return runCatching {
        LocalDateTime.parse(this)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }.getOrDefault(System.currentTimeMillis())
}
fun ProductoDto.aProducto(): Producto= Producto(
    remoteId = idProducto,
    nombre = nombre.orEmpty(),
    categoria = categoria?.nombre.orEmpty(),
    descripcion=descripcion.orEmpty(),
    materialesTecnica = materialesTecnica.orEmpty(),
    precio = precio ?:0,
    stock = stock ?:0,
    codigoQr = codigoQr.orEmpty(),
    imagenUrl = RetrofitClient.urlCompleta(imagenUrl.orEmpty()),
    activo=activo?:true

)
fun LoginResponse.aUsuario(): Usuario = Usuario(
    id = id?.toInt() ?: 0,
    nombre = nombre.orEmpty().ifBlank { username.orEmpty() },
    mail = email.orEmpty(),
    pass = "",
    direccion = direccionEnvio.orEmpty(),
    rol = rol.orEmpty().ifBlank { "Cliente" },
    username = username.orEmpty(),
    telefono = telefono.orEmpty()
)
