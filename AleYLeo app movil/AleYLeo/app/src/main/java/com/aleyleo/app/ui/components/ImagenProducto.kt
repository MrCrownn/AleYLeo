package com.aleyleo.app.ui.components

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil3.compose.SubcomposeAsyncImage
import coil3.compose.SubcomposeAsyncImageContent
import coil3.request.ImageRequest
import coil3.request.crossfade

/**
 * Foto de una pieza con respaldo ilustrado.
 *
 * Si la ruta está vacía, la imagen no existe o falla la descarga, se dibuja la
 * ilustración de la categoría para que la interfaz nunca quede en blanco.
 *
 * Las fotos de demostración se guardan como
 * `android.resource://com.aleyleo.app/drawable/<nombre>`. Coil espera el id
 * numérico del recurso, por lo que aquí se resuelve el nombre antes de cargar.
 */
@Composable
fun ImagenProducto(
    ruta: String?,
    categoria: String,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    contentDescription: String? = null
) {
    if (ruta.isNullOrBlank()) {
        ArteArtesania(categoria = categoria, modifier = modifier)
        return
    }

    val contexto = LocalContext.current
    val modelo = remember(ruta, contexto) {
        if (ruta.startsWith("android.resource://")) {
            val nombre = ruta.substringAfterLast('/')
            val id = nombre.toIntOrNull()
                ?: contexto.resources.getIdentifier(nombre, "drawable", contexto.packageName)
            if (id != 0) id else ruta
        } else {
            ruta
        }
    }

    SubcomposeAsyncImage(
        model = ImageRequest.Builder(contexto)
            .data(modelo)
            .crossfade(true)
            .build(),
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        loading = {
            ArteArtesania(categoria = categoria, modifier = Modifier.fillMaxSize())
        },
        error = {
            ArteArtesania(categoria = categoria, modifier = Modifier.fillMaxSize())
        },
        success = {
            SubcomposeAsyncImageContent()
        }
    )
}
