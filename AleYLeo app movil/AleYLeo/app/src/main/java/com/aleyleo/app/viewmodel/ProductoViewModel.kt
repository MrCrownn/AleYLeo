package com.aleyleo.app.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.aleyleo.app.data.remote.dto.CategoriaDto
import com.aleyleo.app.data.remote.dto.CategoriaRefDto
import com.aleyleo.app.data.remote.dto.CategoriaRequest
import com.aleyleo.app.data.remote.dto.ProductoRequest
import com.aleyleo.app.database.AppDatabase
import com.aleyleo.app.model.Producto
import com.aleyleo.app.model.ProductoImagen
import com.aleyleo.app.repository.ProductoRepository
import com.aleyleo.app.util.ImagenProductoStorage
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProductoViewModel(application: Application) : AndroidViewModel(application) {
    private val contexto = application.applicationContext
    private val repository: ProductoRepository
    val productos: StateFlow<List<Producto>>
    val favoritos: StateFlow<List<Producto>>
    val imagenes: StateFlow<List<ProductoImagen>>
    private val _cargandoCatalogo= MutableStateFlow(false)
    val cargandoCatalogo: StateFlow<Boolean> = _cargandoCatalogo.asStateFlow()

    private val _errorCatalogo= MutableStateFlow<String?>(null)
    val errorCatalogo: StateFlow<String?> =_errorCatalogo.asStateFlow()
    private val _categorias= MutableStateFlow<List<CategoriaDto>>(emptyList())
    val categorias: StateFlow<List<CategoriaDto>> = _categorias.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = ProductoRepository(
            productoDao = db.productoDao(),
            imagenDao = db.productoImagenDao(),
            carritoDao = db.carritoDao()
        )
        productos = repository.productos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        favoritos = repository.favoritos.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        imagenes = repository.imagenes.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
        refrescarCatalogo()
        viewModelScope.launch {
            runCatching { repository.listarCategorias() }
                .onSuccess { _categorias.value = it }
        }
    }

    /** Primera foto (menor orden) de una pieza, usada como portada en tarjetas y carrito. */
    fun portadaDe(productoId: Int): String? {
        val local = imagenes.value
            .asSequence()
            .filter { it.productoId == productoId }
            .minByOrNull { it.orden }
            ?.ruta
        if (!local.isNullOrBlank()) return local

        return productos.value
            .find { it.id == productoId }
            ?.imagenUrl
            ?.takeIf { it.isNotBlank() }
    }

    fun cambiarFavorito(producto: Producto) {
        val productoActualizado = producto.copy(
            esFavorito = !producto.esFavorito
        )
        viewModelScope.launch {
            repository.productoActualizar(productoActualizado)
        }
    }

    /**
     * Crea o actualiza una pieza y adjunta las fotos nuevas.
     *
     * Para una pieza nueva las fotos viven en una carpeta temporal de la sesión
     * del formulario; al guardar se mueven a la carpeta definitiva del producto.
     */
    fun guardarProducto(
        producto: Producto,
        fotosNuevas: List<String>,
        sesionTemporal: String?,
        onResultado: (String?, Int?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val catalogo = repository.productos.first()
                val nombre = producto.nombre.trim()
                if (nombre.isBlank()) {
                    onResultado("El nombre de la pieza es obligatorio.", null)
                    return@launch
                }
                if (catalogo.any { it.id != producto.id && it.nombre.equals(nombre, ignoreCase = true) }) {
                    onResultado("Ya existe una pieza con ese nombre. Usa uno diferente.", null)
                    return@launch
                }
                if (producto.precio <= 0) {
                    onResultado("El precio debe ser mayor que cero.", null)
                    return@launch
                }
                if (producto.stock < 0) {
                    onResultado("El stock no puede ser negativo.", null)
                    return@launch
                }

                val codigo=producto.codigoQr.trim().ifBlank { siguienteCodigoQr(catalogo) }
                val base=producto.copy(nombre=nombre, codigoQr = codigo)

                val categoriaId = _categorias.value
                    .firstOrNull { it.nombre.equals(base.categoria, ignoreCase = true) }
                    ?.idCategoria
                    ?: run {
                        onResultado("Selecciona una categoría válida.", null)
                        return@launch
                    }
                val request = ProductoRequest(
                    nombre = base.nombre,
                    descripcion = base.descripcion,
                    materialesTecnica = base.materialesTecnica,
                    precio = base.precio,
                    stock = base.stock,
                    codigoQr = base.codigoQr,
                    imagenUrl = base.imagenUrl.ifBlank { null },
                    categoria= CategoriaRefDto(categoriaId)
                )
                val id = if(base.id ==0){
                    repository.crearRemoto(request)
                    repository.sincronizarCatalogo()
                    val creado=repository.productoPorNombre(base.nombre)
                    if(creado ==null){
                        onResultado("Se creó en el servidor, pero no se pudo refrescar el catálogo",null)
                        return@launch
                    }
                    creado.id
                }else{
                    val remoto =base.remoteId
                    if(remoto ==null){
                     onResultado("Está pieza no está en el servidor, recarga el catálogo. ",null)
                     return@launch
                    }
                    repository.actualizarRemoto(remoto, request)
                    repository.sincronizarCatalogo()
                    base.id
                }
                if (fotosNuevas.isNotEmpty()) {
                    val mapa = if (sesionTemporal != null) {
                        ImagenProductoStorage.moverTemporales(contexto, sesionTemporal, id)
                    } else {
                        emptyMap()
                    }
                    var orden = (repository.maxOrdenImagen(id) ?: -1) + 1
                    fotosNuevas.forEach { rutaTemporal ->
                        val rutaFinal = mapa[rutaTemporal] ?: rutaTemporal
                        repository.imagenAlmacenar(
                            ProductoImagen(
                                productoId = id,
                                ruta = rutaFinal,
                                orden = orden++
                            )
                        )
                    }
                } else if (sesionTemporal != null) {
                    // Limpia archivos que se hayan quedado en la sesión temporal.
                    ImagenProductoStorage.limpiarTemporal(contexto, sesionTemporal)
                }

                onResultado(null, id)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo guardar la pieza.", null)
            }
        }
    }

    fun prepararImagenesDesdeUri(
        uris: List<Uri>,
        sesionId: String,
        onResultado: (List<String>, String?) -> Unit
    ) {
        viewModelScope.launch {
            val rutas = mutableListOf<String>()
            var error: String? = null
            uris.forEach { uri ->
                runCatching {
                    ImagenProductoStorage.guardarDesdeUri(contexto, uri, -1, sesionId)
                }.onSuccess { rutas += it }
                    .onFailure { error = it.message ?: "No se pudo copiar una de las fotos." }
            }
            onResultado(rutas, error)
        }
    }

    fun prepararImagenDesdeUrl(
        url: String,
        sesionId: String,
        onResultado: (String?, String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val ruta = ImagenProductoStorage.guardarDesdeUrl(contexto, url.trim(), -1, sesionId)
                onResultado(ruta, null)
            } catch (e: Exception) {
                onResultado(null, e.message ?: "No se pudo descargar la imagen.")
            }
        }
    }

    fun agregarImagenesDesdeUri(
        productoId: Int,
        uris: List<Uri>,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                var orden = (repository.maxOrdenImagen(productoId) ?: -1) + 1
                uris.forEach { uri ->
                    val ruta = ImagenProductoStorage.guardarDesdeUri(contexto, uri, productoId, null)
                    repository.imagenAlmacenar(
                        ProductoImagen(productoId = productoId, ruta = ruta, orden = orden++)
                    )
                }
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudieron agregar las fotos.")
            }
        }
    }

    fun agregarImagenDesdeUrl(
        productoId: Int,
        url: String,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                val ruta = ImagenProductoStorage.guardarDesdeUrl(contexto, url.trim(), productoId, null)
                val orden = (repository.maxOrdenImagen(productoId) ?: -1) + 1
                repository.imagenAlmacenar(
                    ProductoImagen(productoId = productoId, ruta = ruta, orden = orden)
                )
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo descargar la imagen.")
            }
        }
    }

    fun eliminarImagen(imagen: ProductoImagen, onResultado: (String?) -> Unit = {}) {
        viewModelScope.launch {
            try {
                ImagenProductoStorage.eliminarArchivo(contexto, imagen.ruta)
                repository.imagenEliminar(imagen)
                reordenarProducto(imagen.productoId)
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo eliminar la foto.")
            }
        }
    }

    fun marcarPortada(imagen: ProductoImagen, onResultado: (String?) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val fotos = repository.imagenesDe(imagen.productoId).sortedBy { it.orden }
                val ordenadas = listOf(imagen) + fotos.filter { it.id != imagen.id }
                repository.imagenesReordenar(imagen.productoId, ordenadas.map { it.id })
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo cambiar la portada.")
            }
        }
    }

    fun moverImagen(imagen: ProductoImagen, direccion: Int, onResultado: (String?) -> Unit = {}) {
        viewModelScope.launch {
            try {
                val fotos = repository.imagenesDe(imagen.productoId)
                    .sortedBy { it.orden }
                    .toMutableList()
                val indice = fotos.indexOfFirst { it.id == imagen.id }
                val destino = indice + direccion
                if (indice >= 0 && destino in fotos.indices) {
                    val auxiliar = fotos[indice]
                    fotos[indice] = fotos[destino]
                    fotos[destino] = auxiliar
                    repository.imagenesReordenar(imagen.productoId, fotos.map { it.id })
                }
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo reordenar la foto.")
            }
        }
    }

    fun eliminarProducto(producto: Producto, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                producto.remoteId?.let { repository.eliminarRemoto(it) }
                repository.imagenesDe(producto.id).forEach { imagen->
                    ImagenProductoStorage.eliminarArchivo(contexto, imagen.ruta)
                }
                ImagenProductoStorage.eliminarCarpetaProducto(contexto,producto.id)
                repository.productoEliminar(producto)
                repository.sincronizarCatalogo()
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo eliminar la pieza.")
            }
        }
    }

    fun descartarTemporales(sesionId: String) {
        ImagenProductoStorage.limpiarTemporal(contexto, sesionId)
    }

    fun eliminarArchivo(ruta: String) {
        ImagenProductoStorage.eliminarArchivo(contexto, ruta)
    }

    private suspend fun reordenarProducto(productoId: Int) {
        val restantes = repository.imagenesDe(productoId).sortedBy { it.orden }
        repository.imagenesReordenar(productoId, restantes.map { it.id })
    }

    private fun siguienteCodigoQr(catalogo: List<Producto>): String {
        val usados = catalogo.mapNotNull { producto ->
            producto.codigoQr.substringAfterLast('-').toIntOrNull()
        }
        val siguiente = (usados.maxOrNull() ?: 0) + 1
        return "ALEYLEO-QR-" + siguiente.toString().padStart(3, '0')
    }
    fun eliminarCategoria(id: Int, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                repository.eliminarCategoriaRemota(id)
                _categorias.value = repository.listarCategorias()
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo eliminar la categoría.")
            }
        }
    }
    fun cambiarActivo(producto: Producto, activo: Boolean, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            try {
                val remoto = producto.remoteId
                    ?: return@launch onResultado("La pieza no existe en el servidor.")
                repository.cambiarActivoRemoto(remoto, activo)
                repository.sincronizarCatalogo()
                if (!activo) repository.quitarDeCarritos(producto.id)
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo cambiar el estado.")
            }
        }
    }
    fun crearCategoria(
        nombre: String,
        descripcion: String,
        onResultado: (String?) -> Unit
    ) {
        viewModelScope.launch {
            try {
                repository.crearCategoriaRemota(
                    CategoriaRequest(
                        nombre = nombre.trim(),
                        descripcion = descripcion.trim(),
                        imagenUrl = ""
                    )
                )
                _categorias.value = repository.listarCategorias()
                onResultado(null)
            } catch (e: Exception) {
                onResultado(e.message ?: "No se pudo crear la categoría.")
            }
        }
    }

    fun refrescarCatalogo(){
        viewModelScope.launch {
            _cargandoCatalogo.value=true
            try {
                repository.sincronizarCatalogo()
                _errorCatalogo.value=null
            }catch (e: Exception){
                _errorCatalogo.value=e.message?: "No se pudo cargar el catálogo."
            }finally {
                _cargandoCatalogo.value =false
            }
        }
    }
}
