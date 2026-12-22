package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rdvnrslnn.aracbakim.R

/** Telefondaki uygulama simgesinin aynısı, yuvarlak köşeli kare içinde. */
@Composable
fun AppLogo(size: Dp, modifier: Modifier = Modifier, borderColor: Color = Color.Transparent) {
    val shape = RoundedCornerShape(percent = 25)
    Box(modifier.size(size).clip(shape).border(2.dp, borderColor, shape)) {
        Image(painterResource(R.drawable.ic_launcher_background), contentDescription = null, modifier = Modifier.fillMaxSize())
        // Telefon simgenin kenarlarını kırpar; burada da aynı yakınlıkta görünsün.
        Image(
            painterResource(R.drawable.ic_launcher_foreground),
            contentDescription = null,
            modifier = Modifier.fillMaxSize().scale(1.4f),
        )
    }
}
