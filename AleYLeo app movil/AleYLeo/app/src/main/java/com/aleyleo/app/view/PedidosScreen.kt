package com.aleyleo.app.view

import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.Pedido
import com.aleyleo.app.model.PedidoDetalle
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.ui.components.ArteArtesania
import com.aleyleo.app.ui.components.ChipEstado
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.ProgresoEstados
import com.aleyleo.app.ui.components.colorEstado
import com.aleyleo.app.ui.components.formatearFecha
import com.aleyleo.app.ui.components.formatearPrecio
import com.aleyleo.app.viewmodel.PedidoViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PedidosScreen(
    pedidoViewModel: PedidoViewModel,
    usuarioViewModel: UsuarioViewModel,
    onIrCatalogo: () -> Unit,
    onIrLogin: () -> Unit
) {
    val usuario by usuarioViewModel.usuarioActual.collectAsStateWithLifecycle()
    val todos by pedidoViewModel.pedidos.collectAsStateWithLifecycle()
    val detalles by pedidoViewModel.detalles.collectAsStateWithLifecycle()

    val esAdmin = Rol.esAdmin(usuario)
    val propios = remember(todos, usuario) {
        if (esAdmin) todos else todos.filter { it.usuarioId == usuario?.id }
    }

    var filtro by remember { mutableStateOf("TODOS") }
    val visibles = remember(propios, filtro) {
        if (filtro == "TODOS") propios else propios.filter { it.estado == filtro }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (esAdmin) "Pedidos del taller" else "Mis pedidos",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            usuario == null -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.PersonOutline,
                    titulo = "Inicia sesión para ver tus pedidos",
                    mensaje = "Las solicitudes quedan asociadas a tu cuenta para que puedas seguir su estado.",
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrLogin, shape = RoundedCornerShape(50)) {
                            Text("Iniciar sesión")
                        }
                    }
                )
            }

            propios.isEmpty() -> Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.ReceiptLong,
                    titulo = "Todavía no hay pedidos",
                    mensaje = if (esAdmin) {
                        "Cuando un cliente genere una solicitud aparecerá aquí para gestionarla."
                    } else {
                        "Cuando generes tu primera solicitud podrás seguir su estado desde aquí."
                    },
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrCatalogo, shape = RoundedCornerShape(50)) {
                            Text("Explorar catálogo")
                        }
                    }
                )
            }

            else -> LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (esAdmin) {
                    item {
                        ResumenTaller(pedidos = todos)
                    }
                    item {
                        FiltrosEstado(
                            pedidos = propios,
                            seleccionado = filtro,
                            onSeleccionar = { filtro = it }
                        )
                    }
                }

                if (visibles.isEmpty()) {
                    item {
                        Text(
                            text = "No hay pedidos en estado ${EstadoPedido.etiqueta(filtro).lowercase()}.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 24.dp)
                        )
                    }
                }

                items(items = visibles, key = { it.id }) { pedido ->
                    TarjetaPedido(
                        pedido = pedido,
                        lineas = detalles.filter { it.pedidoId == pedido.id },
                        esAdmin = esAdmin,
                        onAvanzar = { pedidoViewModel.avanzarEstado(pedido) },
                        onRetroceder = { pedidoViewModel.retrocederEstado(pedido) },
                        onCambiarEstado = { estado ->
                            pedidoViewModel.cambiarEstado(pedido.id, estado)
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ResumenTaller(pedidos: List<Pedido>) {
    val ventas = pedidos.filter { it.estado == EstadoPedido.FINALIZADA }.sumOf { it.total }
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.size(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${pedidos.size} solicitudes registradas",
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = "${formatearPrecio(ventas)} en pedidos finalizados",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun FiltrosEstado(
    pedidos: List<Pedido>,
    seleccionado: String,
    onSeleccionar: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val opciones = listOf("TODOS" to "Todas") + EstadoPedido.flujo.map { it to EstadoPedido.etiqueta(it) }
        opciones.forEach { (valor, etiqueta) ->
            val cantidad = if (valor == "TODOS") pedidos.size else pedidos.count { it.estado == valor }
            FilterChip(
                selected = seleccionado == valor,
                onClick = { onSeleccionar(valor) },
                label = {
                    Text(
                        text = "$etiqueta · $cantidad",
                        style = MaterialTheme.typography.labelMedium
                    )
                },
                shape = RoundedCornerShape(50),
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        }
    }
}

@Composable
private fun TarjetaPedido(
    pedido: Pedido,
    lineas: List<PedidoDetalle>,
    esAdmin: Boolean,
    onAvanzar: () -> Unit,
    onRetroceder: () -> Unit,
    onCambiarEstado: (String) -> Unit
) {
    var menuAbierto by remember { mutableStateOf(false) }
    val siguiente = EstadoPedido.siguiente(pedido.estado)
    val anterior = EstadoPedido.anterior(pedido.estado)

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pedido #${pedido.id.toString().padStart(4, '0')}",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = formatearFecha(pedido.fecha),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ChipEstado(pedido.estado)
            }

            if (esAdmin) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = pedido.clienteNombre.take(1).uppercase().ifBlank { "C" },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Column {
                        Text(
                            text = pedido.clienteNombre,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = pedido.clienteMail.ifBlank { "Sin correo" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(12.dp))

            lineas.forEach { linea ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ArteArtesania(
                        categoria = linea.categoria,
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(Modifier.size(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = linea.nombre,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${linea.cantidad} × ${formatearPrecio(linea.precioUnitario)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = formatearPrecio(linea.precioUnitario * linea.cantidad),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(10.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Total",
                    style = MaterialTheme.typography.titleSmall,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = formatearPrecio(pedido.total),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            if (pedido.direccion.isNotBlank() && esAdmin) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Despacho: ${pedido.direccion}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(14.dp))
            ProgresoEstados(estadoActual = pedido.estado)
            Spacer(Modifier.height(12.dp))

            if (esAdmin) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRetroceder,
                        enabled = anterior != null,
                        modifier = Modifier.size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Retroceder estado",
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(Modifier.size(8.dp))
                    Button(
                        onClick = onAvanzar,
                        enabled = siguiente != null,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = if (siguiente != null) "Pasar a ${EstadoPedido.etiqueta(siguiente)}"
                            else "Pedido finalizado",
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    Box {
                        IconButton(onClick = { menuAbierto = true }) {
                            Icon(
                                imageVector = Icons.Filled.MoreVert,
                                contentDescription = "Cambiar estado"
                            )
                        }
                        DropdownMenu(
                            expanded = menuAbierto,
                            onDismissRequest = { menuAbierto = false }
                        ) {
                            EstadoPedido.flujo.forEach { estado ->
                                DropdownMenuItem(
                                    text = { Text(EstadoPedido.etiqueta(estado)) },
                                    leadingIcon = {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(colorEstado(estado))
                                        )
                                    },
                                    trailingIcon = {
                                        if (estado == pedido.estado) {
                                            Icon(
                                                imageVector = Icons.Filled.Check,
                                                contentDescription = null,
                                                tint = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    },
                                    onClick = {
                                        menuAbierto = false
                                        if (estado != pedido.estado) onCambiarEstado(estado)
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = if (EstadoPedido.esFinal(pedido.estado)) {
                            "Pedido finalizado. ¡Gracias por apoyar el trabajo artesanal!"
                        } else {
                            "El taller actualiza el estado de tu solicitud."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
