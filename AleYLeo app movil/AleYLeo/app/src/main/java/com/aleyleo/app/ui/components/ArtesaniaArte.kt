package com.aleyleo.app.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke

/**
 * Ilustraciones de artesanías dibujadas con Canvas.
 * Cada categoría tiene su propia paleta y su propio motivo, de modo que las tarjetas
 * se sienten como fotos de taller sin necesidad de assets externos.
 */
data class PaletaArtesania(
    val fondoInicio: Color,
    val fondoFin: Color,
    val trazo: Color
)

fun paletaDeCategoria(categoria: String): PaletaArtesania = when {
    categoria.contains("cerám", ignoreCase = true) || categoria.contains("ceram", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF9E3D5), Color(0xFFEFC7AF), Color(0xFFA34E2C))

    categoria.contains("textil", ignoreCase = true) || categoria.contains("lana", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF4E8D2), Color(0xFFE6CFA5), Color(0xFF8B6A31))

    categoria.contains("madera", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF2E5D2), Color(0xFFDCC19E), Color(0xFF79492A))

    categoria.contains("mimbre", ignoreCase = true) || categoria.contains("cester", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF7EEDA), Color(0xFFEADCB4), Color(0xFF9A7A3B))

    categoria.contains("joy", ignoreCase = true) || categoria.contains("plata", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF5E4E2), Color(0xFFE6C3C6), Color(0xFF9A4A5A))

    categoria.contains("cuero", ignoreCase = true) ->
        PaletaArtesania(Color(0xFFF3E2D7), Color(0xFFDDBBA3), Color(0xFF8B4B2B))

    else ->
        PaletaArtesania(Color(0xFFEEE8DA), Color(0xFFD9D0BE), Color(0xFF6B6151))
}

@Composable
fun ArteArtesania(
    categoria: String,
    modifier: Modifier = Modifier
) {
    val paleta = paletaDeCategoria(categoria)
    Box(
        modifier = modifier.background(
            Brush.linearGradient(listOf(paleta.fondoInicio, paleta.fondoFin))
        )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            texturaSuave(paleta.trazo)
            motivoDeCategoria(categoria, paleta.trazo)
        }
    }
}

private fun DrawScope.texturaSuave(c: Color) {
    val w = size.width
    val h = size.height
    drawCircle(c.copy(alpha = 0.07f), radius = w * 0.46f, center = Offset(w * 0.95f, h * 0.06f))
    drawCircle(c.copy(alpha = 0.05f), radius = w * 0.30f, center = Offset(w * 0.02f, h * 0.98f))
    drawArc(
        color = c.copy(alpha = 0.08f),
        startAngle = 200f,
        sweepAngle = 140f,
        useCenter = false,
        topLeft = Offset(w * 0.02f, h * 0.05f),
        size = Size(w * 0.55f, h * 0.55f),
        style = Stroke(width = w * 0.010f)
    )
}

private fun DrawScope.motivoDeCategoria(categoria: String, c: Color) {
    when {
        categoria.contains("cerám", true) || categoria.contains("ceram", true) -> motivoCeramica(c)
        categoria.contains("textil", true) || categoria.contains("lana", true) -> motivoTextil(c)
        categoria.contains("madera", true) -> motivoMadera(c)
        categoria.contains("mimbre", true) || categoria.contains("cester", true) -> motivoMimbre(c)
        categoria.contains("joy", true) || categoria.contains("plata", true) -> motivoJoyeria(c)
        else -> motivoHoja(c)
    }
}

