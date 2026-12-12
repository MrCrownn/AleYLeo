package com.aleyleo.app.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.model.Rol
import com.aleyleo.app.model.Usuario
import com.aleyleo.app.ui.components.EstadoVacio
import com.aleyleo.app.ui.components.formatearPrecio
import com.aleyleo.app.viewmodel.PedidoViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    usuarioViewModel: UsuarioViewModel,
    pedidoViewModel: PedidoViewModel,
    onVolver: () -> Unit,
    onIrLogin: () -> Unit,
    onIrPedidos: () -> Unit,
    onSesionCerrada: () -> Unit,
    onIrUsuarios: () -> Unit,
    onIrAuditoria:() -> Unit

    ) {
    val usuario by usuarioViewModel.usuarioActual.collectAsStateWithLifecycle()
    val pedidos by pedidoViewModel.pedidos.collectAsStateWithLifecycle()
    val clientes by usuarioViewModel.clientes.collectAsStateWithLifecycle()

    var dialogoSalir by remember { mutableStateOf(false) }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Mi perfil", style = MaterialTheme.typography.titleLarge) },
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
        val actual = usuario
        if (actual == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                EstadoVacio(
                    icono = Icons.Outlined.PersonOutline,
                    titulo = "Estás explorando como invitado",
                    mensaje = "Inicia sesión para guardar tus pedidos, favoritos y datos de despacho.",
                    modifier = Modifier.align(Alignment.Center),
                    accion = {
                        Button(onClick = onIrLogin, shape = RoundedCornerShape(50)) {
                            Text("Iniciar sesión")
                        }
                    }
                )
            }
            return@Scaffold
        }

        val esAdmin = Rol.esAdmin(actual)
        val propios = if (esAdmin) pedidos else pedidos.filter { it.usuarioId == actual.id }
        val enCurso = propios.count {
            it.estado != EstadoPedido.FINALIZADA && it.estado != EstadoPedido.CANCELADA
        }
        val ventas = propios.filter { it.estado == EstadoPedido.FINALIZADA }.sumOf { it.total }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(8.dp))
            CabeceraPerfil(usuario = actual)

            Spacer(Modifier.height(18.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TarjetaMetrica(
                    titulo = if (esAdmin) "Solicitudes" else "Mis pedidos",
                    valor = propios.size.toString(),
                    modifier = Modifier.weight(1f)
                )
                TarjetaMetrica(
                    titulo = if (esAdmin) "En curso" else "En curso",
                    valor = enCurso.toString(),
                    modifier = Modifier.weight(1f)
                )
            }

            if (esAdmin) {
                Spacer(Modifier.height(12.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    TarjetaMetrica(
                        titulo = "Ventas finalizadas",
                        valor = formatearPrecio(ventas),
                        modifier = Modifier.weight(1f)
                    )
                    TarjetaMetrica(
                        titulo = "Clientes",
                        valor = clientes.toString(),
                        modifier = Modifier.weight(1f)
                    )
                }
                Spacer(Modifier.height(10.dp))

                OutlinedButton(
                    onClick = onIrAuditoria,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.History,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Actividad reciente")
                }
            }

            Spacer(Modifier.height(16.dp))

            Button(
                onClick = onIrPedidos,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.Filled.ReceiptLong,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(if (esAdmin) "Gestionar pedidos" else "Ver mis pedidos")
            }

            Spacer(Modifier.height(24.dp))

            if (esAdmin) {
                Spacer(Modifier.height(10.dp))
                OutlinedButton(
                    onClick = onIrUsuarios,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.PersonOutline,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.size(8.dp))
                    Text("Gestionar usuarios")
                }
            }

            SeccionEdicion(usuario = actual, usuarioViewModel = usuarioViewModel)

            Spacer(Modifier.height(20.dp))

            OutlinedButton(
                onClick = { dialogoSalir = true },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(50),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                border = androidx.compose.foundation.BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.error.copy(alpha = 0.5f)
                )
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text("Cerrar sesión")
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Tus datos quedan guardados en este dispositivo.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(28.dp))
        }
    }

    if (dialogoSalir) {
        AlertDialog(
            onDismissRequest = { dialogoSalir = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text("Cerrar sesión", style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    "¿Quieres salir de tu cuenta? Tus pedidos y favoritos seguirán guardados.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        dialogoSalir = false
                        usuarioViewModel.cerrarSesion()
                        onSesionCerrada()
                    },
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) { Text("Cerrar sesión") }
            },
            dismissButton = {
                TextButton(onClick = { dialogoSalir = false }) { Text("Cancelar") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
private fun CabeceraPerfil(usuario: Usuario) {
    val esAdmin = Rol.esAdmin(usuario)
    Surface(
        shape = RoundedCornerShape(26.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = usuario.nombre.take(1).uppercase().ifBlank { "A" },
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Spacer(Modifier.height(12.dp))
            Text(
                text = usuario.nombre.ifBlank { "Sin nombre" },
                style = MaterialTheme.typography.headlineSmall,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = usuario.mail,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(12.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = if (esAdmin) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.primaryContainer
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (esAdmin) Icons.Filled.AdminPanelSettings else Icons.Filled.Badge,
                        contentDescription = null,
                        tint = if (esAdmin) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text(
                        text = Rol.etiqueta(usuario.rol),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (esAdmin) MaterialTheme.colorScheme.onSecondaryContainer
                        else MaterialTheme.colorScheme.onPrimaryContainer,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(Modifier.height(14.dp))

            DatoPerfil(Icons.Filled.Phone, usuario.telefono.ifBlank { "Sin teléfono" })
            Spacer(Modifier.height(10.dp))
            DatoPerfil(Icons.Filled.LocationOn, usuario.direccion.ifBlank { "Sin dirección registrada" })
        }
    }
}

@Composable
private fun DatoPerfil(icono: androidx.compose.ui.graphics.vector.ImageVector, texto: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(17.dp)
        )
        Spacer(Modifier.size(10.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TarjetaMetrica(
    titulo: String,
    valor: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = valor,
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(Modifier.height(2.dp))
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun SeccionEdicion(
    usuario: Usuario,
    usuarioViewModel: UsuarioViewModel
) {
    var nombre by remember(usuario.id) { mutableStateOf(usuario.nombre) }
    var correo by remember(usuario.id) { mutableStateOf(usuario.mail) }
    var telefono by remember(usuario.id) { mutableStateOf(usuario.telefono) }
    var direccion by remember(usuario.id) { mutableStateOf(usuario.direccion) }
    var contrasena by remember(usuario.id) { mutableStateOf("") }
    var mensaje by remember { mutableStateOf("") }
    var esError by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Edit,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    text = "Editar mis datos",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(Modifier.height(14.dp))

            CampoPerfil(
                valor = nombre,
                onCambio = { nombre = it },
                etiqueta = "Nombre completo"
            )
            Spacer(Modifier.height(12.dp))
            CampoPerfil(
                valor = correo,
                onCambio = { correo = it },
                etiqueta = "Correo electrónico",
                icono = Icons.Filled.Email
            )
            Spacer(Modifier.height(12.dp))
            CampoPerfil(
                valor = telefono,
                onCambio = { telefono = it },
                etiqueta = "Teléfono",
                icono = Icons.Filled.Phone
            )
            Spacer(Modifier.height(12.dp))
            CampoPerfil(
                valor = direccion,
                onCambio = { direccion = it },
                etiqueta = "Dirección de despacho",
                icono = Icons.Filled.LocationOn
            )
            Spacer(Modifier.height(12.dp))
            CampoPerfil(
                valor = contrasena,
                onCambio = { contrasena = it },
                etiqueta = "Nueva contraseña",
                esContrasena = true
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = "Déjala en blanco para conservar la actual.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (mensaje.isNotBlank()) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = if (esError) MaterialTheme.colorScheme.errorContainer
                    else MaterialTheme.colorScheme.tertiaryContainer,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text(
                        text = mensaje,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (esError) MaterialTheme.colorScheme.onErrorContainer
                        else MaterialTheme.colorScheme.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))
            Button(
                onClick = {
                    when {
                        nombre.isBlank() || correo.isBlank() -> {
                            mensaje = "El nombre y el correo no pueden quedar vacíos."
                            esError = true
                        }

                        else -> usuarioViewModel.actualizarPerfil(
                            original = usuario,
                            nombre = nombre,
                            mail = correo,
                            direccion = direccion,
                            telefono = telefono,
                            password = contrasena
                        ) { error ->
                            if (error != null) {
                                mensaje = error
                                esError = true
                            } else {
                                mensaje = "Perfil actualizado correctamente."
                                esError = false
                                contrasena = ""
                            }
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(50)
            ) {
                Text("Guardar cambios")
            }
        }
    }
}

@Composable
private fun CampoPerfil(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector? = null,
    esContrasena: Boolean = false
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        modifier = Modifier.fillMaxWidth(),
        label = { Text(etiqueta) },
        singleLine = true,
        leadingIcon = icono?.let {
            {
                Icon(
                    imageVector = it,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        visualTransformation = if (esContrasena) PasswordVisualTransformation()
        else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        )
    )
}
