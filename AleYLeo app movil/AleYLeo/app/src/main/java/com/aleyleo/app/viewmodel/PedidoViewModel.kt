package com.aleyleo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.data.remote.dto.CrearDetalleRequest
import com.aleyleo.app.data.remote.dto.CrearSolicitudRequest
import com.aleyleo.app.database.AppDatabase
import com.aleyleo.app.model.CarritoItem
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.Pedido
import com.aleyleo.app.model.PedidoDetalle
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.repository.PedidoRepository
import com.aleyleo.app.repository.ProductoRepository
import com.aleyleo.app.session.SesionActual
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PedidoViewModel(application: Application): AndroidViewModel(application){
    private val repository = PedidoRepository()
    private val productoRepository: ProductoRepository
    private val _pedidos= MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> =_pedidos.asStateFlow()
    private val _detalles = MutableStateFlow<List<PedidoDetalle>>(emptyList())
    val detalles: StateFlow<List<PedidoDetalle>> =_detalles.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        val db= AppDatabase.getDatabase(application)
        productoRepository= ProductoRepository(
            productoDao = db.productoDao(),
            imagenDao = db.productoImagenDao(),
            carritoDao = db.carritoDao()
        )
        viewModelScope.launch {
            SesionActual.usuario.collect{usuario ->
                if (usuario ==null){
                    _pedidos.value=emptyList()
                    _detalles.value=emptyList()
                    _error.value=null
                }else{
                    cargarPedidos()
                }
            }
        }
    }
    fun cargarPedidos(){
        viewModelScope.launch {
            _cargando.value=true
            try {
                val usuario= SesionActual.usuario.value
                if (usuario ==null){
                    _pedidos.value=emptyList()
                    _detalles.value=emptyList()
                    _error.value=null
                    return@launch
                }
                val remotos= if(Rol.esAdmin(usuario)){
                    repository.listarTodas()
                }else{
                    repository.listarPorUsuario(usuario.id  )
                }
                _pedidos.value= remotos.map { it.pedido }
                val catalogo = productoRepository.productos.first()
                _detalles.value=remotos.flatMap { it.detalles }.map{detalle ->
                    val categoria = catalogo.find {
                        it.remoteId == detalle.productoId.toLong()
                    }?.categoria
                        .orEmpty()
                    detalle.copy(categoria=categoria)
                }
                _error.value=null
            }catch (e: Exception){
                _error.value=e.message?:"No se pudieron cargar los pedidos"
            }finally {
                _cargando.value=false
            }
        }
    }
    fun cambiarEstado(pedidoId: Int, estado: String){
        viewModelScope.launch {
            try {
                repository.cambiarEstadoRemoto(pedidoId,estado)
                // Reflejamos el cambio de inmediato en la lista local...
                _pedidos.value = _pedidos.value.map { pedido ->
                    if (pedido.id == pedidoId) pedido.copy(estado = estado) else pedido
                }
                _error.value = null
                // ...y luego sincronizamos con el backend por si hubo otros cambios.
                cargarPedidos()
            }catch (e: Exception){
                _error.value=e.message?: "No se pudo cambiar el estado"
            }
        }
    }
    fun avanzarEstado(pedido: Pedido){
        EstadoPedido.siguiente(pedido.estado)?.let { cambiarEstado(pedido.id,it) }
    }
    fun retrocederEstado(pedido: Pedido){
        EstadoPedido.anterior(pedido.estado)?.let { cambiarEstado(pedido.id,it) }
    }
    fun crearPedido(
        usuario: Usuario,
        items: List<CarritoItem>,
        direccion: String,
        onResultado: (String?) -> Unit
    ) {
        if (items.isEmpty() || Rol.esAdmin(usuario)) return

        viewModelScope.launch {
            try {
                // Refrescamos el stock antes de validar: pudo cambiar desde que se agregó al carrito.
                runCatching { productoRepository.sincronizarCatalogo() }
                val catalogo = productoRepository.productos.first()

                val faltante = items.firstOrNull { item ->
                    val producto = catalogo.find { it.id == item.productoId }
                    producto == null || item.cantidad > producto.stock
                }
                if (faltante != null) {
                    val stock = catalogo.find { it.id == faltante.productoId }?.stock ?: 0
                    onResultado(
                        when {
                            stock <= 0 -> "\"${faltante.nombre}\" ya no tiene stock disponible. Ajusta tu carrito."
                            else -> "Solo quedan $stock " +
                                "${if (stock == 1) "unidad" else "unidades"} de \"${faltante.nombre}\". " +
                                "Reduce la cantidad en tu carrito."
                        }
                    )
                    return@launch
                }

                val detalles = items.mapNotNull { item ->
                    val producto = catalogo.find { it.id == item.productoId }
                    val remoteId = producto?.remoteId ?: return@mapNotNull null

                    CrearDetalleRequest(
                        idProducto = remoteId,
                        nombreProducto = item.nombre,
                        cantidad = item.cantidad,
                        precioUnitario = item.precioUnitario,
                        subtotal = item.precioUnitario * item.cantidad
                    )
                }

                if (detalles.size != items.size) {
                    onResultado("Hay productos del carrito que ya no están en el catálogo.")
                    return@launch
                }

                val solicitud = CrearSolicitudRequest(
                    idUsuario = usuario.id.toLong(),
                    clienteNombre = usuario.nombre.ifBlank { "Cliente" },
                    clienteMail = usuario.mail,
                    direccionDespacho = direccion.ifBlank { usuario.direccion },
                    metodoPagoSimulado = "TARJETA_DEBITO",
                    detalles = detalles
                )

                val error = repository.crearRemoto(solicitud)
                if (error != null) {
                    onResultado(error)
                    return@launch
                }

                // ms-pedidos descontó stock: refrescamos el catálogo.
                runCatching { productoRepository.sincronizarCatalogo() }

                // Recargamos para que aparezca el pedido nuevo.
                cargarPedidos()

                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo generar el pedido.")
            }
        }
    }
}