private fun DrawScope.motivoCeramica(c: Color) {
    val w = size.width
    val h = size.height

    val cuerpo = Path().apply {
        moveTo(w * 0.40f, h * 0.35f)
        cubicTo(w * 0.25f, h * 0.44f, w * 0.27f, h * 0.71f, w * 0.42f, h * 0.77f)
        cubicTo(w * 0.47f, h * 0.795f, w * 0.53f, h * 0.795f, w * 0.58f, h * 0.77f)
        cubicTo(w * 0.73f, h * 0.71f, w * 0.75f, h * 0.44f, w * 0.60f, h * 0.35f)
        close()
    }
    drawPath(cuerpo, c.copy(alpha = 0.16f))
    drawPath(cuerpo, c, style = Stroke(width = w * 0.013f))

    // Cuello y boca de la vasija
    drawLine(c, Offset(w * 0.43f, h * 0.36f), Offset(w * 0.43f, h * 0.25f), w * 0.013f)
    drawLine(c, Offset(w * 0.57f, h * 0.36f), Offset(w * 0.57f, h * 0.25f), w * 0.013f)
    drawLine(c, Offset(w * 0.41f, h * 0.25f), Offset(w * 0.59f, h * 0.25f), w * 0.016f)

    // Guardas pintadas
    drawArc(
        color = c.copy(alpha = 0.65f),
        startAngle = 195f, sweepAngle = 150f, useCenter = false,
        topLeft = Offset(w * 0.35f, h * 0.46f),
        size = Size(w * 0.30f, h * 0.10f),
        style = Stroke(width = w * 0.012f)
    )
    drawArc(
        color = c.copy(alpha = 0.45f),
        startAngle = 195f, sweepAngle = 150f, useCenter = false,
        topLeft = Offset(w * 0.33f, h * 0.56f),
        size = Size(w * 0.34f, h * 0.12f),
        style = Stroke(width = w * 0.010f)
    )
    drawCircle(c.copy(alpha = 0.40f), radius = w * 0.016f, center = Offset(w * 0.50f, h * 0.51f))
}

private fun DrawScope.motivoTextil(c: Color) {
    val w = size.width
    val h = size.height
    val izq = w * 0.25f
    val der = w * 0.75f
    val arriba = h * 0.25f
    val abajo = h * 0.67f

    // Telar: barra superior
    drawLine(c, Offset(w * 0.19f, arriba), Offset(w * 0.81f, arriba), w * 0.020f)

    // Rombos tejidos
    val pasos = 3
    val ancho = (der - izq) / pasos
    for (i in 0 until pasos) {
        val x0 = izq + i * ancho
        val cx = x0 + ancho / 2f
        val rombo = Path().apply {
            moveTo(cx, arriba)
            lineTo(x0 + ancho, arriba + (abajo - arriba) / 2f)
            lineTo(cx, abajo)
            lineTo(x0, arriba + (abajo - arriba) / 2f)
            close()
        }
        drawPath(rombo, c.copy(alpha = if (i == 1) 0.22f else 0.12f))
        drawPath(rombo, c.copy(alpha = 0.55f), style = Stroke(width = w * 0.008f))
    }

    // Flecos
    for (i in 0..6) {
        val x = izq + (der - izq) * i / 6f
        drawLine(c.copy(alpha = 0.75f), Offset(x, abajo), Offset(x, abajo + h * 0.09f), w * 0.008f)
    }
}

private fun DrawScope.motivoMadera(c: Color) {
    val w = size.width
    val h = size.height
    val centro = Offset(w * 0.40f, h * 0.52f)

    // Anillos de la madera
    for (i in 0..4) {
        drawCircle(
            color = c.copy(alpha = 0.55f - i * 0.09f),
            radius = w * (0.045f + i * 0.053f),
            center = centro,
            style = Stroke(width = w * 0.011f)
        )
    }

    // Tablón tallado
    val tablonTop = Offset(w * 0.69f, h * 0.24f)
    val tablonTam = Size(w * 0.16f, h * 0.52f)
    drawRoundRect(
        color = c.copy(alpha = 0.16f),
        topLeft = tablonTop, size = tablonTam,
        cornerRadius = CornerRadius(w * 0.07f)
    )
    drawRoundRect(
        color = c,
        topLeft = tablonTop, size = tablonTam,
        cornerRadius = CornerRadius(w * 0.07f),
        style = Stroke(width = w * 0.012f)
    )
    for (i in 1..2) {
        val x = w * (0.69f + i * 0.053f)
        drawLine(c.copy(alpha = 0.45f), Offset(x, h * 0.33f), Offset(x, h * 0.67f), w * 0.007f)
    }
}

