package com.aleyleo.app.util

import android.content.Context
import android.net.Uri
import android.webkit.MimeTypeMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

/**
 * Guarda las fotos subidas por la administradora dentro del almacenamiento interno
 * de la app. Así las imágenes siguen disponibles aunque el proveedor original
 * (galería o URL) ya no exista.
 */
object ImagenProductoStorage {

    private const val CARPETA_RAIZ = "imagenes_producto"
    private const val PREFIJO_SESION = "sesion_"

    fun carpetaProducto(context: Context, productoId: Int): File =
        File(context.filesDir, "$CARPETA_RAIZ/producto_$productoId").apply { mkdirs() }

    fun carpetaTemporal(context: Context, sesionId: String): File =
        File(context.filesDir, "$CARPETA_RAIZ/$PREFIJO_SESION$sesionId").apply { mkdirs() }

    suspend fun guardarDesdeUri(
        context: Context,
        uri: Uri,
        productoId: Int,
        sesionId: String?
    ): String = withContext(Dispatchers.IO) {
        val tipo = context.contentResolver.getType(uri).orEmpty()
        if (tipo.isNotBlank() && !tipo.startsWith("image/")) {
            throw IOException("El archivo seleccionado no es una imagen")
        }
        val directorio = if (productoId > 0) {
            carpetaProducto(context, productoId)
        } else {
            carpetaTemporal(context, sesionId ?: UUID.randomUUID().toString())
        }
        val archivo = File(directorio, "img_${System.currentTimeMillis()}_${(1000..9999).random()}.${extension(tipo)}")

        context.contentResolver.openInputStream(uri)?.use { entrada ->
            archivo.outputStream().use { salida -> entrada.copyTo(salida) }
        } ?: throw IOException("No se pudo leer la imagen seleccionada")

        if (archivo.length() <= 0L) {
            archivo.delete()
            throw IOException("La imagen seleccionada está vacía")
        }
        Uri.fromFile(archivo).toString()
    }

    suspend fun guardarDesdeUrl(
        context: Context,
        url: String,
        productoId: Int,
        sesionId: String?
    ): String = withContext(Dispatchers.IO) {
        val conexion = (URL(url).openConnection() as HttpURLConnection).apply {
            connectTimeout = 20_000
            readTimeout = 30_000
            instanceFollowRedirects = true
            setRequestProperty("User-Agent", "AleYLeo/1.0 (Android)")
        }
        try {
            val codigo = conexion.responseCode
            if (codigo !in 200..299) {
                throw IOException("El servidor respondió con código $codigo")
            }
            val tipo = conexion.contentType.orEmpty()
            if (tipo.isNotBlank() && !tipo.startsWith("image/")) {
                throw IOException("La URL no apunta a una imagen")
            }
            val directorio = if (productoId > 0) {
                carpetaProducto(context, productoId)
            } else {
                carpetaTemporal(context, sesionId ?: UUID.randomUUID().toString())
            }
            val archivo = File(directorio, "url_${System.currentTimeMillis()}_${(1000..9999).random()}.${extension(tipo)}")

            conexion.inputStream.use { entrada ->
                archivo.outputStream().use { salida -> entrada.copyTo(salida) }
            }
            if (archivo.length() <= 0L) {
                archivo.delete()
                throw IOException("La imagen descargada está vacía")
            }
            Uri.fromFile(archivo).toString()
        } finally {
            conexion.disconnect()
        }
    }

    /**
     * Mueve las fotos de una sesión temporal a la carpeta definitiva del producto.
     * Devuelve un mapa rutaTemporal -> rutaDefinitiva.
     */
    suspend fun moverTemporales(
        context: Context,
        sesionId: String,
        productoId: Int
    ): Map<String, String> = withContext(Dispatchers.IO) {
        val origen = carpetaTemporal(context, sesionId)
        val destino = carpetaProducto(context, productoId)
        val mapa = mutableMapOf<String, String>()

        origen.listFiles()?.forEach { archivo ->
            if (!archivo.isFile) return@forEach
            val nuevo = File(destino, archivo.name)
            if (nuevo.exists()) nuevo.delete()
            val movido = archivo.renameTo(nuevo) || runCatching {
                archivo.copyTo(nuevo, overwrite = true)
                archivo.delete()
                true
            }.getOrDefault(false)
            if (movido) {
                mapa[Uri.fromFile(archivo).toString()] = Uri.fromFile(nuevo).toString()
            }
        }
        origen.delete()
        mapa
    }

    fun limpiarTemporal(context: Context, sesionId: String) {
        val carpeta = File(context.filesDir, "$CARPETA_RAIZ/$PREFIJO_SESION$sesionId")
        if (carpeta.exists()) carpeta.deleteRecursively()
    }

    fun eliminarCarpetaProducto(context: Context, productoId: Int) {
        val carpeta = File(context.filesDir, "$CARPETA_RAIZ/producto_$productoId")
        if (carpeta.exists()) carpeta.deleteRecursively()
    }

    /** Borra un archivo solo si está dentro de la carpeta interna de imágenes de la app. */
    fun eliminarArchivo(context: Context, ruta: String) {
        if (!ruta.startsWith("file://")) return
        val rutaArchivo = Uri.parse(ruta).path ?: return
        val archivo = File(rutaArchivo)
        val raiz = File(context.filesDir, CARPETA_RAIZ).canonicalFile
        val candidato = runCatching { archivo.canonicalFile }.getOrNull() ?: return
        if (candidato.path.startsWith(raiz.path)) {
            candidato.delete()
        }
    }

    private fun extension(tipo: String): String {
        val desdeMime = MimeTypeMap.getSingleton()
            .getExtensionFromMimeType(tipo.substringBefore(';').trim())
        return when {
            desdeMime != null -> desdeMime
            tipo.contains("png", ignoreCase = true) -> "png"
            tipo.contains("webp", ignoreCase = true) -> "webp"
            tipo.contains("gif", ignoreCase = true) -> "gif"
            else -> "jpg"
        }
    }
}
