package com.example.data.local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalLogFile(
    val fileName: String,
    val content: String,
    val lastModifiedMillis: Long,
    val sizeBytes: Long
) {
    val formattedDate: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.forLanguageTag("id-ID"))
            .format(Date(lastModifiedMillis))
}

class LocalFileStorageManager(private val context: Context) {

    private val exportDir: File
        get() = File(context.filesDir, "brew_exports").apply {
            if (!exists()) mkdirs()
        }

    suspend fun exportTextFile(fileName: String, content: String): Result<LocalLogFile> =
        withContext(Dispatchers.IO) {
            runCatching {
                val safeName = fileName
                    .trim()
                    .replace(Regex("[^a-zA-Z0-9._-]"), "_")
                    .let { if (it.endsWith(".txt")) it else "$it.txt" }
                val target = File(exportDir, safeName)
                target.writeText(content, Charsets.UTF_8)
                LocalLogFile(
                    fileName = target.name,
                    content = content,
                    lastModifiedMillis = target.lastModified(),
                    sizeBytes = target.length()
                )
            }
        }

    suspend fun listFiles(query: String = ""): List<LocalLogFile> =
        withContext(Dispatchers.IO) {
            val files = exportDir.listFiles { f -> f.isFile && f.name.endsWith(".txt") }
                ?.sortedByDescending { it.lastModified() }
                .orEmpty()

            val q = query.trim().lowercase()
            files.mapNotNull { file ->
                val content = runCatching { file.readText(Charsets.UTF_8) }.getOrDefault("")
                if (q.isEmpty() ||
                    file.name.lowercase().contains(q) ||
                    content.lowercase().contains(q)
                ) {
                    LocalLogFile(
                        fileName = file.name,
                        content = content,
                        lastModifiedMillis = file.lastModified(),
                        sizeBytes = file.length()
                    )
                } else {
                    null
                }
            }
        }

    suspend fun readFile(fileName: String): Result<LocalLogFile> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(exportDir, fileName)
                require(file.exists()) { "Berkas tidak ditemukan." }
                LocalLogFile(
                    fileName = file.name,
                    content = file.readText(Charsets.UTF_8),
                    lastModifiedMillis = file.lastModified(),
                    sizeBytes = file.length()
                )
            }
        }

    suspend fun updateFile(fileName: String, newContent: String): Result<LocalLogFile> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(exportDir, fileName)
                require(file.exists()) { "Berkas tidak ditemukan." }
                file.writeText(newContent, Charsets.UTF_8)
                LocalLogFile(
                    fileName = file.name,
                    content = newContent,
                    lastModifiedMillis = file.lastModified(),
                    sizeBytes = file.length()
                )
            }
        }

    suspend fun deleteFile(fileName: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val file = File(exportDir, fileName)
                if (file.exists() && !file.delete()) {
                    error("Gagal menghapus berkas lokal.")
                }
            }
        }
}
