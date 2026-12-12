package com.aleyleo.app.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.TarjetaProducto
import com.aleyleo.app.viewmodel.CarritoViewModel
import com.aleyleo.app.viewmodel.ProductoViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritosScreen(
    productoViewModel: ProductoViewModel,
    carritoViewModel: CarritoViewModel,
    esAdmin: Boolean,
    onVerDetalle: (Int) -> Unit,
    onVolver: () -> Unit,
    onIrCatalogo: () -> Unit
) {

    val favoritos by productoViewModel.favoritos.collectAsStateWithLifecycle()
    val favoritosVisibles = remember(favoritos) {
        favoritos.filter { it.activo }
    }
    val imagenes by productoViewModel.imagenes.collectAsStateWithLifecycle()
    val portadas = remember(imagenes,favoritosVisibles){
        val locales= imagenes.groupBy { it.productoId }
            .mapValues{(_,fotos)->fotos.minByOrNull { it.orden }?.ruta}
        favoritos.associate { producto->
            producto.id to (locales[producto.id] ?: producto.imagenUrl.ifBlank { null })
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Mis favoritos",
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
        if (favoritosVisibles.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.FavoriteBorder,
                    titulo = "Aún no tienes favoritos",
                    mensaje = "Toca el corazón de las piezas que te gusten para guardarlas aquí.",
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrCatalogo, shape = RoundedCornerShape(50)) {
                            Text("Explorar catálogo")
                        }
                    }
                )
            }
            return@Scaffold
        }

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(items = favoritosVisibles, key = { it.id }) { producto ->
                TarjetaProducto(
                    producto = producto,
                    onVerDetalle = { onVerDetalle(producto.id) },
                    onFavorito = { productoViewModel.cambiarFavorito(producto) },
                    onAgregarCarrito = {
                        carritoViewModel.agregarProducto(
                            producto = producto,
                            imagenRuta = portadas[producto.id].orEmpty()
                        )
                    },
                    imagenPortada = portadas[producto.id],
                    puedeComprar = !esAdmin
                )
            }
        }
    }
}
