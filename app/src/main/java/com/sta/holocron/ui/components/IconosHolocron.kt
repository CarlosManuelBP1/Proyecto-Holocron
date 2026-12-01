package com.sta.holocron.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@Composable
fun LimpiarIcon(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.onSurfaceVariant
    Canvas(
        modifier = modifier
            .size(20.dp)
            .semantics { contentDescription = "Limpiar búsqueda" },
    ) {
        val margen = size.minDimension * 0.25f
        drawLine(
            color = color,
            start = Offset(margen, margen),
            end = Offset(size.width - margen, size.height - margen),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
        drawLine(
            color = color,
            start = Offset(size.width - margen, margen),
            end = Offset(margen, size.height - margen),
            strokeWidth = 2.5.dp.toPx(),
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun IndicadorNavegacion(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary
    Canvas(
        modifier = modifier
            .size(22.dp)
            .semantics { contentDescription = "Abrir detalle" },
    ) {
        val path = Path().apply {
            moveTo(size.width * 0.32f, size.height * 0.2f)
            lineTo(size.width * 0.68f, size.height * 0.5f)
            lineTo(size.width * 0.32f, size.height * 0.8f)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun SimboloHolocron(modifier: Modifier = Modifier) {
    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.secondary
    Canvas(
        modifier = modifier
            .size(132.dp)
            .semantics { contentDescription = "Símbolo original de holocrón" },
    ) {
        val centro = Offset(size.width / 2f, size.height / 2f)
        val outer = Path().apply {
            moveTo(centro.x, size.height * 0.06f)
            lineTo(size.width * 0.94f, centro.y)
            lineTo(centro.x, size.height * 0.94f)
            lineTo(size.width * 0.06f, centro.y)
            close()
        }
        val inner = Path().apply {
            moveTo(centro.x, size.height * 0.25f)
            lineTo(size.width * 0.75f, centro.y)
            lineTo(centro.x, size.height * 0.75f)
            lineTo(size.width * 0.25f, centro.y)
            close()
        }

        drawPath(outer, primary, style = Stroke(width = 3.dp.toPx()))
        drawPath(inner, secondary, style = Stroke(width = 2.dp.toPx()))
        drawCircle(
            color = primary,
            radius = size.minDimension * 0.105f,
            center = centro,
            style = Stroke(width = 3.dp.toPx()),
        )
        drawLine(primary, Offset(centro.x, size.height * 0.06f), Offset(centro.x, size.height * 0.25f), 2.dp.toPx())
        drawLine(primary, Offset(size.width * 0.94f, centro.y), Offset(size.width * 0.75f, centro.y), 2.dp.toPx())
        drawLine(primary, Offset(centro.x, size.height * 0.94f), Offset(centro.x, size.height * 0.75f), 2.dp.toPx())
        drawLine(primary, Offset(size.width * 0.06f, centro.y), Offset(size.width * 0.25f, centro.y), 2.dp.toPx())
        drawCircle(color = secondary, radius = 3.dp.toPx(), center = centro)
    }
}
