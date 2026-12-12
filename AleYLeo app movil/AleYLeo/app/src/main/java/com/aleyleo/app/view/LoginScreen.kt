package com.aleyleo.app.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.data.DemoCuentas
import com.aleyleo.app.model.CuentaRecordada
import com.aleyleo.app.model.Rol
import com.aleyleo.app.session.CuentasStore
import com.aleyleo.app.ui.components.ArteArtesania
import com.aleyleo.app.ui.components.Etiqueta
import com.aleyleo.app.viewmodel.UsuarioViewModel

@Composable
fun LoginScreen(
    usuarioViewModel: UsuarioViewModel,
    onLoginExitoso: () -> Unit
) {
    val cuentas by CuentasStore.cuentas.collectAsStateWithLifecycle()
    val cargando by usuarioViewModel.cargandoSesion.collectAsStateWithLifecycle()
    val focusContrasena = remember { FocusRequester() }
    var modoRegistro by rememberSaveable { mutableStateOf(false) }
    var nombre by rememberSaveable { mutableStateOf("") }
    var correo by rememberSaveable { mutableStateOf("") }
    var contrasena by rememberSaveable { mutableStateOf("") }
    var direccion by rememberSaveable { mutableStateOf("") }
    var telefono by rememberSaveable { mutableStateOf("") }
    var mensaje by rememberSaveable { mutableStateOf("") }
    var esError by rememberSaveable { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .background(
                Brush.verticalGradient(
                    listOf(
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.background,
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                    )
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                color = Color(0xFFB0562F).copy(alpha = 0.07f),
                radius = size.width * 0.62f,
                center = Offset(size.width * 1.02f, size.height * 0.06f)
            )
            drawCircle(
                color = Color(0xFFC08A2E).copy(alpha = 0.08f),
                radius = size.width * 0.45f,
                center = Offset(size.width * -0.10f, size.height * 0.82f)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            EmblemaMarca()

            Spacer(Modifier.height(20.dp))
            Etiqueta(texto = "Artesanías · Hecho a mano")
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Ale & Leo",
                style = MaterialTheme.typography.displayMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(8.dp))
            Text(
                text = "Piezas únicas modeladas, tejidas y talladas por manos chilenas.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp)
            )

            Spacer(Modifier.height(28.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    SelectorModo(
                        modoRegistro = modoRegistro,
                        onSeleccionar = {
                            modoRegistro = it
                            mensaje = ""
                        }
                    )

                    Spacer(Modifier.height(18.dp))

                    if (modoRegistro) {
                        CampoTexto(
                            valor = nombre,
                            onCambio = { nombre = it },
                            etiqueta = "Nombre completo",
                            placeholder = "Ej. Camila Rojas"
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    CampoTexto(
                        valor = correo,
                        onCambio = { correo = it },
                        etiqueta = "Correo electrónico",
                        placeholder = "tucorreo@ejemplo.cl"
                    )
                    Spacer(Modifier.height(12.dp))

                    CampoTexto(
                        valor = contrasena,
                        onCambio = { contrasena = it },
                        etiqueta = "Contraseña",
                        placeholder = "••••••••",
                        esContrasena = true,
                        modifier = Modifier.focusRequester(focusContrasena)
                    )

                    if (modoRegistro) {
                        Spacer(Modifier.height(12.dp))
                        CampoTexto(
                            valor = direccion,
                            onCambio = { direccion = it },
                            etiqueta = "Dirección de despacho",
                            placeholder = "Calle, número, comuna"
                        )
                        Spacer(Modifier.height(12.dp))
                        CampoTexto(
                            valor = telefono,
                            onCambio = { telefono = it },
                            etiqueta = "Teléfono",
                            placeholder = "Ej. +56 9 1234 5678",
                            tipoTeclado = KeyboardType.Phone
                        )
                    }

                    if (mensaje.isNotBlank()) {
                        Spacer(Modifier.height(14.dp))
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

                    Spacer(Modifier.height(20.dp))

                    Button(
                        enabled = !cargando,
                        onClick = {
                            if (modoRegistro) {
                                when {
                                    nombre.isBlank() || correo.isBlank() || contrasena.isBlank() -> {
                                        mensaje = "Completa nombre, correo y contraseña."
                                        esError = true
                                    }


                                    else -> {
                                        usuarioViewModel.registrarRemoto(
                                            nombre = nombre.trim(),
                                            email= correo.trim(),
                                            password=contrasena,
                                            direccion= direccion.trim().ifBlank { "Por coordinar" },
                                            telefono= telefono.trim()
                                        ) {error ->
                                            if (error ==null){
                                                mensaje= " Cuenta creada, ya puedes ingresar."
                                                esError=false
                                                modoRegistro=false
                                                contrasena=""
                                                telefono=""
                                            }else{
                                                mensaje = error
                                                esError=true
                                            }
                                        }
                                    }
                                }
                            } else
                                {
                                    when {
                                        correo.isBlank() || contrasena.isBlank() ->{
                                            mensaje = "Ingresa tu correo y contraseña"
                                            esError = true
                                        }
                                        else -> {
                                        usuarioViewModel.iniciarSesionRemota(
                                            correo.trim(),
                                            contrasena
                                        ){
                                            error ->
                                            if (error  == null){
                                                mensaje=""
                                                onLoginExitoso()
                                            }else{
                                                mensaje=error
                                                esError=true
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary
                        )
                    ) {
                        Text(
                            text = when {
                                cargando -> "Conectando..."
                                modoRegistro -> "Crear mi cuenta"
                                else -> "Ingresar a la tienda"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    TextButton(
                        onClick = {
                            usuarioViewModel.cerrarSesion()
                            onLoginExitoso()
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Explorar como invitado",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(Modifier.height(18.dp))
            AccesosDemo(
                onEntrarAdmin = {
                    usuarioViewModel.iniciarSesionRemota(
                        DemoCuentas.ADMIN_USER,
                        DemoCuentas.ADMIN_PASS
                    ) { error ->
                        if (error == null) onLoginExitoso()
                        else {
                            mensaje = error
                            esError = true
                        }
                    }
                },
                onEntrarCliente = {
                    usuarioViewModel.iniciarSesionRemota(
                        DemoCuentas.CLIENTE_USER,
                        DemoCuentas.CLIENTE_PASS
                    ) { error ->
                        if (error == null) onLoginExitoso()
                        else {
                            mensaje = error
                            esError = true
                        }
                    }
                }
            )

            if (cuentas.isNotEmpty()) {
                Spacer(Modifier.height(22.dp))
                CuentasRecordadas(
                    cuentas = cuentas,
                    onSeleccionar = { cuenta ->
                        correo = cuenta.mail
                        contrasena = ""
                        mensaje = "Ingresa tu contraseña para entrar como ${cuenta.nombre}."
                        esError = false
                        focusContrasena.requestFocus()
                    },
                    onEliminar = { CuentasStore.eliminar(it.mail) }
                )
            }

            Spacer(Modifier.height(26.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                AtributoMarca(Icons.Filled.Verified, "Piezas únicas")
                AtributoMarca(Icons.Filled.LocalShipping, "Envíos a Chile")
                AtributoMarca(Icons.Filled.Lock, "Compra segura")
            }

            Spacer(Modifier.height(10.dp))
            Text(
                text = "Ale & Leo · Taller de artesanías",
                style = MaterialTheme.typography.bodySmall,
                fontStyle = FontStyle.Italic,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun EmblemaMarca() {
    Box(
        modifier = Modifier
            .size(116.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surface)
            .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f), CircleShape)
            .padding(7.dp),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
                .border(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.18f), CircleShape)
        ) {
            ArteArtesania(
                categoria = "Cerámica",
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@Composable
private fun SelectorModo(
    modoRegistro: Boolean,
    onSeleccionar: (Boolean) -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(50)
    ) {
        Row(modifier = Modifier.padding(4.dp)) {
            listOf(false to "Ingresar", true to "Crear cuenta").forEach { (esRegistro, texto) ->
                val activo = esRegistro == modoRegistro
                Surface(
                    onClick = { onSeleccionar(esRegistro) },
                    color = if (activo) MaterialTheme.colorScheme.surface else Color.Transparent,
                    shape = RoundedCornerShape(50),
                    shadowElevation = if (activo) 1.dp else 0.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = texto,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (activo) MaterialTheme.colorScheme.onSurface
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 10.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CampoTexto(
    valor: String,
    onCambio: (String) -> Unit,
    etiqueta: String,
    placeholder: String,
    esContrasena: Boolean = false,
    tipoTeclado: KeyboardType = KeyboardType.Text,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = valor,
        onValueChange = onCambio,
        label = { Text(etiqueta) },
        placeholder = {
            Text(placeholder, style = MaterialTheme.typography.bodyMedium)
        },
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = tipoTeclado),
        visualTransformation = if (esContrasena) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
        shape = RoundedCornerShape(16.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
            unfocusedContainerColor = MaterialTheme.colorScheme.background.copy(alpha = 0.5f),
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier.fillMaxWidth()
    )
}

@Composable
private fun AccesosDemo(
    onEntrarAdmin:()-> Unit,
    onEntrarCliente: ()-> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Acceso rápido de demostración",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaDemo(
                titulo = "Administradora",
                detalle = "${DemoCuentas.ADMIN_USER} · taller",
                icono = Icons.Filled.AdminPanelSettings,
                modifier = Modifier.weight(1f),
                onClick = onEntrarAdmin

            )
            TarjetaDemo(
                titulo = "Cliente",
                detalle = "${DemoCuentas.CLIENTE_USER} · compras",
                icono = Icons.Filled.Person,
                modifier = Modifier.weight(1f),
                onClick = onEntrarCliente

            )
        }
    }
}

@Composable
private fun TarjetaDemo(
    titulo: String,
    detalle: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.size(8.dp))
            Column {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun CuentasRecordadas(
    cuentas: List<CuentaRecordada>,
    onSeleccionar: (CuentaRecordada) -> Unit,
    onEliminar: (CuentaRecordada) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Cuentas en este dispositivo",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
        )
        cuentas.forEach { cuenta ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.8f))
                    .clickable { onSeleccionar(cuenta) }
                    .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = cuenta.nombre.take(1).uppercase().ifBlank { "A" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
                Spacer(Modifier.size(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cuenta.nombre.ifBlank { "Cliente" },
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${cuenta.mail} · ${Rol.etiqueta(cuenta.rol)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { onEliminar(cuenta) }) {
                    Icon(
                        imageVector = Icons.Filled.DeleteOutline,
                        contentDescription = "Quitar cuenta",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun AtributoMarca(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    texto: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

