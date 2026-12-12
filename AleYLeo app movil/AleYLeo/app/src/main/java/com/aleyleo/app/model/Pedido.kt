package com.aleyleo.app.model

/**
 * Solicitud de compra. Refleja `SolicitudPedido` de `ms-pedidos`:
 * idSolicitud, idUsuario, fechaSolicitud, estado, direccionDespacho,
 * metodoPagoSimulado, total y detalles.
 */
data class Pedido(
    val id: Int = 0,
    val usuarioId: Int,
    val clienteNombre: String,
    val clienteMail: String = "",
    val fecha: Long = System.currentTimeMillis(),
    val estado: String = EstadoPedido.GENERADA,
    val total: Int,
    val direccion: String = "",
    val metodoPagoSimulado: String = "TARJETA_DEBITO"
)

/** Línea de detalle. Refleja `DetalleSolicitud` de `ms-pedidos`. */
data class PedidoDetalle(
    val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val nombre: String,
    val categoria: String,
    val precioUnitario: Int,
    val cantidad: Int,
    val subtotal: Int = precioUnitario * cantidad
)

/** Estados de `SolicitudPedido.EstadoSolicitud` en `ms-pedidos`. */
object EstadoPedido {
    const val GENERADA = "GENERADA"
    const val RECIBIDA = "RECIBIDA"
    const val EN_PREPARACION = "EN_PREPARACION"
    const val FINALIZADA = "FINALIZADA"
    const val CANCELADA = "CANCELADA"

    /** Flujo normal de preparación (sin cancelación). */
    val flujo: List<String> = listOf(GENERADA, RECIBIDA, EN_PREPARACION, FINALIZADA)

    fun etiqueta(estado: String): String = when (estado) {
        GENERADA -> "Generada"
        RECIBIDA -> "Recibida"
        EN_PREPARACION -> "En preparación"
        FINALIZADA -> "Finalizada"
        CANCELADA -> "Cancelada"
        else -> estado
    }

    fun indice(estado: String): Int = flujo.indexOf(estado).coerceAtLeast(0)

    fun siguiente(estado: String): String? {
        val posicion = flujo.indexOf(estado)
        return if (posicion in 0 until flujo.lastIndex) flujo[posicion + 1] else null
    }

    fun anterior(estado: String): String? {
        val posicion = flujo.indexOf(estado)
        return if (posicion > 0) flujo[posicion - 1] else null
    }

    fun esFinal(estado: String): Boolean = estado == FINALIZADA

    fun esCancelada(estado: String): Boolean = estado == CANCELADA
}
