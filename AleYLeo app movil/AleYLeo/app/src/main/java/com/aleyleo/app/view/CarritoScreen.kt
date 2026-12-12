package com.aleyleo.app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCartCheckout
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.CarritoItem
import com.aleyleo.app.model.Rol
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.ImagenProducto
import com.aleyleo.app.ui.components.formatearPrecio
import com.aleyleo.app.viewmodel.CarritoViewModel
import com.aleyleo.app.viewmodel.PedidoViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CarritoScreen(
    carritoViewModel: CarritoViewModel,
    usuarioViewModel: UsuarioViewModel,
    pedidoViewModel: PedidoViewModel,
    onVolver: () -> Unit,
    onIrCatalogo: () -> Unit,
    onIrLogin: () -> Unit,
    onIrPedidos: () -> Unit
) {
    val contexto =LocalContext.current
    val itemsCarrito by carritoViewModel.itemsCarrito.collectAsStateWithLifecycle()
    val aviso by carritoViewModel.aviso.collectAsStateWithLifecycle()
    val usuario by usuarioViewModel.usuarioActual.collectAsStateWithLifecycle()
    val esAdmin = Rol.esAdmin(usuario)
    val total = itemsCarrito.sumOf { it.precioUnitario * it.cantidad }
    val unidades = itemsCarrito.sumOf { it.cantidad }

    LaunchedEffect(aviso) {
        aviso?.let { mensaje ->
            Toast.makeText(contexto, mensaje, Toast.LENGTH_SHORT).show()
            carritoViewModel.limpiarAviso()
        }
    }

    var dialogoConfirmar by remember { mutableStateOf(false) }
    var dialogoInvitado by remember { mutableStateOf(false) }
    var pedidoCreado by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Mi carrito",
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
        if (esAdmin) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.Lock,
                    titulo = "El carrito es para clientes",
                    mensaje = "Como administradora gestionas el catálogo, las fotos y los pedidos. Las compras se realizan desde una cuenta de cliente.",
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrCatalogo, shape = RoundedCornerShape(50)) {
                            Text("Volver al catálogo")
                        }
                    }
                )
            }
            return@Scaffold
        }

        if (itemsCarrito.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.ShoppingBag,
                    titulo = "Tu carrito está vacío",
                    mensaje = "Explora el catálogo y agrega esas piezas que te enamoraron.",
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrCatalogo, shape = RoundedCornerShape(50)) {
                            Text("Ver catálogo")
                        }
                    }
                )
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "$unidades " + if (unidades == 1) "pieza seleccionada" else "piezas seleccionadas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
                    )
                }

                items(items = itemsCarrito, key = { it.id }) { item ->
                    FilaCarrito(
                        item = item,
                        onSumar = { carritoViewModel.sumarCantidad(item) },
                        onRestar = { carritoViewModel.restarCantidad(item) },
                        onEliminar = { carritoViewModel.eliminarItem(item) }
                    )
                }

                item {
                    TextButton(
                        onClick = { carritoViewModel.vaciarCarrito() },
                        modifier = Modifier.padding(start = 4.dp)
                    ) {
                        Text(
                            text = "Vaciar carrito",
                            color = MaterialTheme.colorScheme.error,
                            textDecoration = TextDecoration.Underline
                        )
                    }
                }
            }

            ResumenCompra(
                total = total,
                onGenerarSolicitud = {
                    if (usuario == null) dialogoInvitado = true else dialogoConfirmar = true
                }
            )
        }
    }

    if (dialogoConfirmar) {
        AlertDialog(
            onDismissRequest = { dialogoConfirmar = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.ShoppingCartCheckout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Generar solicitud", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Column {
                    Text(
                        text = "Se registrará una solicitud de compra por " +
                            "${formatearPrecio(total)} con ${if (unidades == 1) "1 pieza" else "$unidades piezas"}.",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = "Despacho: ${usuario?.direccion?.ifBlank { "Por coordinar" } ?: "Por coordinar"}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Pago simulado: tarjeta de débito (no se cobra en línea).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        dialogoConfirmar = false
                        val actual = usuario
                        if (actual != null && itemsCarrito.isNotEmpty()) {
                            pedidoViewModel.crearPedido(
                                usuario = actual,
                                items = itemsCarrito,
                                direccion = actual.direccion
                            ) { error ->
                                if (error == null) {
                                    carritoViewModel.vaciarCarrito()
                                    pedidoCreado = true
                                } else {
                                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("Confirmar") }
            },
            dismissButton = {
                TextButton(onClick = { dialogoConfirmar = false }) { Text("Cancelar") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }

    if (dialogoInvitado) {
        AlertDialog(
            onDismissRequest = { dialogoInvitado = false },
            icon = {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
            },
            title = { Text("Inicia sesión para comprar", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    text = "Las solicitudes de compra quedan asociadas a tu cuenta para que puedas seguir su estado.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dialogoInvitado = false
                        onIrLogin()
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("Iniciar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { dialogoInvitado = false }) { Text("Seguir explorando") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }

    if (pedidoCreado){
        AlertDialog(
            onDismissRequest = { pedidoCreado = false },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.tertiary
                )
            },
            title = {
                Text(
                    text = "Solicitud generada con éxito",
                    style = MaterialTheme.typography.headlineSmall
                )
            },
            text = {
                Column {
                    Text(
                        text = "Tu solicitud quedó registrada. Estos son los estados del pedido:",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Spacer(Modifier.height(14.dp))
                    listOf("Generada", "Recibida", "En preparación", "Finalizada")
                        .forEachIndexed { indice, estado ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(
                                            if (indice == 0) MaterialTheme.colorScheme.primary
                                            else MaterialTheme.colorScheme.outlineVariant
                                        )
                                )
                                Spacer(Modifier.size(10.dp))
                                Text(
                                    text = estado,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (indice == 0) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = if (indice == 0) FontWeight.SemiBold else FontWeight.Normal
                                )
                            }
                            Spacer(Modifier.height(8.dp))
                        }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pedidoCreado = false
                        onIrPedidos()
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("Ver mis pedidos") }
            },
            dismissButton = {
                TextButton(onClick = { pedidoCreado = false }) { Text("Seguir comprando") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
private fun FilaCarrito(
    item: CarritoItem,
    onSumar: () -> Unit,
    onRestar: () -> Unit,
    onEliminar: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ImagenProducto(
                ruta = item.imagenRuta,
                categoria = item.categoria,
                modifier = Modifier
                    .size(78.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Spacer(Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatearPrecio(item.precioUnitario) + " c/u",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(8.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onRestar, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.Remove,
                                    contentDescription = "Restar",
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Text(
                                text = item.cantidad.toString(),
                                style = MaterialTheme.typography.labelLarge
                            )
                            IconButton(onClick = onSumar, modifier = Modifier.size(30.dp)) {
                                Icon(
                                    imageVector = Icons.Filled.Add,
                                    contentDescription = "Sumar",
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    Text(
                        text = formatearPrecio(item.precioUnitario * item.cantidad),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            IconButton(onClick = onEliminar, modifier = Modifier.size(34.dp)) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Eliminar pieza",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
private fun ResumenCompra(
    total: Int,
    onGenerarSolicitud: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 10.dp,
        shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp)
        ) {
            FilaResumen("Subtotal", formatearPrecio(total))
            Spacer(Modifier.height(6.dp))
            FilaResumen("Despacho", "A coordinar")
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatearPrecio(total),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onGenerarSolicitud,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(50)
            ) {
                Text("Generar solicitud de compra")
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Sin pago en línea: coordinamos contigo por correo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun FilaResumen(etiqueta: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = etiqueta,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.weight(1f)
        )
        Text(text = valor, style = MaterialTheme.typography.bodyMedium)
    }
}
