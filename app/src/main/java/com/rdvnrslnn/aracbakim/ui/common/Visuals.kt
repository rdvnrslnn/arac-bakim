package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rdvnrslnn.aracbakim.ui.theme.linkColor

/** Ekranların sol ve sağ boşluğu. */
val ScreenPadding = 18.dp

/** Düğmelerin köşesi; hap biçimi yerine tabelaya yakın, hafif yuvarlak. */
val ButtonShape = RoundedCornerShape(8.dp)

/** Türk plakası görünümü: solda mavi TR şeridi, beyaz zemin, siyah çerçeve. */
@Composable
fun PlateBadge(plate: String, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(5.dp)
    Row(
        modifier
            .height(38.dp)
            .clip(shape)
            .background(Color.White)
            .border(2.dp, PlateInk, shape)
            .clearAndSetSemantics { contentDescription = "Plaka ${formatPlate(plate)}" },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.fillMaxHeight().background(Color(0xFF1F3FA6)).padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.BottomCenter,
        ) {
            Text("TR", color = Color.White, fontSize = 11.sp, lineHeight = 13.sp, fontWeight = FontWeight.Bold)
        }
        Text(
            formatPlate(plate),
            color = PlateInk,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 10.dp),
        )
    }
}

private val PlateInk = Color(0xFF1B1726)

/** "78as999" -> "78 AS 999": il kodu, harfler ve rakamlar arasına boşluk koyar. */
fun formatPlate(plate: String): String {
    val clean = plate.uppercase().filter { it.isLetterOrDigit() }
    val match = Regex("^(\\d{2})([A-ZÇĞİÖŞÜ]{1,3})(\\d{2,5})$").find(clean) ?: return plate.uppercase().trim()
    return match.groupValues.drop(1).joinToString(" ")
}

/** Ekranın asıl eylemi: tam genişlikte turuncu düğme. */
@Composable
fun MainActionButton(text: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiary,
            contentColor = MaterialTheme.colorScheme.onTertiary,
        ),
        modifier = modifier.heightIn(min = 50.dp),
    ) { Text(text, fontSize = 18.sp) }
}

/** İkinci derece eylem: çerçeveli düğme. */
@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    compact: Boolean = false,
) {
    OutlinedButton(
        onClick = onClick,
        shape = ButtonShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary),
        border = BorderStroke(if (compact) 1.5.dp else 2.dp, MaterialTheme.colorScheme.primary),
        contentPadding = PaddingValues(horizontal = if (compact) 10.dp else 12.dp, vertical = 4.dp),
        modifier = modifier.heightIn(min = if (compact) 38.dp else 46.dp),
    ) {
        icon?.let {
            Icon(it, contentDescription = null, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(text, fontSize = if (compact) 14.sp else 16.sp)
    }
}

/** Dokunulabilen yazı. Dokunma alanı yazıdan büyüktür. */
@Composable
fun TextLink(text: String, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    Row(
        modifier
            .clip(ButtonShape)
            .clickable(onClick = onClick, role = Role.Button)
            .heightIn(min = 48.dp)
            .padding(start = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        icon?.let {
            Icon(it, contentDescription = null, tint = linkColor(), modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text, style = MaterialTheme.typography.labelLarge, color = linkColor())
    }
}

/** Küçük başlık ve altında büyük sayı. */
@Composable
fun Figure(label: String, value: String, modifier: Modifier = Modifier) {
    Column(modifier) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge)
    }
}

/** Bölümleri ayıran kalınca çizgi. */
@Composable
fun SectionDivider(modifier: Modifier = Modifier) =
    HorizontalDivider(modifier, thickness = 2.dp)

/** Çizgiyle ayrılmış bölüm başlığı, sağında isteğe bağlı bir eylem. */
@Composable
fun SectionHeader(title: String, modifier: Modifier = Modifier, action: @Composable () -> Unit = {}) {
    SectionDivider(modifier.padding(top = 12.dp))
    Row(Modifier.fillMaxWidth().heightIn(min = 48.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(title, style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f).semantics { heading() })
        action()
    }
}
