package com.aleyleo.app.navigation

import android.app.Application
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.aleyleo.app.model.Rol
import com.aleyleo.app.session.SesionActual
import com.aleyleo.app.view.AuditoriaScreen
import com.aleyleo.app.view.CarritoScreen
import com.aleyleo.app.view.CatalogoScreen
import com.aleyleo.app.view.DetalleProductoScreen
import com.aleyleo.app.view.FavoritosScreen
import com.aleyleo.app.view.GaleriaProductoScreen
import com.aleyleo.app.view.LoginScreen
import com.aleyleo.app.view.PantallaRestringida
import com.aleyleo.app.view.PedidosScreen
import com.aleyleo.app.view.PerfilScreen
import com.aleyleo.app.view.ProductoFormularioScreen
import com.aleyleo.app.view.QrScreen
import com.aleyleo.app.view.UsuariosScreen
import com.aleyleo.app.viewmodel.AuditoriaViewModel
import com.aleyleo.app.viewmodel.CarritoViewModel
import com.aleyleo.app.viewmodel.PedidoViewModel
import com.aleyleo.app.viewmodel.ProductoViewModel
import com.aleyleo.app.viewmodel.QrViewModel
import com.aleyleo.app.viewmodel.UsuarioViewModel
import android.widget.Toast
import androidx.compose.runtime.LaunchedEffect
import com.aleyleo.app.session.SessionEvents
private data class DestinoBarra(
    val ruta: String,
    val etiqueta: String,
    val iconoActivo: ImageVector,
    val iconoInactivo: ImageVector
)

