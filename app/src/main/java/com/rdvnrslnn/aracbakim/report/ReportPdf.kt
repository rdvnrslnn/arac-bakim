package com.rdvnrslnn.aracbakim.report

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.rdvnrslnn.aracbakim.data.PartState
import com.rdvnrslnn.aracbakim.ui.common.formatDate
import com.rdvnrslnn.aracbakim.ui.common.formatKm
import com.rdvnrslnn.aracbakim.ui.common.formatMoney
import com.rdvnrslnn.aracbakim.ui.maintenance.remainingText
import java.io.OutputStream

/**
 * Bakım raporunu A4 PDF olarak çizer (Android'in kendi PdfDocument'i; ek kütüphane yok).
 * Tablolar sayfaya sığmazsa yeni sayfaya geçilir ve tablo başlığı tekrar çizilir.
 */
object ReportPdf {
    private const val PAGE_W = 595
    private const val PAGE_H = 842
    private const val MARGIN = 40f
    private const val FOOTER_H = 30f

    private val PURPLE = Color.rgb(0x6D, 0x28, 0xD9)
    private val NAVY = Color.rgb(0x2A, 0x11, 0x60)
    private val GREY = Color.rgb(0x6B, 0x72, 0x80)
    private val LINE = Color.rgb(0xE5, 0xE7, 0xEB)
    private val STRIPE = Color.rgb(0xF6, 0xF2, 0xFC)

