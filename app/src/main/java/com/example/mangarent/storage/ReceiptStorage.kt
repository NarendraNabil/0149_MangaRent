package com.example.mangarent.storage

import android.content.Context
import com.example.mangarent.model.Rental
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class SavedReceipt(
    val fileName: String,
    val content: String
)

// Helper penyimpanan file lokal (internal storage) untuk struk penyewaan (.txt)
object ReceiptStorage {

    private const val RECEIPT_DIR = "struk_mangarent"

    private fun getReceiptDir(context: Context): File {
        val dir = File(context.filesDir, RECEIPT_DIR)
        if (!dir.exists()) {
            dir.mkdirs()
        }
        return dir
    }

    // Hitung tanggal batas kembali (tanggal_sewa + durasi_hari) aman untuk API 24+
    fun calculateDueDate(tanggalSewa: String, durasiHari: Int): String {
        val datePart = tanggalSewa.take(10)
        return try {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val parsed = sdf.parse(datePart) ?: return "-"
            val calendar = Calendar.getInstance()
            calendar.time = parsed
            calendar.add(Calendar.DAY_OF_MONTH, durasiHari)
            sdf.format(calendar.time)
        } catch (_: Exception) {
            "-"
        }
    }

    fun saveReceipt(context: Context, rental: Rental, borrowerName: String): String {
        val dir = getReceiptDir(context)
        val fileName = "struk_sewa_${rental.id}.txt"
        val formattedTotal = String.format(Locale.US, "%,d", rental.totalHarga.toLong()).replace(',', '.')
        val dueDate = calculateDueDate(rental.tanggalSewa, rental.durasiHari)

        val content = buildString {
            appendLine("================================")
            appendLine("           MANGARENT")
            appendLine("     Struk Penyewaan Komik")
            appendLine("================================")
            appendLine("ID Transaksi : #${rental.id}")
            appendLine("Peminjam     : $borrowerName")
            appendLine("Judul Manga  : ${rental.judulManga ?: "-"}")
            appendLine("Volume       : Volume ${rental.nomorVolume ?: "-"}")
            appendLine("Tanggal Sewa : ${rental.tanggalSewa.take(10)}")
            appendLine("Durasi Sewa  : ${rental.durasiHari} hari")
            appendLine("Batas Kembali: $dueDate")
            appendLine("Total Biaya  : Rp $formattedTotal")
            appendLine("Status       : ${rental.status}")
            appendLine("================================")
            appendLine("Terima kasih telah menyewa di")
            appendLine("MangaRent!")
        }

        File(dir, fileName).writeText(content)
        return fileName
    }

    fun loadAllReceipts(context: Context): List<SavedReceipt> {
        val dir = getReceiptDir(context)
        val files = dir.listFiles { file -> file.isFile && file.name.endsWith(".txt") }
            ?: return emptyList()

        return files
            .sortedByDescending { it.lastModified() }
            .map { file ->
                SavedReceipt(
                    fileName = file.name,
                    content = file.readText()
                )
            }
    }

    fun deleteReceipt(context: Context, fileName: String): Boolean {
        val file = File(getReceiptDir(context), fileName)
        return if (file.exists()) file.delete() else false
    }
}
