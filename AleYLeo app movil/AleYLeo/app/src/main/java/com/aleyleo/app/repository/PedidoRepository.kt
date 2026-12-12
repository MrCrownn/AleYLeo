package com.aleyleo.app.repository

import com.aleyleo.app.data.remote.RetrofitClient
import com.aleyleo.app.data.remote.aDetalle
import com.aleyleo.app.data.remote.aPedido
import com.aleyleo.app.data.remote.dto.CrearSolicitudRequest
import com.aleyleo.app.data.remote.dto.SolicitudDto
import com.aleyleo.app.model.Pedido
import com.aleyleo.app.model.PedidoDetalle

data class PedidoConDetalles(
    val pedido: Pedido,
    val detalles: List<PedidoDetalle>
)

class PedidoRepository{

    suspend fun listarTodas(): List<PedidoConDetalles> =
        RetrofitClient.pedidos.listarTodas().map { it.aPedidoConDetalles() }

    suspend fun listarPorUsuario(usuarioId: Int): List<PedidoConDetalles> =
        RetrofitClient.pedidos.listarPorUsuario(usuarioId.toLong())
            .map { it.aPedidoConDetalles() }

    suspend fun cambiarEstadoRemoto(pedidoId: Int, estado: String) {
        val response = RetrofitClient.pedidos.cambiarEstado(pedidoId.toLong(), estado)
        if (!response.isSuccessful) {
            throw IllegalStateException("No se pudo cambiar el estado (${response.code()}).")
        }
    }
    suspend fun crearRemoto(solicitud: CrearSolicitudRequest): String?{
        val response= RetrofitClient.pedidos.crear(solicitud)
        return if (response.isSuccessful){
            null
        }else{
            response.errorBody()?.string()?.trim('"')?:"No se puede generar el pedido"
        }
    }
    private fun SolicitudDto.aPedidoConDetalles(): PedidoConDetalles {
        val pedido = aPedido()
        return PedidoConDetalles(
            pedido = pedido,
            detalles = detalles.orEmpty().map { it.aDetalle(pedido.id) }
        )
    }
}