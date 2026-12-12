package com.aleyleo.app.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.ui.components.Etiqueta
import com.aleyleo.app.ui.components.ImagenProducto
import com.aleyleo.app.ui.components.InsigniaStock
import com.aleyleo.app.ui.components.formatearPrecio
import com.aleyleo.app.viewmodel.CarritoViewModel
import com.aleyleo.app.viewmodel.ProductoViewModel
import kotlinx.coroutines.launch
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
@Composable
fun DetalleProductoScreen(
    productoId: Int,
    productoViewModel: ProductoViewModel,
    carritoViewModel: CarritoViewModel,
    esAdmin: Boolean,
    onVolver: () -> Unit,
    onIrCarrito: () -> Unit,
    onEditarProducto: (Int) -> Unit,
    onGestionarFotos: (Int) -> Unit,
    onEliminado: () -> Unit
) {
    val contexto = LocalContext.current
    val productos by productoViewModel.productos.collectAsStateWithLifecycle()
    val imagenes by productoViewModel.imagenes.collectAsStateWithLifecycle()
    val producto = productos.find { it.id == productoId }

    if (producto == null) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = "No encontramos esta pieza",
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            Button(onClick = onVolver) { Text("Volver al catálogo") }
        }
        return
    }

    val fotos = remember(imagenes, productoId) {
        imagenes.filter { it.productoId == productoId }.sortedBy { it.orden }
    }
    val rutas=remember(fotos,producto){
        if(fotos.isNotEmpty()){
            fotos.map { it.ruta }
        } else{
            listOfNotNull(producto.imagenUrl.takeIf { it.isNotEmpty() })
        }
    }
    val paginas = rutas.size.coerceAtLeast(1)
    val pagerState = rememberPagerState(pageCount = { paginas })
    val alcance = rememberCoroutineScope()

    var cantidad by remember(productoId) { mutableIntStateOf(1) }
    var mostrarGaleria by remember { mutableStateOf(false) }
    var mostrarMenu by remember { mutableStateOf(false) }
    var confirmarCambioActivo by remember { mutableStateOf(false) }
    val maximo = producto.stock.coerceAtLeast(1)

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            when{
                esAdmin->{
                    PanelAdministracion(
                        activo=producto.activo,
                        onEditar={onEditarProducto(producto.id)},
                        onFotos = {onGestionarFotos(producto.id)},
                        onCambiarActivo = {confirmarCambioActivo = true}
                    )
                }
                !producto.activo ->{
                    PanelNoDisponible(onVolver =onVolver)
                }
                else ->{
                    PanelCompra(
                        cantidad=cantidad,
                        maximo=maximo,
                        stock=producto.stock,
                        onMenos={ if (cantidad > 1) cantidad--},
                        onMas={if (cantidad<maximo)cantidad++},
                        onAgregar = {
                            if (producto.stock<=0){
                                Toast.makeText(contexto, "Esta pieza está agotada",Toast.LENGTH_SHORT).show()
                            }else{
                                carritoViewModel.agregarProducto(
                                    producto=producto,
                                    cantidad=cantidad,
                                    imagenRuta = rutas.firstOrNull().orEmpty()
                                )
                                Toast.makeText(contexto,"Agregado al carrito ",Toast.LENGTH_SHORT).show()
                            }
                        },
                        onIrCarrito = onIrCarrito

                    )
                }

            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(330.dp)
            ) {
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pagina ->
                    ImagenProducto(
                        ruta = rutas.getOrNull(pagina),
                        categoria = producto.categoria,
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(enabled = rutas.isNotEmpty()) { mostrarGaleria = true },
                        contentScale = ContentScale.Crop
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BotonCircular(
                        icono = Icons.AutoMirrored.Filled.ArrowBack,
                        descripcion = "Volver",
                        onClick = onVolver
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {

                        if (esAdmin || producto.activo){
                            BotonCircular(
                                icono = if (producto.esFavorito) Icons.Filled.Favorite
                                else Icons.Outlined.FavoriteBorder,
                                descripcion = "Favorito",
                                onClick = { productoViewModel.cambiarFavorito(producto) },
                                tint = if (producto.esFavorito) MaterialTheme.colorScheme.primary
                                else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (esAdmin) {
                            Box {
                                BotonCircular(
                                    icono = Icons.Filled.MoreVert,
                                    descripcion = "Opciones de administración",
                                    onClick = { mostrarMenu = true }
                                )
                                DropdownMenu(
                                    expanded = mostrarMenu,
                                    onDismissRequest = { mostrarMenu = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Editar pieza") },
                                        leadingIcon = { Icon(Icons.Filled.Edit, contentDescription = null) },
                                        onClick = {
                                            mostrarMenu = false
                                            onEditarProducto(producto.id)
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Gestionar fotos") },
                                        leadingIcon = { Icon(Icons.Filled.PhotoLibrary, contentDescription = null) },
                                        onClick = {
                                            mostrarMenu = false
                                            onGestionarFotos(producto.id)
                                        }
                                    )

                                    DropdownMenuItem(
                                        text = {
                                            Text(if (producto.activo) "Desactivar pieza" else "Reactivar pieza")
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = if (producto.activo) Icons.Filled.VisibilityOff
                                                else Icons.Filled.Visibility,
                                                contentDescription = null
                                            )
                                        },
                                        onClick = {
                                            mostrarMenu = false
                                            confirmarCambioActivo = true
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (rutas.size > 1) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "${pagerState.currentPage + 1} / ${rutas.size}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }
                }

                Surface(
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shape = RoundedCornerShape(50),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text(
                        text = producto.categoria.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            if (rutas.size > 1) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    itemsIndexed(rutas) { indice, ruta ->
                        val seleccionada = pagerState.currentPage == indice
                        Surface(
                            onClick = {
                                alcance.launch { pagerState.animateScrollToPage(indice) }
                            },
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            modifier = Modifier
                                .size(64.dp)
                                .then(
                                    if (seleccionada) Modifier.border(
                                        2.dp,
                                        MaterialTheme.colorScheme.primary,
                                        RoundedCornerShape(14.dp)
                                    ) else Modifier
                                )
                        ) {
                            ImagenProducto(
                                ruta = ruta,
                                categoria = producto.categoria,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Column(modifier = Modifier.padding(horizontal = 20.dp)) {
                Spacer(Modifier.height(if (rutas.size > 1) 6.dp else 20.dp))

                Etiqueta(texto = "Pieza artesanal")
                Spacer(Modifier.height(8.dp))
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = formatearPrecio(producto.precio),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    InsigniaStock(stock = producto.stock)
                }

                Spacer(Modifier.height(20.dp))

                Text(
                    text = producto.descripcion,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(Modifier.height(24.dp))

                Text(
                    text = "Ficha de la pieza",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(12.dp))

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(
                            1.dp,
                            MaterialTheme.colorScheme.outlineVariant,
                            RoundedCornerShape(22.dp)
                        )
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        FilaFicha("Materiales y técnica", producto.materialesTecnica)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        FilaFicha("Categoría", producto.categoria)
                        HorizontalDivider(
                            modifier = Modifier.padding(vertical = 12.dp),
                            color = MaterialTheme.colorScheme.outlineVariant
                        )
                        FilaFicha("Código de la pieza", producto.codigoQr)
                    }
                }

                Spacer(Modifier.height(22.dp))

                Text(
                    text = "Cada creación es irrepetible: pequeñas variaciones de color y forma son parte de su carácter artesanal.",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Start
                )

                Spacer(Modifier.height(22.dp))
            }
        }
    }

    if (mostrarGaleria) {
        VisorGaleria(
            rutas = rutas,
            categoria = producto.categoria,
            paginaInicial = pagerState.currentPage,
            onCerrar = { mostrarGaleria = false }
        )
    }

    if (confirmarCambioActivo) {
        val desactivar = producto.activo
        AlertDialog(
            onDismissRequest = { confirmarCambioActivo = false },
            icon = {
                Icon(
                    imageVector = if (desactivar) Icons.Filled.VisibilityOff
                    else Icons.Filled.Visibility,
                    contentDescription = null,
                    tint = if (desactivar) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.primary
                )
            },
            title = {
                Text(if (desactivar) "¿Desactivar esta pieza?" else "¿Reactivar esta pieza?")
            },
            text = {
                Text(
                    if (desactivar) {
                        "Dejará de mostrarse en el catálogo, pero se conserva el historial y puedes reactivarla después."
                    } else {
                        "Volverá a mostrarse en el catálogo y podrá recibir pedidos."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmarCambioActivo = false
                        productoViewModel.cambiarActivo(producto, !desactivar) { error ->
                            if (error == null) {
                                Toast.makeText(
                                    contexto,
                                    if (desactivar) "Pieza desactivada" else "Pieza reactivada",
                                    Toast.LENGTH_SHORT
                                ).show()
                            } else {
                                Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    shape = RoundedCornerShape(50)
                ) {
                    Text(if (desactivar) "Desactivar" else "Reactivar")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarCambioActivo = false }) {
                    Text("Cancelar")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }
}
@Composable
private fun PanelNoDisponible(onVolver: () -> Unit) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Producto no disponible",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Esta pieza fue desactivada del catálogo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(12.dp))
            OutlinedButton(
                onClick = onVolver,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50)
            ) {
                Text("Volver al catálogo")
            }
        }
    }
}
@Composable
private fun PanelCompra(
    cantidad: Int,
    maximo: Int,
    stock: Int,
    onMenos: () -> Unit,
    onMas: () -> Unit,
    onAgregar: () -> Unit,
    onIrCarrito: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (stock > 0) {
                    SelectorCantidad(
                        cantidad = cantidad,
                        onMenos = onMenos,
                        onMas = onMas
                    )
                }

                Button(
                    onClick = onAgregar,
                    enabled = stock > 0,
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.ShoppingBag,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text(
                        text = if (stock > 0) "Agregar al carrito" else "Sin stock",
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "¿Ya la agregaste?",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = onIrCarrito,
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        horizontal = 6.dp,
                        vertical = 0.dp
                    )
                ) {
                    Text("Ver mi carrito", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun PanelAdministracion(
    activo: Boolean,
    onEditar: () -> Unit,
    onFotos: () -> Unit,
    onCambiarActivo: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AdminPanelSettings,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(21.dp)
                    )
                }
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Panel de administración",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Gestiona esta pieza del catálogo",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = onEditar,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Editar")
                }
                OutlinedButton(
                    onClick = onFotos,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(Icons.Filled.PhotoLibrary, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Fotos")
                }
            }
            TextButton(
                onClick = onCambiarActivo,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = if (activo) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = null,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text(if (activo) "Desactivar pieza" else "Reactivar pieza")
            }

        }
    }
}

@Composable
private fun VisorGaleria(
    rutas: List<String>,
    categoria: String,
    paginaInicial: Int,
    onCerrar: () -> Unit
) {
    Dialog(
        onDismissRequest = onCerrar,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val pagerState = rememberPagerState(
                    initialPage = paginaInicial.coerceIn(
                        0,
                        (rutas.size - 1).coerceAtLeast(0)
                    ),
                    pageCount = { rutas.size.coerceAtLeast(1) }
                )

                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize()
                ) { pagina ->
                    ImagenZoom(
                        ruta = rutas.getOrNull(pagina),
                        categoria = categoria,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                IconButton(
                    onClick = onCerrar,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .statusBarsPadding()
                        .padding(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = "Cerrar galería",
                        tint = Color.White
                    )
                }

                if (rutas.size > 1) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${rutas.size}",
                        color = Color.White,
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .navigationBarsPadding()
                            .padding(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ImagenZoom(
    ruta: String?,
    categoria: String,
    modifier: Modifier = Modifier
) {
    var escala by remember(ruta) { mutableFloatStateOf(1f) }
    var desplazamiento by remember(ruta) { mutableStateOf(Offset.Zero) }

    Box(
        modifier = modifier.pointerInput(ruta) {
            detectTransformGestures { _, pan, zoom, _ ->
                escala = (escala * zoom).coerceIn(1f, 4f)
                desplazamiento = if (escala > 1f) desplazamiento + pan else Offset.Zero
            }
        },
        contentAlignment = Alignment.Center
    ) {
        ImagenProducto(
            ruta = ruta,
            categoria = categoria,
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(
                    scaleX = escala,
                    scaleY = escala,
                    translationX = desplazamiento.x,
                    translationY = desplazamiento.y
                ),
            contentScale = ContentScale.Fit
        )
    }
}

@Composable
private fun BotonCircular(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    descripcion: String,
    onClick: () -> Unit,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface
) {
    Box(
        modifier = Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.92f))
    ) {
        IconButton(onClick = onClick) {
            Icon(
                imageVector = icono,
                contentDescription = descripcion,
                tint = tint,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

@Composable
private fun FilaFicha(etiqueta: String, valor: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = valor,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1.3f)
        )
    }
}

@Composable
private fun SelectorCantidad(
    cantidad: Int,
    onMenos: () -> Unit,
    onMas: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceVariant
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onMenos, enabled = cantidad > 1, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.Remove, contentDescription = "Quitar una", modifier = Modifier.size(17.dp))
            }
            Text(
                text = cantidad.toString(),
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.padding(horizontal = 2.dp)
            )
            IconButton(onClick = onMas, modifier = Modifier.size(40.dp)) {
                Icon(Icons.Filled.Add, contentDescription = "Agregar una", modifier = Modifier.size(17.dp))
            }
        }
    }
}
