package com.aleyleo.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aleyleo.app.model.EstadoPedido
import com.aleyleo.app.ui.theme.VerdeBosque
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Color asociado a cada estado del pedido. */
@Composable
fun colorEstado(estado: String): Color = when (estado) {
    EstadoPedido.GENERADA -> MaterialTheme.colorScheme.primary
    EstadoPedido.RECIBIDA -> MaterialTheme.colorScheme.secondary
    EstadoPedido.EN_PREPARACION -> MaterialTheme.colorScheme.tertiary
    EstadoPedido.FINALIZADA -> VerdeBosque
    else -> MaterialTheme.colorScheme.outline
}

/** Píldora con el estado actual del pedido. */
@Composable
fun ChipEstado(
    estado: String,
    modifier: Modifier = Modifier
) {
    val color = colorEstado(estado)
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Text(
                text = EstadoPedido.etiqueta(estado),
                style = MaterialTheme.typography.labelMedium,
                color = color,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

/** Barra de progreso con los cuatro estados de la solicitud. */
@Composable
fun ProgresoEstados(
    estadoActual: String,
    modifier: Modifier = Modifier
) {
    val actual = EstadoPedido.indice(estadoActual)
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        EstadoPedido.flujo.forEachIndexed { indice, estado ->
            val alcanzado = indice <= actual
            val color = if (alcanzado) colorEstado(estado) else MaterialTheme.colorScheme.outlineVariant
            Box(
                modifier = Modifier
                    .size(if (indice == actual) 12.dp else 9.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            if (indice < EstadoPedido.flujo.lastIndex) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 3.dp)
                        .height(2.dp)
                        .clip(CircleShape)
                        .background(
                            if (indice < actual) colorEstado(estado)
                            else MaterialTheme.colorScheme.outlineVariant
                        )
                )
            }
        }
    }
}

fun formatearFecha(millis: Long): String {
    val formato = SimpleDateFormat("d MMM yyyy · HH:mm", Locale("es", "CL"))
    return formato.format(Date(millis))
}
