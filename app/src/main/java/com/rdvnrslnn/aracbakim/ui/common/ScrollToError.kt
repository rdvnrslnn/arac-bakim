package com.rdvnrslnn.aracbakim.ui.common

import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Modifier

/**
 * Kaydet'e basılınca hatalı kutu ekranın dışında kalmışsa formu o kutuya kaydırır.
 *
 * @param isFirstError formdaki ilk hatalı kutu bu mu
 * @param failedSaves hata yüzünden kaydedilemeyen deneme sayısı; aynı hatayla tekrar basılınca da kaydırsın diye
 */
@Composable
fun Modifier.scrollToOnError(isFirstError: Boolean, failedSaves: Int): Modifier {
    val requester = remember { BringIntoViewRequester() }
    LaunchedEffect(failedSaves) {
        if (isFirstError) {
            withFrameNanos {} // Hata yazısı da yerleşsin, kutuyla birlikte görünsün.
            requester.bringIntoView()
        }
    }
    return bringIntoViewRequester(requester)
}
