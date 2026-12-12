package com.aleyleo.app.repository

import com.aleyleo.app.dao.CarritoDao
import com.aleyleo.app.dao.ProductoDao
import com.aleyleo.app.dao.ProductoImagenDao
import com.aleyleo.app.model.Producto
import com.aleyleo.app.model.ProductoImagen
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import com.aleyleo.app.data.remote.RetrofitClient
import com.aleyleo.app.data.remote.aProducto
import com.aleyleo.app.data.remote.dto.CategoriaDto
import com.aleyleo.app.data.remote.dto.CategoriaRequest
import com.aleyleo.app.data.remote.dto.ProductoRequest

class ProductoRepository(
    private val productoDao: ProductoDao,
    private val imagenDao: ProductoImagenDao,
    private val carritoDao: CarritoDao
) {
    val productos: Flow<List<Producto>> = productoDao.productoListar()
    val favoritos: Flow<List<Producto>> = productoDao.favoritosListar()
    val imagenes: Flow<List<ProductoImagen>> = imagenDao.listarTodas()

    suspend fun productoAlmacenar(producto: Producto): Int =
        productoDao.productoAlmacenar(producto).toInt()

    suspend fun productoActualizar(producto: Producto) {
        productoDao.productoActualizar(producto)
    }

    suspend fun productoEliminar(producto: Producto) {
        // Las fotos se eliminan en cascada; el carrito se limpia para todas las cuentas.
        carritoDao.carritoEliminarPorProducto(producto.id)
        productoDao.productoEliminar(producto)
    }

    suspend fun productoPorId(id: Int): Producto? = productoDao.productoPorId(id)

    suspend fun imagenesDe(productoId: Int): List<ProductoImagen> =
        imagenDao.listarPorProductoAhora(productoId)

    suspend fun imagenAlmacenar(imagen: ProductoImagen): Int =
        imagenDao.insertar(imagen).toInt()

    suspend fun imagenesAlmacenar(imagenes: List<ProductoImagen>) {
        imagenDao.insertarTodas(imagenes)
    }

    suspend fun imagenActualizar(imagen: ProductoImagen) {
        imagenDao.actualizar(imagen)
    }

    suspend fun imagenEliminar(imagen: ProductoImagen) {
        imagenDao.eliminar(imagen)
    }

    suspend fun imagenesEliminarPorProducto(productoId: Int) {
        imagenDao.eliminarPorProducto(productoId)
    }

    suspend fun imagenesReordenar(productoId: Int, idsEnOrden: List<Int>) {
        imagenDao.reordenar(productoId, idsEnOrden)
    }

    suspend fun maxOrdenImagen(productoId: Int): Int? = imagenDao.maxOrden(productoId)

    suspend fun contarImagenes(productoId: Int): Int = imagenDao.contar(productoId)

    suspend fun sincronizarCatalogo() = syncMutex.withLock {
        val remotos = RetrofitClient.catalogo.listar()
        val existentes = productoDao.productoListarAhora()
            .mapNotNull { producto -> producto.remoteId?.let { it to producto } }
            .toMap()

        remotos.forEach { dto ->
            val remoto = dto.aProducto()
            val remoteId = remoto.remoteId ?: return@forEach
            val local = existentes[remoteId]

            val localId = if (local == null) {
                productoDao.productoAlmacenar(remoto).toInt()
            } else {
                productoDao.productoActualizar(
                    remoto.copy(id = local.id, esFavorito = local.esFavorito)
                )
                local.id
            }

            val fotos = dto.imagenes.orEmpty()
                .sortedBy { it.orden ?: 0 }
                .mapNotNull { it.ruta }
            if (fotos.isNotEmpty()) {
                imagenDao.eliminarPorProducto(localId)
                fotos.forEachIndexed { indice, ruta ->
                    imagenDao.insertar(
                        ProductoImagen(
                            productoId = localId,
                            ruta = RetrofitClient.urlCompleta(ruta),
                            orden = indice
                        )
                    )
                }
            }
        }

        productoDao.eliminarSinRemoteId()
        productoDao.eliminarDuplicadosPorRemoteId()
        val idsRemotos = remotos.mapNotNull { it.idProducto }
        if (idsRemotos.isNotEmpty()) {
            productoDao.eliminarFueraDe(idsRemotos)
        }

    }
    suspend fun quitarDeCarritos(productoId: Int) {
        carritoDao.carritoEliminarPorProducto(productoId)
    }
    suspend fun listarCategorias(): List<CategoriaDto> =
        RetrofitClient.catalogo.listarCategorias()
    suspend fun productoPorNombre(nombre: String): Producto? =
        productoDao.productoListarAhora()
            .firstOrNull{ it.nombre.equals(nombre, ignoreCase = true)}

    suspend fun crearRemoto(request: ProductoRequest){
        val response = RetrofitClient.catalogo.crear(request)
        if(!response.isSuccessful){
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(),"No se pudo crear la pieza")
            )
        }
    }
    suspend fun actualizarRemoto(remoteId: Long, request: ProductoRequest){
        val response = RetrofitClient.catalogo.actualizar(remoteId, request)
        if(!response.isSuccessful){
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(),"No se pudo actualizar la pieza")
            )
        }
    }
    suspend fun eliminarRemoto(remoteId: Long){
        val response = RetrofitClient.catalogo.eliminar(remoteId)
        if(!response.isSuccessful){
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(),"No se pudo eliminar la pieza")
            )
        }
    }
    suspend fun eliminarCategoriaRemota(id: Int) {
        val response = RetrofitClient.catalogo.eliminarCategoria(id)
        if (!response.isSuccessful) {
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(), "No se pudo eliminar la categoría.")
            )
        }
    }
    suspend fun cambiarActivoRemoto(remoteId: Long, activo: Boolean) {
        val response = RetrofitClient.catalogo.cambiarActivo(remoteId, activo)
        if (!response.isSuccessful) {
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(), "No se pudo cambiar el estado.")
            )
        }
    }
    suspend fun crearCategoriaRemota(request: CategoriaRequest) {
        val response = RetrofitClient.catalogo.crearCategoria(request)
        if (!response.isSuccessful) {
            throw IllegalStateException(
                mensajeError(response.errorBody()?.string(), "No se pudo crear la categoría.")
            )
        }
    }

    private fun mensajeError(cuerpo: String?, porDefecto: String): String {
        val texto = cuerpo?.trim()?.trim('"').orEmpty()
        return if (texto.isBlank()) porDefecto else texto
    }
    companion object {
        /** Evita que dos pantallas sincronicen el catálogo al mismo tiempo. */
        private val syncMutex = Mutex()
    }
}
