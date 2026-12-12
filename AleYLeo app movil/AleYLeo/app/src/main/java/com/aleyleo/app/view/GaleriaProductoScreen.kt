package com.aleyleo.app.view

import android.widget.Toast
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.ProductoImagen
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.ImagenProducto
import com.aleyleo.app.viewmodel.ProductoViewModel

/**
 * Administración de las fotos existentes de una pieza: portada, orden y bajas.
 * La foto con menor `orden` es la que se muestra en el catálogo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GaleriaProductoScreen(
    productoId: Int,
    productoViewModel: ProductoViewModel,
    onVolver: () -> Unit
) {
    val contexto = LocalContext.current
    val productos by productoViewModel.productos.collectAsStateWithLifecycle()
    val imagenes by productoViewModel.imagenes.collectAsStateWithLifecycle()
    val producto = productos.find { it.id == productoId }

    val fotos = remember(imagenes, productoId) {
        imagenes.filter { it.productoId == productoId }.sortedBy { it.orden }
    }

    var fotoAEliminar by remember { mutableStateOf<ProductoImagen?>(null) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Fotos de la pieza",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onVolver) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (producto == null) {
                Text(
                    text = "No encontramos esta pieza.",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.align(Alignment.Center)
                )
            } else if (fotos.isEmpty()) {
                EstadoVacio(
                    icono = Icons.Filled.PhotoLibrary,
                    titulo = "Esta pieza aún no tiene fotos",
                    mensaje = "Las fotos de demostración viven en la base local. Esta pieza no tiene imágenes registradas.",
                    modifier = Modifier.align(Alignment.Center)
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 24.dp
                    ),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(modifier = Modifier.padding(bottom = 4.dp)) {
                            Text(
                                text = producto.nombre,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "La primera foto es la portada. Usa las flechas para cambiar el orden y la estrella para elegir la portada.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    itemsIndexed(fotos, key = { _, foto -> foto.id }) { indice, foto ->
                        TarjetaFotoAdministrable(
                            foto = foto,
                            indice = indice,
                            total = fotos.size,
                            categoria = producto.categoria,
                            onPortada = {
                                productoViewModel.marcarPortada(foto) { error ->
                                    if (error != null) {
                                        Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onMoverIzquierda = {
                                productoViewModel.moverImagen(foto, -1) { error ->
                                    if (error != null) {
                                        Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onMoverDerecha = {
                                productoViewModel.moverImagen(foto, 1) { error ->
                                    if (error != null) {
                                        Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                    }
                                }
                            },
                            onEliminar = { fotoAEliminar = foto }
                        )
                    }
                }
            }
        }
    }

    val fotoEliminar = fotoAEliminar
    if (fotoEliminar != null) {
        AlertDialog(
            onDismissRequest = { fotoAEliminar = null },
            icon = {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("¿Eliminar esta foto?") },
            text = { Text("La imagen se borrará de la galería de la pieza en la base local.") },
            confirmButton = {
                Button(
                    onClick = {
                        fotoAEliminar = null
                        productoViewModel.eliminarImagen(fotoEliminar) { error ->
                            if (error != null) {
                                Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Eliminar") }
            },
            dismissButton = {
                TextButton(onClick = { fotoAEliminar = null }) { Text("Cancelar") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
private fun TarjetaFotoAdministrable(
    foto: ProductoImagen,
    indice: Int,
    total: Int,
    categoria: String,
    onPortada: () -> Unit,
    onMoverIzquierda: () -> Unit,
    onMoverDerecha: () -> Unit,
    onEliminar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier
            .fillMaxWidth()
            .border(
                1.dp,
                MaterialTheme.colorScheme.outlineVariant,
                RoundedCornerShape(20.dp)
            )
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
            ) {
                ImagenProducto(
                    ruta = foto.ruta,
                    categoria = categoria,
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp)),
                    contentScale = ContentScale.Crop
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "#${indice + 1}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }

                if (indice == 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(Modifier.size(4.dp))
                            Text(
                                text = "Portada",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPortada, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = if (indice == 0) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = "Usar como portada",
                        tint = if (indice == 0) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
                Spacer(Modifier.weight(1f))
                IconButton(
                    onClick = onMoverIzquierda,
                    enabled = indice > 0,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Mover antes",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onMoverDerecha,
                    enabled = indice < total - 1,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = "Mover después",
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(onClick = onEliminar, modifier = Modifier.size(36.dp)) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Eliminar foto",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}
