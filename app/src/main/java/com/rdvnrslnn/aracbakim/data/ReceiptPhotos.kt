package com.rdvnrslnn.aracbakim.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Bakım kayıtlarının fiş/fatura fotoğrafları. Fotoğraflar küçültülüp uygulamanın kendi klasörüne
 * (files/fisler) JPEG olarak kaydedilir; veritabanında sadece dosya adı tutulur.
 */
class ReceiptPhotos(private val context: Context) {
    val dir: File get() = File(context.filesDir, DIR).apply { mkdirs() }

    fun file(name: String): File = File(dir, name)

    /** Kameranın fotoğrafı yazacağı geçici dosyanın adresi. */
    fun newCameraUri(): Uri {
        val folder = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(folder, "cekim.jpg").apply { delete() }
        return FileProvider.getUriForFile(context, "${context.packageName}.files", file)
    }

    /** Seçilen ya da çekilen fotoğrafı küçültüp kaydeder ve dosya adını döner. */
    suspend fun import(uri: Uri): String = withContext(Dispatchers.IO) {
        val bitmap = decode(uri, MAX_SIDE)
        val name = "fis_${UUID.randomUUID().toString().take(12)}.jpg"
        file(name).outputStream().use { bitmap.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        bitmap.recycle()
        File(context.cacheDir, "camera/cekim.jpg").delete()
        name
    }

    /** Ekranda göstermek için küçültülmüş hali. */
    suspend fun load(name: String, maxSide: Int): Bitmap? = withContext(Dispatchers.IO) {
        val f = file(name)
        if (!f.exists()) return@withContext null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(f.path, bounds)
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxSide) }
        BitmapFactory.decodeFile(f.path, opts)
    }

    /** Hiçbir kayıtta kullanılmayan, en az bir günlük fotoğrafları siler (ör. araç silinince kalanlar). */
    suspend fun deleteUnused(used: Set<String>) = withContext(Dispatchers.IO) {
        val dayAgo = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        dir.listFiles()?.filter { it.name !in used && it.lastModified() < dayAgo }?.forEach { it.delete() }
    }

    fun delete(name: String?) {
        if (name != null) file(name).delete()
    }

    private fun decode(uri: Uri, maxSide: Int): Bitmap {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder fotoğrafı doğru yöne de çevirir.
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            return ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val w = info.size.width
                val h = info.size.height
                val scale = maxSide.toFloat() / maxOf(w, h)
                if (scale < 1f) decoder.setTargetSize((w * scale).toInt(), (h * scale).toInt())
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
            }
        }
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize(bounds.outWidth, bounds.outHeight, maxSide) }
        return context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: error("Fotoğraf okunamadı")
    }

    companion object {
        const val DIR = "fisler"
        private const val MAX_SIDE = 1600

        fun sampleSize(width: Int, height: Int, maxSide: Int): Int {
            var size = 1
            while (maxOf(width, height) / (size * 2) >= maxSide) size *= 2
            return size
        }
    }
}
