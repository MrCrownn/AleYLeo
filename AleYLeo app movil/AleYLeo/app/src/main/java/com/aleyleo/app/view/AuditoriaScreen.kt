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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Inventory2
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.data.remote.dto.AuditoriaDto
import com.aleyleo.app.data.remote.dto.UsuarioAdminDto
import com.aleyleo.app.viewmodel.AuditoriaViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuditoriaScreen(
    auditoriaViewModel: AuditoriaViewModel,
    usuarioViewModel: UsuarioViewModel,
    onVolver: () -> Unit
) {
    val logs by auditoriaViewModel.logs.collectAsStateWithLifecycle()
    val cargando by auditoriaViewModel.cargando.collectAsStateWithLifecycle()
    val mensajeError by auditoriaViewModel.error.collectAsStateWithLifecycle()
    val usuarios by usuarioViewModel.usuariosAdmin.collectAsStateWithLifecycle()

    fun refrescar() {
        auditoriaViewModel.cargar()
        usuarioViewModel.cargarUsuarios()
    }

    LaunchedEffect(Unit) {
        refrescar()
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Actividad reciente",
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
                actions = {
                    IconButton(onClick = { refrescar() }, enabled = !cargando) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Actualizar"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            cargando && logs.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            mensajeError != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = mensajeError.orEmpty(),
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.size(12.dp))
                    Button(onClick = { refrescar() }) {
                        Text("Reintentar")
                    }
                }
            }

            logs.isEmpty() -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Todavía no hay actividad registrada.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize().padding(padding),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(logs, key = { it.idLog ?: it.hashCode() }) { log ->
                        TarjetaLog(log = log, usuarios = usuarios)
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaLog(
    log: AuditoriaDto,
    usuarios: List<UsuarioAdminDto>
) {
    val tabla = log.tablaAfectada.orEmpty()
    val nombreUsuario = usuarios.firstOrNull { it.id == log.idUsuario }?.nombre
        ?: if (log.idUsuario != null) "Usuario #${log.idUsuario}" else "Sistema"

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = iconoTabla(tabla),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.size(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = log.descripcionAccion.orEmpty().ifBlank { "Sin descripción" },
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.size(3.dp))
                Text(
                    text = "$nombreUsuario · ${etiquetaTabla(tabla)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = formatearFecha(log.fechaHora),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

private fun etiquetaTabla(tabla: String): String = when (tabla) {
    "producto" -> "Producto"
    "categoria" -> "Categoría"
    "usuario" -> "Usuario"
    "solicitud_pedido" -> "Pedido"
    else -> "Sistema"
}

private fun iconoTabla(tabla: String): ImageVector = when (tabla) {
    "producto" -> Icons.Outlined.Inventory2
    "categoria" -> Icons.Outlined.Category
    "usuario" -> Icons.Outlined.PersonOutline
    "solicitud_pedido" -> Icons.Outlined.ReceiptLong
    else -> Icons.Outlined.History
}

private fun formatearFecha(valor: String?): String {
    if (valor.isNullOrBlank()) return ""
    return runCatching {
        LocalDateTime.parse(valor)
            .format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm"))
    }.getOrDefault(valor)
}