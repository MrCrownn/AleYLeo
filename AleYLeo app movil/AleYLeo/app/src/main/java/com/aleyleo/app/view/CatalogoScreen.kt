package com.aleyleo.app.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.ui.components.ArteArtesania
import com.aleyleo.app.ui.components.ChipCategoria
import com.aleyleo.app.ui.components.Etiqueta
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.TarjetaProducto
import com.aleyleo.app.ui.components.TituloSeccion
import com.aleyleo.app.ui.components.paletaDeCategoria
import com.aleyleo.app.viewmodel.CarritoViewModel
import com.aleyleo.app.viewmodel.ProductoViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel
import androidx.compose.material.icons.outlined.SearchOff

@Composable
fun CatalogoScreen(
    productoViewModel: ProductoViewModel,
    carritoViewModel: CarritoViewModel,
    usuarioViewModel: UsuarioViewModel,
    esAdmin: Boolean,
    onVerDetalle: (Int) -> Unit,
    onIrEscanerQr: () -> Unit,
    onIrPerfil: () -> Unit,
    onNuevoProducto: () -> Unit
) {
    val contexto = LocalContext.current
    val productos by productoViewModel.productos.collectAsStateWithLifecycle()
    val imagenes by productoViewModel.imagenes.collectAsStateWithLifecycle()
    val usuario by usuarioViewModel.usuarioActual.collectAsStateWithLifecycle()

    var busqueda by rememberSaveable { mutableStateOf("") }
    var categoriaSeleccionada by rememberSaveable { mutableStateOf("Todas") }
    var mostrarInactivos by rememberSaveable { mutableStateOf(false) }

    val portadas = remember (imagenes,productos){
        val locales = imagenes.groupBy { it.productoId }
            .mapValues { (_,fotos) -> fotos.minByOrNull { it.orden }?.ruta }
        productos.associate {producto ->
            producto.id to (locales[producto.id]?:producto.imagenUrl.ifBlank{null})
        }
    }

    val visibles = remember(productos, esAdmin, mostrarInactivos) {
        productos.filter { it.activo || (esAdmin && mostrarInactivos) }
    }

    val categorias = remember(visibles) {
        listOf("Todas") + visibles.map { it.categoria }.distinct().sorted()
    }

    val filtrados = remember(visibles, busqueda, categoriaSeleccionada) {
        visibles.filter { producto ->
            val coincideCategoria =
                categoriaSeleccionada == "Todas" || producto.categoria == categoriaSeleccionada
            val texto = busqueda.trim()
            val coincideTexto = texto.isEmpty() ||
                    producto.nombre.contains(texto, ignoreCase = true) ||
                    producto.categoria.contains(texto, ignoreCase = true) ||
                    producto.descripcion.contains(texto, ignoreCase = true)
            coincideCategoria && coincideTexto
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .statusBarsPadding(),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (esAdmin) 104.dp else 28.dp
            ),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                EncabezadoCatalogo(usuario = usuario, onIrPerfil = onIrPerfil)
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                BuscadorCatalogo(
                    valor = busqueda,
                    onCambio = { busqueda = it }
                )
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categorias.forEach { categoria ->
                        ChipCategoria(
                            texto = categoria,
                            seleccionado = categoria == categoriaSeleccionada,
                            onClick = { categoriaSeleccionada = categoria }
                        )
                    }
                    if (esAdmin) {
                        ChipCategoria(
                            texto = if (mostrarInactivos) "Ocultar inactivos" else "Ver inactivos",
                            seleccionado = mostrarInactivos,
                            onClick = { mostrarInactivos = !mostrarInactivos }
                        )
                    }
                }
            }

            item(span = { GridItemSpan(maxLineSpan) }) {
                BannerEscanerQr(onClick = onIrEscanerQr)
            }

            if (filtrados.isNotEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        TituloSeccion(
                            texto = "Nuestra colección",
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "${filtrados.size} " + if (filtrados.size == 1) "pieza" else "piezas",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(items = filtrados, key = { it.id }) { producto ->
                    TarjetaProducto(
                        producto = producto,
                        onVerDetalle = { onVerDetalle(producto.id) },
                        onFavorito = { productoViewModel.cambiarFavorito(producto) },
                        onAgregarCarrito = {
                            if (producto.stock <= 0) {
                                Toast.makeText(contexto, "Esta pieza está agotada", Toast.LENGTH_SHORT).show()
                            } else {
                                carritoViewModel.agregarProducto(
                                    producto = producto,
                                    imagenRuta = portadas[producto.id].orEmpty()
                                )
                                Toast.makeText(contexto, "${producto.nombre} agregado al carrito", Toast.LENGTH_SHORT).show()
                            }
                        },
                        imagenPortada = portadas[producto.id],
                        puedeComprar = !esAdmin
                    )
                }

                item(span = { GridItemSpan(maxLineSpan) }) {
                    PieDeCatalogo()
                }
            } else {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    EstadoVacio(
                        icono = Icons.Outlined.SearchOff,
                        titulo = "Sin resultados",
                        mensaje = "No encontramos piezas con ese nombre. Prueba con otra palabra o categoría.",
                        accion = {
                            TextButton(onClick = {
                                busqueda = ""
                                categoriaSeleccionada = "Todas"
                            }) { Text("Limpiar filtros") }
                        }
                    )
                }
            }
        }

        if (esAdmin) {
            ExtendedFloatingActionButton(
                onClick = onNuevoProducto,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Nuevo producto") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(20.dp)
            )
        }
    }
}

@Composable
private fun EncabezadoCatalogo(usuario: Usuario?, onIrPerfil: () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Etiqueta(texto = "Hecho a mano en Chile")
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Ale & Leo",
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Artesanías que guardan historias",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Box(
                modifier = Modifier
                    .size(62.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape)
                    .clickable { onIrPerfil() },
                contentAlignment = Alignment.Center
            ) {
                if (usuario == null) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = "Iniciar sesión o ver mi perfil",
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(30.dp)
                    )
                } else {
                    Text(
                        text = usuario.nombre.take(1).uppercase().ifBlank { "A" },
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                if (Rol.esAdmin(usuario)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.secondary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.AdminPanelSettings,
                            contentDescription = "Cuenta administradora",
                            tint = MaterialTheme.colorScheme.onSecondary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BuscadorCatalogo(
    valor: String,
    onCambio: (String) -> Unit
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        placeholder = {
            Text(
                text = "Buscar una pieza, técnica o categoría",
                style = MaterialTheme.typography.bodyMedium
            )
        },
        leadingIcon = {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        singleLine = true,
        shape = RoundedCornerShape(50),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface,
            unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}

@Composable
private fun BannerEscanerQr(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(
                        MaterialTheme.colorScheme.primary,
                        MaterialTheme.colorScheme.secondary
                    )
                )
            )
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Escanea el QR de tu pieza",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = "Cada creación guarda su historia",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.88f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.size(10.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.onPrimary
            ) {
                Text(
                    text = "Abrir",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
private fun PieDeCatalogo() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp, bottom = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Cada pieza es única, modelada a mano por artesanas y artesanos locales.",
            style = MaterialTheme.typography.bodySmall,
            fontStyle = FontStyle.Italic,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
