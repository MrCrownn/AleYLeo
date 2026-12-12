package com.aleyleo.app.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.dao.ProductoDao
import com.aleyleo.app.database.AppDatabase
import com.aleyleo.app.model.CarritoItem
import com.aleyleo.app.model.Producto
import com.aleyleo.app.model.Rol
import com.aleyleo.app.repository.CarritoRepository
import com.aleyleo.app.session.SesionActual
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class CarritoViewModel(application: Application): AndroidViewModel(application) {
    private val repository: CarritoRepository

    /** Consultamos el stock actual del producto antes de modificar el carrito. */
    private val productoDao: ProductoDao

    /** `0` es el carrito de invitado; cada clienta ve únicamente el suyo. */
    private val usuarioId: Flow<Int> = SesionActual.usuario
        .map { it?.id ?: 0 }
        .distinctUntilChanged()

    val itemsCarrito: StateFlow<List<CarritoItem>>

    /** Avisos para la UI (por ejemplo, cuando se alcanza el stock disponible). */
    private val _aviso = MutableStateFlow<String?>(null)
    val aviso: StateFlow<String?> = _aviso.asStateFlow()

    init{
        val db = AppDatabase.getDatabase(application)
        productoDao = db.productoDao()
        repository = CarritoRepository(db.carritoDao())
        itemsCarrito = usuarioId
            .flatMapLatest { id -> repository.itemsCarrito(id) }
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5000),
                emptyList()
            )

        // Si alguien compró como invitado y luego inicia sesión como clienta,
        // sus piezas se suman al carrito de su cuenta. La administradora no compra.
        viewModelScope.launch {
            SesionActual.usuario.collect { usuario ->
                if (usuario != null && !Rol.esAdmin(usuario)) {
                    repository.fusionarInvitado(usuario.id)
                    ajustarCantidadesAlStock(usuario.id)
                }
            }
        }
    }

    private fun idUsuarioActual(): Int = SesionActual.usuario.value?.id ?: 0

    fun limpiarAviso(){
        _aviso.value = null
    }

    fun agregarProducto(producto: Producto, cantidad: Int = 1, imagenRuta: String = ""){
        if (Rol.esAdmin(SesionActual.usuario.value)) return
        viewModelScope.launch {
            val stock = productoDao.productoPorId(producto.id)?.stock ?: producto.stock
            if (stock <= 0){
                _aviso.value = "\"${producto.nombre}\" está agotada."
                return@launch
            }

            val idUsuario = idUsuarioActual()
            val actual = repository.itemsCarrito(idUsuario).first()
            val existente = actual.find { it.productoId == producto.id }
            val cantidadActual = existente?.cantidad ?: 0

            if (cantidadActual >= stock){
                _aviso.value = mensajeStock(producto.nombre, stock)
                return@launch
            }

            val solicitada = cantidadActual + cantidad
            val nuevaCantidad = solicitada.coerceAtMost(stock)
            if (nuevaCantidad < solicitada){
                _aviso.value = mensajeStock(producto.nombre, stock)
            }

            if (existente != null){
                repository.carritoActualizar(
                    existente.copy(cantidad = nuevaCantidad)
                )
            }
            else{
                repository.carritoAlmacenar(
                    CarritoItem(
                        productoId = producto.id,
                        nombre = producto.nombre,
                        precioUnitario = producto.precio,
                        cantidad = nuevaCantidad,
                        categoria = producto.categoria,
                        usuarioId = idUsuario,
                        imagenRuta = imagenRuta
                    )
                )
            }
        }
    }

    fun sumarCantidad(item: CarritoItem){
        viewModelScope.launch {
            // Releemos el ítem para no perder pulsaciones rápidas y usar la cantidad real.
            val actual = repository.itemsCarrito(item.usuarioId).first()
                .find { it.id == item.id } ?: return@launch
            val stock = productoDao.productoPorId(actual.productoId)?.stock ?: 0
            if (stock <= 0){
                _aviso.value = "\"${actual.nombre}\" ya no tiene stock disponible."
                return@launch
            }
            if (actual.cantidad >= stock){
                _aviso.value = mensajeStock(actual.nombre, stock)
                return@launch
            }
            repository.carritoActualizar(actual.copy(cantidad = actual.cantidad + 1))
        }
    }

    fun restarCantidad(item: CarritoItem){
        viewModelScope.launch{
            if(item.cantidad >1){
                repository.carritoActualizar(item.copy(cantidad = item.cantidad-1))
            }
            else{
                repository.carritoEliminar(item)
            }
        }
    }

    fun eliminarItem(item: CarritoItem){
        viewModelScope.launch {
            repository.carritoEliminar(item)
        }
    }

    fun vaciarCarrito(){
        viewModelScope.launch{
            repository.carritoVaciar(idUsuarioActual())
        }
    }

    /** Evita que el carrito quede por encima del stock tras fusionar el de invitado. */
    private suspend fun ajustarCantidadesAlStock(usuarioId: Int) {
        var ajustado = false
        repository.itemsCarrito(usuarioId).first().forEach { item ->
            val stock = productoDao.productoPorId(item.productoId)?.stock ?: 0
            when {
                stock <= 0 -> {
                    repository.carritoEliminar(item)
                    ajustado = true
                }
                item.cantidad > stock -> {
                    repository.carritoActualizar(item.copy(cantidad = stock))
                    ajustado = true
                }
            }
        }
        if (ajustado) {
            _aviso.value = "Ajustamos las cantidades de tu carrito al stock disponible."
        }
    }

    private fun mensajeStock(nombre: String, stock: Int): String =
        "Solo hay ${if (stock == 1) "1 unidad" else "$stock unidades"} de \"$nombre\" disponibles."
}
