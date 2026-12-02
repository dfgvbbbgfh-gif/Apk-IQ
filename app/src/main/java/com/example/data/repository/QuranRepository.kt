package com.example.data.repository

import com.example.data.local.AthanDao
import com.example.data.local.SurahCacheEntity
import com.example.data.remote.AlQuranApi
import com.example.domain.QuranCatalog
import com.example.model.AyahItem

class QuranRepository(
    private val dao: AthanDao,
    private val alQuranApi: AlQuranApi
) {
    sealed interface SurahResult {
        data class Loaded(val ayahs: List<AyahItem>, val fromOfflineCache: Boolean) : SurahResult
        data class NeedsInternet(val message: String) : SurahResult
    }

    suspend fun getSurahAyahs(surahNumber: Int): SurahResult {
        // 1. Check Room cache
        val cached = dao.getCachedSurah(surahNumber)
        if (cached != null) {
            val parsed = deserialize(cached.serializedAyahs)
            if (parsed.isNotEmpty()) {
                return SurahResult.Loaded(parsed, fromOfflineCache = true)
            }
        }

        // 2. Check bundled offline Surahs
        val bundled = QuranCatalog.offlineBundledAyahs[surahNumber]
        if (!bundled.isNullOrEmpty()) {
            return SurahResult.Loaded(bundled, fromOfflineCache = true)
        }

        // 3. Fetch from AlQuran Cloud API and cache in Room
        return try {
            val resp = alQuranApi.getSurahUthmani(surahNumber)
            val dtos = resp.data?.ayahs.orEmpty()
            if (dtos.isEmpty()) {
                SurahResult.NeedsInternet("تعذر تحميل السورة، يرجى التحقق من اتصال الإنترنت.")
            } else {
                val ayahs = dtos.map { AyahItem(it.numberInSurah, it.text) }
                dao.upsertSurah(
                    SurahCacheEntity(
                        surahNumber = surahNumber,
                        serializedAyahs = serialize(ayahs),
                        cachedAtMillis = System.currentTimeMillis()
                    )
                )
                SurahResult.Loaded(ayahs, fromOfflineCache = false)
            }
        } catch (_: Exception) {
            SurahResult.NeedsInternet("هذه السورة تتطلب اتصالاً بالإنترنت لتحميلها وحفظها للقراءة دون إنترنت لاحقاً.")
        }
    }

    private fun serialize(ayahs: List<AyahItem>): String =
        ayahs.joinToString("\n") { "${it.numberInSurah}\t${it.text.replace("\n", " ")}" }

    private fun deserialize(raw: String): List<AyahItem> =
        raw.lines().mapNotNull { line ->
            val tab = line.indexOf('\t')
            if (tab <= 0) null
            else {
                val num = line.substring(0, tab).toIntOrNull() ?: return@mapNotNull null
                val txt = line.substring(tab + 1)
                AyahItem(num, txt)
            }
        }
}