private fun DrawScope.motivoMimbre(c: Color) {
    val w = size.width
    val h = size.height

    // Asa del canasto
    drawArc(
        color = c,
        startAngle = 180f, sweepAngle = 180f, useCenter = false,
        topLeft = Offset(w * 0.36f, h * 0.25f),
        size = Size(w * 0.28f, h * 0.38f),
        style = Stroke(width = w * 0.013f)
    )

    // Cuerpo
    val cuerpo = Path().apply {
        moveTo(w * 0.26f, h * 0.45f)
        lineTo(w * 0.74f, h * 0.45f)
        cubicTo(w * 0.72f, h * 0.73f, w * 0.62f, h * 0.79f, w * 0.50f, h * 0.79f)
        cubicTo(w * 0.38f, h * 0.79f, w * 0.28f, h * 0.73f, w * 0.26f, h * 0.45f)
        close()
    }
    drawPath(cuerpo, c.copy(alpha = 0.16f))
    drawPath(cuerpo, c, style = Stroke(width = w * 0.013f))

    // Tramado
    for (i in 1..3) {
        val y = h * (0.45f + i * 0.077f)
        drawLine(c.copy(alpha = 0.55f), Offset(w * 0.29f, y), Offset(w * 0.71f, y), w * 0.008f)
    }
    for (i in 1..4) {
        val x = w * (0.26f + i * 0.096f)
        drawLine(c.copy(alpha = 0.35f), Offset(x, h * 0.47f), Offset(x, h * 0.76f), w * 0.006f)
    }
    drawLine(c, Offset(w * 0.23f, h * 0.45f), Offset(w * 0.77f, h * 0.45f), w * 0.016f)
}

private fun DrawScope.motivoJoyeria(c: Color) {
    val w = size.width
    val h = size.height

    // Cordón
    val cadena = Path().apply {
        moveTo(w * 0.26f, h * 0.30f)
        quadraticBezierTo(w * 0.50f, h * 0.72f, w * 0.74f, h * 0.30f)
    }
    drawPath(cadena, c, style = Stroke(width = w * 0.012f))

    // Cuentas
    for (i in 0..4) {
        val t = i / 4f
        val x = (1 - t) * (1 - t) * w * 0.26f + 2 * (1 - t) * t * w * 0.50f + t * t * w * 0.74f
        val y = (1 - t) * (1 - t) * h * 0.30f + 2 * (1 - t) * t * h * 0.72f + t * t * h * 0.30f
        val radio = w * (if (i == 2) 0.042f else 0.026f)
        drawCircle(c.copy(alpha = 0.85f), radius = radio, center = Offset(x, y))
        drawCircle(c.copy(alpha = 0.30f), radius = radio * 1.35f, center = Offset(x, y), style = Stroke(w * 0.008f))
    }

    // Dije
    val gota = Path().apply {
        moveTo(w * 0.50f, h * 0.18f)
        cubicTo(w * 0.56f, h * 0.25f, w * 0.54f, h * 0.34f, w * 0.50f, h * 0.34f)
        cubicTo(w * 0.46f, h * 0.34f, w * 0.44f, h * 0.25f, w * 0.50f, h * 0.18f)
        close()
    }
    drawPath(gota, c.copy(alpha = 0.32f))
    drawPath(gota, c, style = Stroke(w * 0.010f))
}

private fun DrawScope.motivoHoja(c: Color) {
    val w = size.width
    val h = size.height

    val hoja = Path().apply {
        moveTo(w * 0.50f, h * 0.22f)
        cubicTo(w * 0.72f, h * 0.34f, w * 0.72f, h * 0.64f, w * 0.50f, h * 0.78f)
        cubicTo(w * 0.28f, h * 0.64f, w * 0.28f, h * 0.34f, w * 0.50f, h * 0.22f)
        close()
    }
    drawPath(hoja, c.copy(alpha = 0.18f))
    drawPath(hoja, c, style = Stroke(w * 0.013f))
    drawLine(c, Offset(w * 0.50f, h * 0.26f), Offset(w * 0.50f, h * 0.86f), w * 0.011f)
    for (i in 1..3) {
        val y = h * (0.38f + i * 0.10f)
        drawLine(c.copy(alpha = 0.5f), Offset(w * 0.50f, y), Offset(w * 0.62f, y - h * 0.05f), w * 0.008f)
        drawLine(c.copy(alpha = 0.5f), Offset(w * 0.50f, y), Offset(w * 0.38f, y - h * 0.05f), w * 0.008f)
    }
}
