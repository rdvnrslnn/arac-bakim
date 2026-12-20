package com.rdvnrslnn.aracbakim.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.zip.ZipEntry
import java.util.zip.ZipInputStream
import java.util.zip.ZipOutputStream

/** Geri yükleme öncesi yedek dosyasından okunan bilgi. */
data class BackupInfo(val vehicleCount: Int, val maintenanceCount: Int, val fuelCount: Int, val photoCount: Int)

/** Yedek dosyası okunamadığında kullanıcıya gösterilecek mesajla fırlatılır. */
class BackupException(message: String) : Exception(message)

/**
 * Yedekleme: veritabanı dosyası ve fiş fotoğrafları tek bir .zip dosyasına konur,
 * kullanıcının seçtiği yere (Drive, İndirilenler, ...) kaydedilir.
 * Geri yüklerken dosya önce kontrol edilir, sonra mevcut verilerin yerine konur.
 * Eski sürümden alınmış yedekler, uygulama açılırken Room tarafından otomatik güncellenir.
 */
class BackupManager(
    private val context: Context,
    private val photos: ReceiptPhotos,
    private val database: () -> AppDatabase,
) {
    private val dbFile: File get() = context.getDatabasePath(AppDatabase.NAME)
    private val pendingDir: File get() = File(context.cacheDir, "geri_yukle")
    private val pendingDb: File get() = File(pendingDir, DB_ENTRY)
    private val pendingPhotos: File get() = File(pendingDir, ReceiptPhotos.DIR)

    /** Tüm verileri [uri] adresine .zip olarak yazar. */
    suspend fun export(uri: Uri) = withContext(Dispatchers.IO) {
        // Bekleyen yazmaları ana dosyaya aktar ki kopya eksiksiz olsun.
        database().openHelper.writableDatabase.query("PRAGMA wal_checkpoint(FULL)").use { it.moveToFirst() }
        val out = context.contentResolver.openOutputStream(uri, "wt") ?: throw IOException("Dosya açılamadı")
        ZipOutputStream(out.buffered()).use { zip ->
            zip.putNextEntry(ZipEntry(DB_ENTRY))
            dbFile.inputStream().use { it.copyTo(zip) }
            zip.closeEntry()
            photos.dir.listFiles()?.forEach { photo ->
                zip.putNextEntry(ZipEntry("${ReceiptPhotos.DIR}/${photo.name}"))
                photo.inputStream().use { it.copyTo(zip) }
                zip.closeEntry()
            }
        }
    }

    /** [uri] dosyasını geçici bir klasöre açar ve geçerli bir yedek mi diye bakar. */
    suspend fun prepareRestore(uri: Uri): BackupInfo = withContext(Dispatchers.IO) {
        pendingDir.deleteRecursively()
        pendingPhotos.mkdirs()
        try {
            val input = context.contentResolver.openInputStream(uri) ?: throw BackupException("Dosya açılamadı.")
            unzip(input.buffered())
            if (!pendingDb.exists()) throw BackupException(NOT_A_BACKUP)
            inspect(pendingDb).copy(photoCount = pendingPhotos.listFiles()?.size ?: 0)
        } catch (e: BackupException) {
            pendingDir.deleteRecursively()
            throw e
        } catch (e: Exception) {
            pendingDir.deleteRecursively()
            throw BackupException(NOT_A_BACKUP)
        }
    }

    private fun unzip(input: java.io.InputStream) {
        ZipInputStream(input).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                val name = entry.name
                val target = when {
                    entry.isDirectory -> null
                    name == DB_ENTRY -> pendingDb
                    // Sadece "fisler/xxx.jpg" biçimindeki düz dosya adları kabul edilir.
                    name.startsWith("${ReceiptPhotos.DIR}/") && name.count { it == '/' } == 1 &&
                        PHOTO_NAME.matches(name.substringAfter('/')) -> File(pendingPhotos, name.substringAfter('/'))
                    else -> null
                }
                if (target != null) target.outputStream().use { zip.copyTo(it) }
                zip.closeEntry()
            }
        }
    }

    /**
     * [prepareRestore] ile hazırlanan yedeği mevcut verilerin yerine koyar.
     * Sonrasında uygulama yeniden başlatılmalıdır.
     */
    suspend fun commitRestore() = withContext(Dispatchers.IO) {
        if (!pendingDb.exists()) throw BackupException("Geri yüklenecek dosya bulunamadı.")
        database().close()
        listOf("", "-wal", "-shm", "-journal").forEach { File(dbFile.path + it).delete() }
        pendingDb.copyTo(dbFile, overwrite = true)
        photos.dir.listFiles()?.forEach { it.delete() }
        pendingPhotos.listFiles()?.forEach { it.copyTo(File(photos.dir, it.name), overwrite = true) }
        pendingDir.deleteRecursively()
    }

    fun cancelRestore() {
        pendingDir.deleteRecursively()
    }

    companion object {
        const val DB_ENTRY = "arac_bakim.db"
        private const val NOT_A_BACKUP = "Bu dosya bir Araç Bakım yedeği değil."
        private val PHOTO_NAME = Regex("[A-Za-z0-9_.-]+")
        private val SQLITE_HEADER = "SQLite format 3\u0000".toByteArray(Charsets.US_ASCII)

        /** Veritabanı dosyasının bu uygulamaya ait olup olmadığını kontrol eder ve içeriğini sayar. */
        fun inspect(file: File): BackupInfo {
            val header = ByteArray(SQLITE_HEADER.size)
            val read = file.inputStream().use { it.read(header) }
            if (read != header.size || !header.contentEquals(SQLITE_HEADER)) throw BackupException(NOT_A_BACKUP)
            val db = try {
                SQLiteDatabase.openDatabase(file.path, null, SQLiteDatabase.OPEN_READONLY)
            } catch (e: Exception) {
                throw BackupException("Yedek dosyası bozuk ya da okunamıyor.")
            }
            db.use {
                if (it.version > AppDatabase.VERSION) {
                    throw BackupException("Bu yedek uygulamanın daha yeni bir sürümüyle alınmış. Önce uygulamayı güncelle.")
                }
                if (it.version < 1 || !it.hasTable("vehicles")) throw BackupException(NOT_A_BACKUP)
                return BackupInfo(
                    vehicleCount = it.count("vehicles"),
                    maintenanceCount = it.count("maintenance_records"),
                    fuelCount = it.count("fuel_records"),
                    photoCount = 0,
                )
            }
        }

        private fun SQLiteDatabase.hasTable(name: String): Boolean =
            rawQuery("SELECT 1 FROM sqlite_master WHERE type='table' AND name=?", arrayOf(name)).use { it.moveToFirst() }

        private fun SQLiteDatabase.count(table: String): Int =
            if (!hasTable(table)) 0 else rawQuery("SELECT COUNT(*) FROM $table", null).use { c -> if (c.moveToFirst()) c.getInt(0) else 0 }
    }
}
