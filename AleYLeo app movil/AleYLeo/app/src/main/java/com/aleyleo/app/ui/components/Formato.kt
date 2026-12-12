package com.aleyleo.app.ui.components

import java.text.NumberFormat
import java.util.Locale

fun formatearPrecio(precio: Int): String {
    val formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CL"))
    return "$" + formato.format(precio)
}
