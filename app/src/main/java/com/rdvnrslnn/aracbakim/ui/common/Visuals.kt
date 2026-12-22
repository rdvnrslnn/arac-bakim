package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rdvnrslnn.aracbakim.ui.theme.linkColor

/** Türk plakası görünümü: solda mavi TR şeridi, beyaz zemin, siyah çerçeve. */
@Composable
fun PlateBadge(plate: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier
            .height(30.dp)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, Color(0xFF111111), shape)
            .semantics { contentDescription = "Plaka $plate" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.fillMaxHeight().background(Color(0xFF1F3FA6)).padding(horizontal = 5.dp, vertical = 3.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text("TR", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            formatPlate(plate),
            color = Color(0xFF111111),
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

/** "78as999" -> "78 AS 999": il kodu, harfler ve rakamlar arasına boşluk koyar. */
fun formatPlate(plate: String): String {
    val clean = plate.uppercase().filter { it.isLetterOrDigit() }
    val match = Regex("^(\\d{2})([A-ZÇĞİÖŞÜ]{1,3})(\\d{2,5})$").find(clean) ?: return plate.uppercase().trim()
    return match.groupValues.drop(1).joinToString(" ")
}

/**
 * Dolan halka: [fraction] 0..1 ne kadarının dolduğunu gösterir, ortada simge.
 * Açılışta 0'dan dolarak gelir.
 */
@Composable
fun StatusRing(
    fraction: Float?,
    color: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    strokeWidth: Dp = 6.dp,
) {
    var started by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { started = true }
    val animated by animateFloatAsState(
        targetValue = if (started) (fraction ?: 0f).coerceIn(0f, 1f) else 0f,
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "ring",
    )
    val track = color.copy(alpha = 0.16f)
    Box(modifier.size(size).clearAndSetSemantics {}, contentAlignment = Alignment.Center) {
        Canvas(Modifier.size(size)) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2
            val arcSize = Size(this.size.width - stroke, this.size.height - stroke)
            drawArc(track, 0f, 360f, false, Offset(inset, inset), arcSize, style = Stroke(stroke))
            if (fraction != null && animated > 0f) {
                drawArc(color, -90f, 360f * animated, false, Offset(inset, inset), arcSize, style = Stroke(stroke, cap = StrokeCap.Round))
            }
        }
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size * 0.42f))
    }
}

/** Büyük geri sayım rozeti: "10 GÜN", "1 GEÇTİ", "BUGÜN" ya da tarih yoksa "?". */
@Composable
fun CountdownBadge(
    daysLeft: Long?,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 58.dp,
    textColor: Color = color,
) {
    val (big, small) = when {
        daysLeft == null -> "?" to "TARİH"
        daysLeft == 0L -> "!" to "BUGÜN"
        daysLeft < 0 -> "${-daysLeft}" to "GEÇTİ"
        else -> "$daysLeft" to "GÜN"
    }
    Column(
        modifier
            .size(size)
            .clip(RoundedCornerShape(14.dp))
            .background(color.copy(alpha = 0.14f))
            .clearAndSetSemantics {},
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            big,
            color = textColor,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (big.length >= 3) 18.sp else 22.sp,
            lineHeight = 22.sp,
        )
        Text(small, color = textColor, fontWeight = FontWeight.Bold, fontSize = 9.sp, lineHeight = 11.sp)
    }
}

/** Uygulama açılışında rakamlar bir kez sayarak yükselir; sonraki değişikliklerde eski değerden yenisine. */
private var introPlayed = false

@Composable
fun animatedNumber(target: Double, durationMs: Int = 900): Double {
    val start = rememberSaveable { if (introPlayed) target else 0.0 }
    val anim = remember { Animatable(start.toFloat()) }
    var done by remember { mutableStateOf(start == target) }
    LaunchedEffect(target) {
        done = false
        anim.animateTo(target.toFloat(), tween(durationMs, easing = FastOutSlowInEasing))
        done = true
        introPlayed = true
    }
    // Animasyon bitince küsuratı kaybetmemek için tam değeri göster.
    return if (done) target else anim.value.toDouble()
}

/** Kart başlığındaki "Tümü ›" gibi küçük bağlantı yazısı. */
@Composable
fun LinkText(text: String, modifier: Modifier = Modifier) {
    Text(
        "$text ›",
        style = MaterialTheme.typography.labelLarge,
        color = linkColor(),
        modifier = modifier,
    )
}