private val destinosBarra = listOf(
    DestinoBarra(
        ruta = Routes.Catalogo.ruta,
        etiqueta = "Catálogo",
        iconoActivo = Icons.Filled.Storefront,
        iconoInactivo = Icons.Outlined.Storefront
    ),
    DestinoBarra(
        ruta = Routes.Favoritos.ruta,
        etiqueta = "Favoritos",
        iconoActivo = Icons.Filled.Favorite,
        iconoInactivo = Icons.Outlined.FavoriteBorder
    ),
    DestinoBarra(
        ruta = Routes.Carrito.ruta,
        etiqueta = "Carrito",
        iconoActivo = Icons.Filled.ShoppingBag,
        iconoInactivo = Icons.Outlined.ShoppingBag
    ),
    DestinoBarra(
        ruta = Routes.Pedidos.ruta,
        etiqueta = "Pedidos",
        iconoActivo = Icons.AutoMirrored.Filled.ReceiptLong,
        iconoInactivo = Icons.AutoMirrored.Outlined.ReceiptLong
    ),
    DestinoBarra(
        ruta = Routes.Qr.ruta,
        etiqueta = "Escanear",
        iconoActivo = Icons.Filled.QrCodeScanner,
        iconoInactivo = Icons.Filled.QrCodeScanner
    )
)

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application
    val factory = ViewModelProvider.AndroidViewModelFactory.getInstance(application)

    val productoViewModel: ProductoViewModel = viewModel(factory = factory)
    val carritoViewModel: CarritoViewModel = viewModel(factory = factory)
    val usuarioViewModel: UsuarioViewModel = viewModel(factory = factory)
    val pedidoViewModel: PedidoViewModel = viewModel(factory = factory)
    val auditoriaViewModel: AuditoriaViewModel = viewModel()

    val qrViewModel: QrViewModel = viewModel()

    val itemsCarrito by carritoViewModel.itemsCarrito.collectAsStateWithLifecycle()
    val unidades = itemsCarrito.sumOf { it.cantidad }
    val usuario by usuarioViewModel.usuarioActual.collectAsStateWithLifecycle()
    val esAdmin = Rol.esAdmin(usuario)
    val inicio= remember {
        if (SesionActual.usuario.value != null){
            Routes.Catalogo.ruta
        }
        else{
            Routes.Login.ruta
        }
    }
    // La administradora no compra: su barra no muestra el carrito.
    val destinosVisibles = remember(esAdmin) {
        destinosBarra.filter { destino ->
            !esAdmin || destino.ruta != Routes.Carrito.ruta
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route


    LaunchedEffect(Unit) {
        SessionEvents.expirada.collect {
            if (navController.currentDestination?.route != Routes.Login.ruta) {
                Toast.makeText(
                    context,
                    "Tu sesión expiró. Inicia sesión de nuevo.",
                    Toast.LENGTH_LONG
                ).show()

                navController.navigate(Routes.Login.ruta) {
                    popUpTo(navController.graph.findStartDestination().id) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
        }
    }
    val rutasConBarra = remember(destinosVisibles) {
        destinosVisibles.map { it.ruta }.toSet()
    }
    val mostrarBarra = rutaActual in rutasConBarra
    fun navegarDestino(ruta: String) {
        navController.navigate(ruta) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun volverAlLogin() {
        navController.navigate(Routes.Login.ruta) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            if (mostrarBarra) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    destinosVisibles.forEach { destino ->
                        val seleccionado = rutaActual == destino.ruta
                        NavigationBarItem(
                            selected = seleccionado,
                            onClick = { navegarDestino(destino.ruta) },
                            icon = {
                                if (destino.ruta == Routes.Carrito.ruta && unidades > 0) {
                                    BadgedBox(
                                        badge = {
                                            Badge(
                                                containerColor = MaterialTheme.colorScheme.primary,
                                                contentColor = MaterialTheme.colorScheme.onPrimary
                                            ) {
                                                Text(unidades.toString())
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = if (seleccionado) destino.iconoActivo
                                            else destino.iconoInactivo,
                                            contentDescription = destino.etiqueta
                                        )
                                    }
                                } else {
                                    Icon(
                                        imageVector = if (seleccionado) destino.iconoActivo
                                        else destino.iconoInactivo,
                                        contentDescription = destino.etiqueta
                                    )
                                }
                            },
                            label = { Text(destino.etiqueta) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.Login.ruta) {
                LoginScreen(
                    usuarioViewModel = usuarioViewModel,
                    onLoginExitoso = {
                        navController.navigate(Routes.Catalogo.ruta) {
                            popUpTo(Routes.Login.ruta) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.Catalogo.ruta) {
                CatalogoScreen(
                    productoViewModel = productoViewModel,
                    carritoViewModel = carritoViewModel,
                    usuarioViewModel = usuarioViewModel,
                    esAdmin = esAdmin,
                    onVerDetalle = { productoId ->
                        navController.navigate(Routes.DetalleProducto.crearRuta(productoId))
                    },
                    onIrEscanerQr = { navegarDestino(Routes.Qr.ruta) },
                    onIrPerfil = { navController.navigate(Routes.Perfil.ruta) },
                    onNuevoProducto = {
                        navController.navigate(Routes.ProductoFormulario.crearRuta(-1))
                    }
                )
            }
            composable(Routes.Usuarios.ruta) {
                if (esAdmin) {
                    UsuariosScreen(
                        usuarioViewModel = usuarioViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                } else {
                    PantallaRestringida(
                        onVolver = { navController.popBackStack() },
                        mensaje = "Solo la administradora puede gestionar usuarios."
                    )
                }
            }

            composable(
                route = Routes.DetalleProducto.ruta,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) { entrada ->
                val productoId = entrada.arguments?.getInt("productoId") ?: 0
                DetalleProductoScreen(
                    productoId = productoId,
                    productoViewModel = productoViewModel,
                    carritoViewModel = carritoViewModel,
                    esAdmin = esAdmin,
                    onVolver = { navController.popBackStack() },
                    onIrCarrito = { navegarDestino(Routes.Carrito.ruta) },
                    onEditarProducto = { id ->
                        navController.navigate(Routes.ProductoFormulario.crearRuta(id))
                    },
                    onGestionarFotos = { id ->
                        navController.navigate(Routes.GaleriaProducto.crearRuta(id))
                    },
                    onEliminado = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.ProductoFormulario.ruta,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) { entrada ->
                val productoId = entrada.arguments?.getInt("productoId") ?: -1
                if (!esAdmin) {
                    PantallaRestringida(onVolver = { navController.popBackStack() })
                } else {
                    ProductoFormularioScreen(
                        productoId = productoId,
                        productoViewModel = productoViewModel,
                        onVolver = { navController.popBackStack() },
                        onGuardado = { id ->
                            if (productoId <= 0) {
                                navController.navigate(Routes.DetalleProducto.crearRuta(id)) {
                                    popUpTo(Routes.ProductoFormulario.ruta) { inclusive = true }
                                }
                            } else {
                                navController.popBackStack()
                            }
                        },
                        onGestionarFotos = { id ->
                            navController.navigate(Routes.GaleriaProducto.crearRuta(id))
                        }
                    )
                }
            }

            composable(
                route = Routes.GaleriaProducto.ruta,
                arguments = listOf(navArgument("productoId") { type = NavType.IntType })
            ) { entrada ->
                val productoId = entrada.arguments?.getInt("productoId") ?: 0
                if (!esAdmin) {
                    PantallaRestringida(
                        onVolver = { navController.popBackStack() },
                        mensaje = "Solo la administradora puede gestionar las fotos del catÃ¡logo."
                    )
                } else {
                    GaleriaProductoScreen(
                        productoId = productoId,
                        productoViewModel = productoViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                }
            }

            composable(Routes.Carrito.ruta) {
                CarritoScreen(
                    carritoViewModel = carritoViewModel,
                    usuarioViewModel = usuarioViewModel,
                    pedidoViewModel = pedidoViewModel,
                    onVolver = { navController.popBackStack() },
                    onIrCatalogo = { navegarDestino(Routes.Catalogo.ruta) },
                    onIrLogin = { navController.navigate(Routes.Login.ruta) },
                    onIrPedidos = { navegarDestino(Routes.Pedidos.ruta) }
                )
            }

            composable(Routes.Favoritos.ruta) {
                FavoritosScreen(
                    productoViewModel = productoViewModel,
                    carritoViewModel = carritoViewModel,
                    esAdmin = esAdmin,
                    onVerDetalle = { productoId ->
                        navController.navigate(Routes.DetalleProducto.crearRuta(productoId))
                    },
                    onVolver = { navController.popBackStack() },
                    onIrCatalogo = { navegarDestino(Routes.Catalogo.ruta) }
                )
            }

            composable(Routes.Pedidos.ruta) {
                PedidosScreen(
                    pedidoViewModel = pedidoViewModel,
                    usuarioViewModel = usuarioViewModel,
                    onIrCatalogo = { navegarDestino(Routes.Catalogo.ruta) },
                    onIrLogin = { navController.navigate(Routes.Login.ruta) }
                )
            }

            composable(Routes.Perfil.ruta) {
                PerfilScreen(
                    usuarioViewModel = usuarioViewModel,
                    pedidoViewModel = pedidoViewModel,
                    onVolver = { navController.popBackStack() },
                    onIrLogin = { navController.navigate(Routes.Login.ruta) },
                    onIrPedidos = { navegarDestino(Routes.Pedidos.ruta) },
                    onIrUsuarios = {navController.navigate(Routes.Usuarios.ruta)},
                    onIrAuditoria = {navController.navigate(Routes.Auditoria.ruta)},
                    onSesionCerrada = { volverAlLogin() }
                )
            }
            composable(Routes.Auditoria.ruta) {
                if (esAdmin) {
                    AuditoriaScreen(
                        auditoriaViewModel = auditoriaViewModel,
                        usuarioViewModel = usuarioViewModel,
                        onVolver = { navController.popBackStack() }
                    )
                } else {
                    PantallaRestringida(
                        onVolver = { navController.popBackStack() },
                        mensaje = "Solo la administradora puede ver la actividad del sistema."
                    )
                }
            }
            composable(Routes.Qr.ruta) {
                QrScreen(
                    qrViewModel = qrViewModel,
                    productoViewModel = productoViewModel,
                    onVolver = { navController.popBackStack() },
                    onVerProducto = {productoId -> navController.navigate(Routes.DetalleProducto.crearRuta(productoId))}
                )
            }
        }
    }
}
