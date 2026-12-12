package com.aleyleo.app.view

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Link
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.aleyleo.app.model.Producto
import com.aleyleo.app.model.ProductoImagen
import com.aleyleo.app.ui.components.ChipCategoria
import com.aleyleo.app.ui.components.ImagenProducto
import com.aleyleo.app.viewmodel.ProductoViewModel
import java.util.UUID
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material.icons.filled.Delete
import com.aleyleo.app.data.remote.dto.CategoriaDto
/**
 * Formulario de creación y edición de piezas del catálogo (solo administración).
 *
 * Las fotos de una pieza nueva se copian a una carpeta temporal de la sesión y se
 * mueven a la carpeta definitiva al guardar. Para una pieza existente las fotos se
 * agregan de inmediato y se administran en [GaleriaProductoScreen].
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductoFormularioScreen(
    productoId: Int,
    productoViewModel: ProductoViewModel,
    onVolver: () -> Unit,
    onGuardado: (Int) -> Unit,
    onGestionarFotos: (Int) -> Unit
) {
    val contexto = LocalContext.current
    val productos by productoViewModel.productos.collectAsStateWithLifecycle()
    val imagenes by productoViewModel.imagenes.collectAsStateWithLifecycle()
    val categorias by productoViewModel.categorias.collectAsStateWithLifecycle()

    val esNuevo = productoId <= 0
    val producto = productos.find { it.id == productoId }
    val sesionId = rememberSaveable { UUID.randomUUID().toString() }

    var nombre by rememberSaveable(producto?.id) { mutableStateOf(producto?.nombre.orEmpty()) }
    var categoria by rememberSaveable(producto?.id) { mutableStateOf(producto?.categoria.orEmpty()) }
    var descripcion by rememberSaveable(producto?.id) { mutableStateOf(producto?.descripcion.orEmpty()) }
    var materiales by rememberSaveable(producto?.id) { mutableStateOf(producto?.materialesTecnica.orEmpty()) }
    var precio by rememberSaveable(producto?.id) { mutableStateOf(producto?.precio?.toString().orEmpty()) }
    var stock by rememberSaveable(producto?.id) { mutableStateOf(producto?.stock?.toString().orEmpty()) }
    var codigoQr by rememberSaveable(producto?.id) { mutableStateOf(producto?.codigoQr.orEmpty()) }

    var fotosNuevas by remember { mutableStateOf(emptyList<String>()) }
    var subiendoFotos by remember { mutableStateOf(false) }
    var guardando by remember { mutableStateOf(false) }
    var errorFormulario by remember { mutableStateOf<String?>(null) }
    var mostrarDialogoUrl by remember { mutableStateOf(false) }
    var urlTexto by remember { mutableStateOf("") }

    var mostrarNuevaCategoria by remember { mutableStateOf(false) }
    var nuevaCategoriaNombre by remember { mutableStateOf("") }
    var nuevaCategoriaDescripcion by remember { mutableStateOf("") }
    var creandoCategoria by remember { mutableStateOf(false) }
    var errorNuevaCategoria by remember { mutableStateOf<String?>(null) }
    var mostrarGestionCategorias by remember { mutableStateOf(false) }
    var categoriaAEliminar by remember { mutableStateOf<CategoriaDto?>(null) }
    var eliminandoCategoria by remember { mutableStateOf(false) }
    var errorGestionCategoria by remember { mutableStateOf<String?>(null) }

    val fotosExistentes = remember(imagenes, productoId) {
        if (esNuevo) emptyList()
        else imagenes.filter { it.productoId == productoId }.sortedBy { it.orden }
    }

    val selectorFotos = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        subiendoFotos = true
        if (esNuevo) {
            productoViewModel.prepararImagenesDesdeUri(uris, sesionId) { rutas, error ->
                subiendoFotos = false
                if (rutas.isNotEmpty()) fotosNuevas = fotosNuevas + rutas
                if (error != null) {
                    errorFormulario = error
                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                }
            }
        } else {
            productoViewModel.agregarImagenesDesdeUri(productoId, uris) { error ->
                subiendoFotos = false
                if (error == null) {
                    Toast.makeText(contexto, "Fotos agregadas", Toast.LENGTH_SHORT).show()
                } else {
                    errorFormulario = error
                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    if (!esNuevo && producto == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }
        return
    }

   LaunchedEffect(categorias,producto?.id) {
       if(categoria.isBlank()){
           categoria= producto?.categoria.orEmpty()
               .ifBlank { categorias.firstOrNull()?.nombre.orEmpty() }
       }
   }

    fun salir() {
        if (esNuevo) productoViewModel.descartarTemporales(sesionId)
        onVolver()
    }

    fun guardar() {
        val precioNumero = precio.trim().toIntOrNull()
        val stockNumero = stock.trim().toIntOrNull()
        val problema = when {
            nombre.isBlank() -> "Escribe el nombre de la pieza."
            categoria.isBlank() -> "Indica una categoría."
            descripcion.isBlank() -> "Agrega una descripción para el catálogo."
            materiales.isBlank() -> "Describe los materiales y la técnica."
            precioNumero == null || precioNumero <= 0 ->
                "El precio debe ser un número mayor que cero."
            stockNumero == null || stockNumero < 0 ->
                "El stock debe ser un número igual o mayor que cero."
            else -> null
        }
        if (problema != null) {
            errorFormulario = problema
            return
        }

        errorFormulario = null
        guardando = true
        productoViewModel.guardarProducto(
            producto = (producto ?: Producto(
                nombre = "",
                categoria = "",
                descripcion = "",
                materialesTecnica = "",
                precio = 0,
                stock = 0
            )).copy(
                nombre = nombre,
                categoria = categoria,
                descripcion = descripcion,
                materialesTecnica = materiales,
                precio = precioNumero ?: 0,
                stock = stockNumero ?: 0,
                codigoQr = codigoQr
            ),
            fotosNuevas = if (esNuevo) fotosNuevas else emptyList(),
            sesionTemporal = if (esNuevo) sesionId else null,
            onResultado = { mensaje, id ->
                guardando = false
                if (mensaje != null) {
                    errorFormulario = mensaje
                } else if (id != null) {
                    Toast.makeText(contexto, "Pieza guardada", Toast.LENGTH_SHORT).show()
                    onGuardado(id)
                }
            }
        )
    }

    BackHandler { salir() }
    if (mostrarGestionCategorias) {
        AlertDialog(
            onDismissRequest = {
                if (!eliminandoCategoria) mostrarGestionCategorias = false
            },
            title = { Text("Categorías") },
            text = {
                Column {
                    categorias.forEach { cat ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = cat.nombre.orEmpty(),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                enabled = !eliminandoCategoria,
                                onClick = { categoriaAEliminar = cat }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = "Eliminar ${cat.nombre}"
                                )
                            }
                        }
                    }
                    errorGestionCategoria?.let { mensaje ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminandoCategoria,
                    onClick = { mostrarGestionCategorias = false }
                ) {
                    Text("Cerrar")
                }
            }
        )
    }
    if (mostrarNuevaCategoria) {
        AlertDialog(
            onDismissRequest = {
                if (!creandoCategoria) mostrarNuevaCategoria = false
            },
            title = { Text("Nueva categoría") },
            text = {
                Column {
                    OutlinedTextField(
                        value = nuevaCategoriaNombre,
                        onValueChange = { nuevaCategoriaNombre = it },
                        label = { Text("Nombre") },
                        singleLine = true,
                        enabled = !creandoCategoria,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(10.dp))
                    OutlinedTextField(
                        value = nuevaCategoriaDescripcion,
                        onValueChange = { nuevaCategoriaDescripcion = it },
                        label = { Text("Descripción (opcional)") },
                        minLines = 2,
                        maxLines = 3,
                        enabled = !creandoCategoria,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    errorNuevaCategoria?.let { mensaje ->
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = mensaje,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = !creandoCategoria && nuevaCategoriaNombre.isNotBlank(),
                    onClick = {
                        creandoCategoria = true
                        errorNuevaCategoria = null
                        productoViewModel.crearCategoria(
                            nombre = nuevaCategoriaNombre,
                            descripcion = nuevaCategoriaDescripcion
                        ) { error ->
                            creandoCategoria = false
                            if (error == null) {
                                categoria = nuevaCategoriaNombre.trim()
                                mostrarNuevaCategoria = false
                                Toast.makeText(contexto, "Categoría creada", Toast.LENGTH_SHORT).show()
                            } else {
                                errorNuevaCategoria = error
                            }
                        }
                    }
                ) {
                    if (creandoCategoria) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Crear")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !creandoCategoria,
                    onClick = { mostrarNuevaCategoria = false }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    categoriaAEliminar?.let { cat ->
        AlertDialog(
            onDismissRequest = {
                if (!eliminandoCategoria) categoriaAEliminar = null
            },
            title = { Text("Eliminar categoría") },
            text = {
                Text("¿Eliminar \"${cat.nombre}\"? Solo se puede si no tiene productos asociados.")
            },
            confirmButton = {
                TextButton(
                    enabled = !eliminandoCategoria,
                    onClick = {
                        val id = cat.idCategoria
                        if (id == null) {
                            errorGestionCategoria = "Categoría inválida."
                            categoriaAEliminar = null
                            return@TextButton
                        }
                        eliminandoCategoria = true
                        errorGestionCategoria = null
                        productoViewModel.eliminarCategoria(id) { error ->
                            eliminandoCategoria = false
                            categoriaAEliminar = null
                            if (error == null) {
                                if (categoria.equals(cat.nombre.orEmpty(), ignoreCase = true)) {
                                    categoria = ""
                                }
                                Toast.makeText(contexto, "Categoría eliminada", Toast.LENGTH_SHORT).show()
                            } else {
                                errorGestionCategoria = error
                            }
                        }
                    }
                ) {
                    if (eliminandoCategoria) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp
                        )
                    } else {
                        Text("Eliminar")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    enabled = !eliminandoCategoria,
                    onClick = { categoriaAEliminar = null }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = if (esNuevo) "Nueva pieza" else "Editar pieza",
                        style = MaterialTheme.typography.titleLarge
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { salir() }) {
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
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 12.dp,
                shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp)
            ) {
                Button(
                    onClick = { guardar() },
                    enabled = !guardando && !subiendoFotos,
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 14.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(50)
                ) {
                    if (guardando) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                        Spacer(Modifier.size(10.dp))
                    } else {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.size(8.dp))
                    }
                    Text(if (esNuevo) "Crear pieza" else "Guardar cambios")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            Text(
                text = if (esNuevo) {
                    "Completa la ficha de la nueva creación. Podrás ajustar las fotos ahora o después."
                } else {
                    "Actualiza la información de la pieza. Los cambios se reflejan de inmediato en el catálogo."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (errorFormulario != null) {
                Spacer(Modifier.height(12.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = errorFormulario.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre de la pieza") },
                placeholder = { Text("Ej: Jarrón de greda") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Categoría",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                TextButton(
                    onClick = {
                        errorGestionCategoria = null
                        mostrarGestionCategorias = true
                    }
                ) {
                    Text("Gestionar")
                }
            }


            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                categorias.forEach { cat ->
                    val nombreCat = cat.nombre.orEmpty()
                    ChipCategoria(
                        texto = nombreCat,
                        seleccionado = categoria.equals(nombreCat, ignoreCase = true),
                        onClick = { categoria = nombreCat }
                    )
                }

                ChipCategoria(
                    texto = "+ Nueva",
                    seleccionado = false,
                    onClick = {
                        nuevaCategoriaNombre = ""
                        nuevaCategoriaDescripcion = ""
                        errorNuevaCategoria = null
                        mostrarNuevaCategoria = true
                    }
                )
            }

            if (categorias.isEmpty()) {
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Cargando categorías...",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = { Text("Descripción") },
                placeholder = { Text("Historia, uso y detalles de la pieza") },
                minLines = 3,
                maxLines = 6,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = materiales,
                onValueChange = { materiales = it },
                label = { Text("Materiales y técnica") },
                placeholder = { Text("Ej: Greda cocida a leña, torno y esmalte natural") },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = precio,
                    onValueChange = { texto -> precio = texto.filter { it.isDigit() } },
                    label = { Text("Precio (CLP)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = stock,
                    onValueChange = { texto -> stock = texto.filter { it.isDigit() } },
                    label = { Text("Stock") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(14.dp))

            OutlinedTextField(
                value = codigoQr,
                onValueChange = { codigoQr = it },
                label = { Text("Código QR") },
                placeholder = { Text("Se genera automáticamente si lo dejas vacío") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(22.dp))

            SeccionFotosFormulario(
                rutasVisibles = if (esNuevo) fotosNuevas else fotosExistentes.map { it.ruta },
                esNuevo = esNuevo,
                categoria = categoria,
                subiendo = subiendoFotos,
                onAgregarTelefono = {
                    selectorFotos.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                onAgregarUrl = {
                    urlTexto = ""
                    mostrarDialogoUrl = true
                },
                onQuitar = { ruta ->
                    productoViewModel.eliminarArchivo(ruta)
                    fotosNuevas = fotosNuevas - ruta
                },
                onGestionar = { onGestionarFotos(productoId) }
            )

            Spacer(Modifier.height(28.dp))
        }
    }

    if (mostrarDialogoUrl) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoUrl = false },
            title = { Text("Agregar foto desde una URL") },
            text = {
                Column {
                    Text(
                        text = "Pega el enlace directo de una imagen (JPG, PNG o WebP).",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedTextField(
                        value = urlTexto,
                        onValueChange = { urlTexto = it },
                        label = { Text("https://...") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val enlace = urlTexto.trim()
                        if (!enlace.startsWith("http://") && !enlace.startsWith("https://")) {
                            Toast.makeText(contexto, "El enlace debe comenzar con http:// o https://", Toast.LENGTH_LONG).show()
                            return@Button
                        }
                        mostrarDialogoUrl = false
                        subiendoFotos = true
                        if (esNuevo) {
                            productoViewModel.prepararImagenDesdeUrl(enlace, sesionId) { ruta, error ->
                                subiendoFotos = false
                                if (ruta != null) fotosNuevas = fotosNuevas + ruta
                                if (error != null) {
                                    errorFormulario = error
                                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                }
                            }
                        } else {
                            productoViewModel.agregarImagenDesdeUrl(productoId, enlace) { error ->
                                subiendoFotos = false
                                if (error == null) {
                                    Toast.makeText(contexto, "Foto agregada", Toast.LENGTH_SHORT).show()
                                } else {
                                    errorFormulario = error
                                    Toast.makeText(contexto, error, Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    shape = RoundedCornerShape(50)
                ) { Text("Descargar") }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoUrl = false }) { Text("Cancelar") }
            },
            containerColor = MaterialTheme.colorScheme.surface,
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@Composable
private fun SeccionFotosFormulario(
    rutasVisibles: List<String>,
    esNuevo: Boolean,
    categoria: String,
    subiendo: Boolean,
    onAgregarTelefono: () -> Unit,
    onAgregarUrl: () -> Unit,
    onQuitar: (String) -> Unit,
    onGestionar: () -> Unit
) {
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
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(Modifier.size(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Fotos de la pieza",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (esNuevo) {
                            "Se guardan al crear la pieza. La primera será la portada."
                        } else {
                            "La primera foto del listado se usa como portada."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            if (rutasVisibles.isNotEmpty()) {
                Spacer(Modifier.height(14.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(rutasVisibles) { ruta ->
                        Box(modifier = Modifier.size(86.dp)) {
                            ImagenProducto(
                                ruta = ruta,
                                categoria = categoria.ifBlank { "Cerámica" },
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(14.dp)),
                                contentScale = ContentScale.Crop
                            )
                            if (esNuevo) {
                                Surface(
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.92f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                ) {
                                    IconButton(
                                        onClick = { onQuitar(ruta) },
                                        modifier = Modifier.size(26.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Close,
                                            contentDescription = "Quitar foto",
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onAgregarTelefono,
                    enabled = !subiendo,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.AddAPhoto, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("Teléfono")
                }
                OutlinedButton(
                    onClick = onAgregarUrl,
                    enabled = !subiendo,
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Outlined.Link, contentDescription = null, modifier = Modifier.size(17.dp))
                    Spacer(Modifier.size(6.dp))
                    Text("URL")
                }
            }

            if (!esNuevo) {
                TextButton(onClick = onGestionar, modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        Icons.Filled.PhotoLibrary,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(Modifier.size(6.dp))
                    Text("Administrar portada, orden y eliminación")
                }
            }
        }
    }
}