    fun write(data: ReportData, out: OutputStream) {
        val doc = PdfDocument()
        try {
            draw(data, object : PageSink {
                private var page: PdfDocument.Page? = null
                override fun start(number: Int): Canvas {
                    val p = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_W, PAGE_H, number).create())
                    page = p
                    return p.canvas
                }
                override fun finish() {
                    page?.let(doc::finishPage)
                    page = null
                }
            })
            doc.writeTo(out)
        } finally {
            doc.close()
        }
    }

    /** Sayfaları verilen yere çizer; testte PDF yerine resme çizebilmek için ayrı. Sayfa sayısını döner. */
    internal fun draw(data: ReportData, sink: PageSink): Int {
        val writer = Writer(sink)
        writer.header(data)
        writer.summary(data)
        writer.partsTable(data)
        writer.recordsTable(data)
        writer.finish()
        return writer.pageCount
    }

    /** Bir sayfa başlatır (çizilecek tuvali döner) ve bitirir. */
    internal interface PageSink {
        fun start(number: Int): Canvas
        fun finish()
    }

    const val WIDTH = PAGE_W
    const val HEIGHT = PAGE_H

    private class Column(val title: String, val weight: Float, val alignRight: Boolean = false)

    private class Writer(private val sink: PageSink) {
        private var pageNo = 0
        private lateinit var canvas: Canvas
        val pageCount: Int get() = pageNo
        private var y = 0f
        private val width = PAGE_W - 2 * MARGIN
        private val bottom = PAGE_H - MARGIN - FOOTER_H

        private val body = paint(10f)
        private val bold = paint(10f, bold = true)
        private val small = paint(8.5f, color = GREY)
        private val h2 = paint(13f, bold = true, color = NAVY)

        init {
            newPage()
        }

        private fun paint(size: Float, bold: Boolean = false, color: Int = Color.rgb(0x11, 0x18, 0x27)) =
            Paint(Paint.ANTI_ALIAS_FLAG).apply {
                textSize = size
                this.color = color
                typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
            }

        private fun newPage() {
            if (pageNo > 0) endPage()
            pageNo++
            canvas = sink.start(pageNo)
            y = MARGIN
        }

        private fun endPage() {
            val footer = "Araç Bakım uygulamasıyla oluşturuldu. Kayıtlar araç sahibi tarafından girilmiştir."
            canvas.drawLine(MARGIN, PAGE_H - MARGIN - 14f, PAGE_W - MARGIN, PAGE_H - MARGIN - 14f, linePaint())
            canvas.drawText(footer, MARGIN, PAGE_H - MARGIN, small)
            val num = "Sayfa $pageNo"
            canvas.drawText(num, PAGE_W - MARGIN - small.measureText(num), PAGE_H - MARGIN, small)
            sink.finish()
        }

        fun finish() = endPage()

        private fun linePaint() = Paint().apply { color = LINE; strokeWidth = 0.8f }

        private fun ensure(height: Float): Boolean {
            if (y + height <= bottom) return false
            newPage()
            return true
        }

        fun header(data: ReportData) {
            val band = 70f
            val bg = Paint().apply { color = PURPLE }
            canvas.drawRoundRect(MARGIN, y, PAGE_W - MARGIN, y + band, 10f, 10f, bg)
            canvas.drawText("Bakım Geçmişi Raporu", MARGIN + 18f, y + 30f, paint(18f, bold = true, color = Color.WHITE))
            canvas.drawText(data.vehicle.displayName, MARGIN + 18f, y + 52f, paint(12f, color = Color.argb(230, 255, 255, 255)))
            y += band + 16f

            // Araç bilgileri: iki sütun
            val info = data.vehicleInfo()
            val colW = width / 2
            info.chunked(2).forEach { row ->
                row.forEachIndexed { i, (label, value) ->
                    val x = MARGIN + i * colW
                    canvas.drawText(label, x, y + 10f, small)
                    canvas.drawText(value, x, y + 24f, bold)
                }
                y += 34f
            }
            y += 4f
        }

        fun summary(data: ReportData) {
            val lines = buildList {
                add("${data.records.size} bakım kaydı" + (data.firstRecordDate?.let { " (ilk kayıt ${formatDate(it.toEpochDay())})" } ?: ""))
                add("Toplam bakım gideri: ${formatMoney(data.maintenanceTotal)}")
                if (data.fuelTotal > 0) add("Toplam yakıt gideri: ${formatMoney(data.fuelTotal)}")
                data.kmCost?.perKm?.let { add("Km başına maliyet (yakıt + bakım): ${formatMoney(it)}") }
            }
            val boxH = 14f + lines.size * 15f
            val bg = Paint().apply { color = STRIPE }
            canvas.drawRoundRect(MARGIN, y, PAGE_W - MARGIN, y + boxH, 8f, 8f, bg)
            lines.forEachIndexed { i, s -> canvas.drawText(s, MARGIN + 12f, y + 18f + i * 15f, body) }
            y += boxH + 18f
        }

        fun partsTable(data: ReportData) {
            if (data.parts.isEmpty()) return
            section("Parça durumu")
            val cols = listOf(
                Column("Parça", 1.3f),
                Column("Son değişim", 1.4f),
                Column("Değişim aralığı", 1.5f),
                Column("Durum", 1.6f),
            )
            table(cols, data.parts.map { s ->
                listOf(
                    s.part.name,
                    s.lastChange?.let { "${formatDate(it.dateEpochDay)} · ${formatKm(it.km)}" } ?: "—",
                    ReportData.intervalText(s.part),
                    s.remainingText() + if (s.state == PartState.LATE) " (gecikti)" else "",
                )
            })
            y += 14f
        }

        fun recordsTable(data: ReportData) {
            section("Bakım kayıtları")
            if (data.records.isEmpty()) {
                canvas.drawText("Henüz bakım kaydı girilmemiş.", MARGIN, y + 12f, body)
                y += 24f
                return
            }
            val cols = listOf(
                Column("Tarih", 0.9f),
                Column("Km", 0.9f),
                Column("Yapılanlar", 2.6f),
                Column("Servis", 1.2f),
                Column("Tutar", 1.0f, alignRight = true),
            )
            table(cols, data.records.map { r ->
                listOf(
                    formatDate(r.dateEpochDay),
                    formatKm(r.km),
                    data.workText(r),
                    r.serviceName?.takeIf { it.isNotBlank() } ?: "—",
                    r.cost?.let(::formatMoney) ?: "—",
                )
            })
        }

        private fun section(title: String) {
            ensure(60f)
            canvas.drawText(title, MARGIN, y + 13f, h2)
            y += 24f
        }

        private fun table(cols: List<Column>, rows: List<List<String>>) {
            val total = cols.sumOf { it.weight.toDouble() }.toFloat()
            val widths = cols.map { it.weight / total * width }
            val pad = 6f
            val lineH = 13f

            fun drawHeader() {
                val h = 20f
                canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + h, Paint().apply { color = NAVY })
                val p = paint(9f, bold = true, color = Color.WHITE)
                var x = MARGIN
                cols.forEachIndexed { i, c ->
                    val tx = if (c.alignRight) x + widths[i] - pad - p.measureText(c.title) else x + pad
                    canvas.drawText(c.title, tx, y + 13.5f, p)
                    x += widths[i]
                }
                y += h
            }

            drawHeader()
            rows.forEachIndexed { index, row ->
                val wrapped = row.mapIndexed { i, text -> wrap(text, body, widths[i] - 2 * pad) }
                val h = wrapped.maxOf { it.size } * lineH + 8f
                if (ensure(h)) drawHeader()
                if (index % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_W - MARGIN, y + h, Paint().apply { color = STRIPE })
                }
                var x = MARGIN
                wrapped.forEachIndexed { i, lines ->
                    lines.forEachIndexed { li, line ->
                        val tx = if (cols[i].alignRight) x + widths[i] - pad - body.measureText(line) else x + pad
                        canvas.drawText(line, tx, y + 4f + (li + 1) * lineH - 3f, body)
                    }
                    x += widths[i]
                }
                y += h
                canvas.drawLine(MARGIN, y, PAGE_W - MARGIN, y, linePaint())
            }
        }
    }

    /** Metni verilen genişliğe sığacak satırlara böler; tek kelime sığmazsa harf harf böler. */
    internal fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        var current = ""
        for (word in text.split(' ').filter { it.isNotEmpty() }) {
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = candidate
                continue
            }
            if (current.isNotEmpty()) lines += current
            current = word
            while (paint.measureText(current) > maxWidth && current.length > 1) {
                var cut = current.length - 1
                while (cut > 1 && paint.measureText(current, 0, cut) > maxWidth) cut--
                lines += current.substring(0, cut)
                current = current.substring(cut)
            }
        }
        if (current.isNotEmpty() || lines.isEmpty()) lines += current
        return lines
    }
}
