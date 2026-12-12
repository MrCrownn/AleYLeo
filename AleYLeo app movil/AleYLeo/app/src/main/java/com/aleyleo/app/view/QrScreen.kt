package com.aleyleo.app.view

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.Rol
import com.aleyleo.app.session.SesionActual
import com.aleyleo.app.ui.components.Etiqueta
import com.aleyleo.app.ui.components.InsigniaCategoria
import com.aleyleo.app.ui.components.paletaDeCategoria
import com.aleyleo.app.viewmodel.ProductoViewModel
import com.aleyleo.app.viewmodel.QrViewModel
import com.google.mlkit.vision.barcode.common.Barcode
import com.google.mlkit.vision.codescanner.GmsBarcodeScanning
import com.google.mlkit.vision.codescanner.GmsBarcodeScannerOptions

/**
 * Lector de QR de la entrega: el código escaneado completa el campo del producto
 * y la pantalla valida contra la base local si la pieza existe. No navega a otra
 * pantalla: el resultado se muestra aquí mismo.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QrScreen(
    qrViewModel: QrViewModel,
    productoViewModel: ProductoViewModel,
    onVolver: () -> Unit,
    onVerProducto:(Int)-> Unit
) {
    val context = LocalContext.current

    val contenidoQR by qrViewModel.contenidoQR.collectAsStateWithLifecycle()
    val productos by productoViewModel.productos.collectAsStateWithLifecycle()

    val codigo = contenidoQR.trim()
    val productoEncontrado = remember(codigo, productos) {
        if (codigo.isBlank()) {
            null
        } else {
            productos.find { it.codigoQr.trim().equals(codigo, ignoreCase = true) }
        }
    }
    val esAdmin = Rol.esAdmin(SesionActual.usuario.value)
    val productoActivo = productoEncontrado?.activo == true

    val opciones = remember {
        GmsBarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_QR_CODE)
            .build()
    }

    val scanner = remember(context, opciones) {
        GmsBarcodeScanning.getClient(context, opciones)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Escanear pieza",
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(18.dp))

            Box(
                modifier = Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(66.dp)
                )
            }


            Spacer(Modifier.height(8.dp))
            Text(
                text = "Comprueba una pieza",
                style = MaterialTheme.typography.headlineMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Escanea el QR de la etiqueta o escribe el código para comprobar si la pieza está registrada en el catálogo.",
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(26.dp))

            Button(
                onClick = {
                    scanner.startScan()
                        .addOnSuccessListener { barcode ->
                            qrViewModel.guardarQR(barcode.rawValue.orEmpty())
                        }
                        .addOnCanceledListener {
                            // Escaneo cancelado
                        }
                        .addOnFailureListener { error ->
                            Toast.makeText(
                                context,
                                "Error: ${error.message}",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(50)
            ) {
                Icon(
                    imageVector = Icons.Filled.QrCodeScanner,
                    contentDescription = null,
                    modifier = Modifier.size(19.dp)
                )
                Spacer(Modifier.size(8.dp))
                Text("Escanear QR", style = MaterialTheme.typography.labelLarge)
            }

            Spacer(Modifier.height(18.dp))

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
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Código del producto",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(8.dp))
                    OutlinedTextField(
                        value = contenidoQR,
                        onValueChange = { qrViewModel.guardarQR(it) },
                        placeholder = { Text("ALEYLEO-QR-001") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(14.dp))

                    Spacer(Modifier.height(14.dp))

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = when {
                                codigo.isBlank() -> Icons.Filled.QrCodeScanner
                                productoEncontrado == null -> Icons.Filled.ErrorOutline
                                !productoActivo -> Icons.Filled.ErrorOutline
                                else -> Icons.Filled.CheckCircle
                            },
                            contentDescription = null,
                            tint = when {
                                codigo.isBlank() -> MaterialTheme.colorScheme.onSurfaceVariant
                                productoEncontrado == null -> MaterialTheme.colorScheme.error
                                !productoActivo -> MaterialTheme.colorScheme.error
                                else -> MaterialTheme.colorScheme.tertiary
                            },
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.size(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = when {
                                    codigo.isBlank() -> "Esperando un código"
                                    productoEncontrado == null -> "Producto no encontrado"
                                    !productoActivo -> "Producto no disponible"
                                    else -> "Producto disponible"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = when {
                                    codigo.isBlank() -> MaterialTheme.colorScheme.onSurface
                                    productoEncontrado == null -> MaterialTheme.colorScheme.error
                                    !productoActivo -> MaterialTheme.colorScheme.error
                                    else -> MaterialTheme.colorScheme.tertiary
                                }
                            )
                            if (productoEncontrado != null) {
                                Text(
                                    text = "${productoEncontrado.nombre} · ${productoEncontrado.categoria}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            } else if (codigo.isNotBlank()) {
                                Text(
                                    text = "Este código no pertenece a ninguna pieza del catálogo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (productoEncontrado != null && !productoActivo) {
                                Text(
                                    text = "Esta pieza ya no está disponible en el catálogo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                    if (productoEncontrado != null && (productoActivo || esAdmin)) {
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onVerProducto(productoEncontrado.id) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp),
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                if (productoActivo) "Ver ficha del producto"
                                else "Ver ficha (desactivada)"
                            )
                        }
                    }
                }
            }

            if (productos.isNotEmpty()) {
                Spacer(Modifier.height(24.dp))
                Text(
                    text = "Códigos de ejemplo en Catálogo",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Toca uno para completar el código sin usar la cámara.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))

                productos.take(4).forEach { producto ->
                    val paleta = paletaDeCategoria(producto.categoria)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .clickable { qrViewModel.guardarQR(producto.codigoQr) }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = producto.nombre,
                                style = MaterialTheme.typography.titleSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = producto.codigoQr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        InsigniaCategoria(producto.categoria, paleta.trazo)
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
            Text(
                text = "Hecho a mano, pensado para durar.",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(24.dp))
        }
    }
}
