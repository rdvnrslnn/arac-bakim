package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.ui.theme.StatusColors

enum class EmptyKind { MAINTENANCE, FUEL }

/** Boş liste ekranı: küçük çizim, başlık ve açıklama. */
@Composable
fun EmptyState(kind: EmptyKind, title: String, text: String, modifier: Modifier = Modifier) {
    val body = MaterialTheme.colorScheme.primary
    val light = MaterialTheme.colorScheme.primaryContainer
    val shadow = MaterialTheme.colorScheme.surfaceVariant
    Column(
        modifier.fillMaxWidth().padding(vertical = 16.dp, horizontal = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Canvas(Modifier.size(width = 180.dp, height = 120.dp)) {
            drawCar(body, light, shadow)
            when (kind) {
                EmptyKind.MAINTENANCE -> drawWrench(StatusColors.Soon)
                EmptyKind.FUEL -> drawPump(StatusColors.Soon)
            }
        }
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            text,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

/** 180x120'lik alana yandan görünen basit bir araba. */
private fun DrawScope.drawCar(body: Color, window: Color, shadow: Color) {
    val u = size.width / 180f
    drawOval(shadow, Offset(15 * u, 104 * u), Size(140 * u, 14 * u))
    val roof = Path().apply {
        moveTo(45 * u, 54 * u); lineTo(60 * u, 28 * u); lineTo(112 * u, 28 * u); lineTo(130 * u, 54 * u); close()
    }
    drawPath(roof, body.copy(alpha = 0.8f))
    drawRoundRect(window, Offset(66 * u, 33 * u), Size(20 * u, 17 * u), CornerRadius(3 * u))
    drawRoundRect(window, Offset(90 * u, 33 * u), Size(20 * u, 17 * u), CornerRadius(3 * u))
    drawRoundRect(body, Offset(25 * u, 52 * u), Size(125 * u, 42 * u), CornerRadius(13 * u))
    listOf(55f, 120f).forEach { x ->
        drawCircle(Color(0xFF222222), 14 * u, Offset(x * u, 95 * u))
        drawCircle(Color(0xFFBBBBBB), 5 * u, Offset(x * u, 95 * u))
    }
    drawCircle(Color(0xFFFFE08A), 4 * u, Offset(143 * u, 64 * u))
}

private fun DrawScope.drawWrench(color: Color) {
    val u = size.width / 180f
    rotate(35f, Offset(150 * u, 30 * u)) {
        drawRoundRect(color, Offset(146 * u, 30 * u), Size(9 * u, 40 * u), CornerRadius(4 * u))
        drawCircle(color, 11 * u, Offset(150.5f * u, 26 * u), style = Stroke(6 * u))
    }
}

private fun DrawScope.drawPump(color: Color) {
    val u = size.width / 180f
    drawRoundRect(color, Offset(150 * u, 30 * u), Size(22 * u, 64 * u), CornerRadius(4 * u))
    drawRoundRect(Color.White, Offset(154 * u, 36 * u), Size(14 * u, 12 * u), CornerRadius(2 * u))
    drawLine(color, Offset(172 * u, 44 * u), Offset(178 * u, 70 * u), 3 * u, StrokeCap.Round)
}
