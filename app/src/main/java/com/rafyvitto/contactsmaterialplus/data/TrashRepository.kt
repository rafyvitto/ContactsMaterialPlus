package com.rafyvitto.contactsmaterialplus.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID
import java.util.concurrent.TimeUnit

/**
 * Trash: deleted contacts are kept as vCards in app storage for 30 days, so they can be restored
 * like in Google Contacts. Each entry is `<id>.vcf` plus `<id>.meta` (name, time, summary).
 */
class TrashRepository(context: Context) {

    private val dir = File(context.filesDir, "trash").apply { mkdirs() }
    private val _items = MutableStateFlow<List<TrashedContact>>(emptyList())
    val items: StateFlow<List<TrashedContact>> = _items

    suspend fun refresh() = withContext(Dispatchers.IO) {
        purgeExpired()
        _items.value = dir.listFiles { f -> f.extension == "meta" }.orEmpty()
            .mapNotNull { f ->
                val lines = runCatching { f.readLines() }.getOrNull() ?: return@mapNotNull null
                TrashedContact(
                    id = f.nameWithoutExtension,
                    name = lines.getOrNull(0).orEmpty().ifBlank { "(No name)" },
                    deletedAt = lines.getOrNull(1)?.toLongOrNull() ?: f.lastModified(),
                    summary = lines.getOrNull(2)?.takeIf { it.isNotBlank() },
                )
            }
            .sortedByDescending { it.deletedAt }
    }

    suspend fun add(name: String, summary: String?, vcard: String) = withContext(Dispatchers.IO) {
        val id = UUID.randomUUID().toString()
        File(dir, "$id.vcf").writeText(vcard)
        File(dir, "$id.meta").writeText(listOf(name.replace('\n', ' '), System.currentTimeMillis().toString(), summary.orEmpty().replace('\n', ' ')).joinToString("\n"))
    }

    suspend fun vCard(id: String): String? = withContext(Dispatchers.IO) { runCatching { File(dir, "$id.vcf").readText() }.getOrNull() }

    suspend fun remove(ids: Collection<String>) = withContext(Dispatchers.IO) {
        ids.forEach { id ->
            File(dir, "$id.vcf").delete()
            File(dir, "$id.meta").delete()
        }
        refresh()
    }

    private fun purgeExpired() {
        val cutoff = System.currentTimeMillis() - TimeUnit.DAYS.toMillis(RETENTION_DAYS)
        dir.listFiles { f -> f.extension == "meta" }.orEmpty().forEach { meta ->
            val deletedAt = runCatching { meta.readLines().getOrNull(1)?.toLong() }.getOrNull() ?: meta.lastModified()
            if (deletedAt < cutoff) {
                meta.delete()
                File(dir, meta.nameWithoutExtension + ".vcf").delete()
            }
        }
    }

    companion object {
        const val RETENTION_DAYS = 30L
    }
}
