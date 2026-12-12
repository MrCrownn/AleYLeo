package com.aleyleo.app.navigation

sealed class Routes(val ruta: String) {
    object Login : Routes("login")
    object Catalogo : Routes("catalogo")
    object DetalleProducto : Routes("detalle_producto/{productoId}") {
        fun crearRuta(productoId: Int) = "detalle_producto/$productoId"
    }
    object Carrito : Routes("carrito")
    object Favoritos : Routes("favoritos")
    object Pedidos : Routes("pedidos")
    object Perfil : Routes("perfil")
    object Qr : Routes("qr")
    object Usuarios: Routes("usuarios")

    object Auditoria: Routes("auditoria")

    /** `-1` indica una pieza nueva. */
    object ProductoFormulario : Routes("producto_form/{productoId}") {
        fun crearRuta(productoId: Int) = "producto_form/$productoId"
    }

    object GaleriaProducto : Routes("producto_galeria/{productoId}") {
        fun crearRuta(productoId: Int) = "producto_galeria/$productoId"
    }
}
