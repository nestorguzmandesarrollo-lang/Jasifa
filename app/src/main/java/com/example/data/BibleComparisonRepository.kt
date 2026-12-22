package com.example.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.withContext

/**
 * Repositorio unificado para Comparar Versiculo.
 * Comparte exactamente la misma base de datos SQLite y StateFlow en memoria que la pestaña "Biblia"
 * (`bibleJsonRepository.indexedVersions`) y sincroniza automáticamente capítulos faltantes cuando hay red.
 */
class BibleComparisonRepository(
    private val bibleJsonRepository: BibleJsonRepository,
    private val remoteChapterProvider: BibleRemoteChapterProvider = BibleRemoteChapterProvider()
) {
    val indexedVersions: StateFlow<Map<String, BibleBookTextMap>> = bibleJsonRepository.indexedVersions

    suspend fun ensureLoaded(versions: List<BibleVersionOption>) = withContext(Dispatchers.IO) {
        bibleJsonRepository.initializeUnifiedIndex(versions)
    }

    fun supportsRemoteSync(versionCode: String): Boolean {
        return remoteChapterProvider.supportsRemoteSync(versionCode)
    }

    suspend fun syncMissingChapter(
        version: BibleVersionOption,
        book: String,
        chapter: Int
    ): Boolean = withContext(Dispatchers.IO) {
        bibleJsonRepository.syncChapterFromRemote(
            version = version,
            book = book,
            chapter = chapter,
            provider = remoteChapterProvider
        )
    }

    fun registerFallbackRvr1909(fullMap: BibleBookTextMap) {
        bibleJsonRepository.registerExternalVersionMap(BibleJsonRepository.FALLBACK_CODE, fullMap)
    }

    fun registerVersionMap(code: String, textMap: BibleBookTextMap) {
        bibleJsonRepository.registerExternalVersionMap(code, textMap)
    }

    fun removeVersion(code: String) {
        // La eliminación real ya se gestiona en bibleJsonRepository.deleteCustomVersion
    }

    fun lookupVerse(
        indexedMaps: Map<String, BibleBookTextMap>,
        versionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): String? {
        return bibleJsonRepository.lookupVerse(
            indexedMaps = indexedMaps,
            versionCode = versionCode,
            book = book,
            chapter = chapter,
            verse = verse
        )
    }

    fun chapterVerseCount(
        indexedMaps: Map<String, BibleBookTextMap>,
        book: String,
        chapter: Int
    ): Int {
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        val canonicalCount = BibleCatalog.verseCount(canonicalBook, chapter)
        val loadedMax = indexedMaps.values.maxOfOrNull { bookMap ->
            (bookMap[canonicalBook]?.get(chapter) ?: bookMap[book]?.get(chapter))
                ?.keys
                ?.maxOrNull()
                ?: 0
        } ?: 0
        return maxOf(canonicalCount, loadedMax, 1)
    }
}
