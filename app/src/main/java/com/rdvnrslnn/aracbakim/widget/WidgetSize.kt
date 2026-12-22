package com.rdvnrslnn.aracbakim.widget

/** Widget'ın o anki boyutuna sığanlar. Yazılar kesilmesin diye dar ve kısa hâlde daha az şey gösterilir. */
data class WidgetSize(val maxParts: Int, val showIcons: Boolean) {
    /** Dar hâlde parça adı kesilmesin diye yazı biraz küçülür. */
    val textSp: Float get() = if (showIcons) 15f else 13f

    companion object {
        /** Kenar boşlukları, plaka satırı ve ayırıcı çizgi. */
        private const val FIXED_HEIGHT = 60

        /** 15sp yazılı bir satır; yazı boyutu ayarıyla büyür. */
        private const val ROW_HEIGHT = 20
        private const val ROW_PADDING = 6

        private const val ICON_MIN_WIDTH = 240

        /** Ölçü bilinmiyorsa (0) her şey gösterilir. */
        fun of(widthDp: Int, heightDp: Int, fontScale: Float): WidgetSize {
            val row = ROW_HEIGHT * fontScale + ROW_PADDING
            val rows = if (heightDp == 0) Int.MAX_VALUE else ((heightDp - FIXED_HEIGHT) / row).toInt()
            return WidgetSize(
                // Bir satır her zaman en yakın tarihe ayrılır.
                maxParts = (rows - 1).coerceIn(1, WidgetContent.MAX_PARTS),
                showIcons = widthDp == 0 || widthDp >= ICON_MIN_WIDTH * fontScale,
            )
        }
    }
}
