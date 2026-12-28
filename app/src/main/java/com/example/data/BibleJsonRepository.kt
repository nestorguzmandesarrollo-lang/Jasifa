package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

typealias BibleBookTextMap = Map<String, Map<Int, Map<Int, String>>>

data class PrecomputedVerseEntry(
    val book: String,
    val testament: Testament,
    val chapter: Int,
    val verse: Int,
    val text: String,
    val normalizedText: String,
    val paddedPlainWords: String,
    val normalizedRef: String,
    val strongCodes: List<String>,
    val sortKey: Int
)

private class VersionSearchSnapshot(
    val sourceMap: BibleBookTextMap,
    val entries: List<PrecomputedVerseEntry>
)

data class BibleJsonPreview(
    val suggestedCode: String,
    val suggestedName: String,
    val suggestedDescription: String,
    val bookCount: Int,
    val verseCount: Int,
    val rawJson: String
)

class BibleJsonRepository(
    private val context: Context
) {
    private val localDb = BibleLocalDatabase(context)
    private val indexMutex = Mutex()
    private val cache = ConcurrentHashMap<String, BibleBookTextMap>()
    private val searchIndexCache = ConcurrentHashMap<String, VersionSearchSnapshot>()
    private val _indexedVersions = MutableStateFlow<Map<String, BibleBookTextMap>>(emptyMap())
    val indexedVersions: StateFlow<Map<String, BibleBookTextMap>> = _indexedVersions.asStateFlow()

    private val bibliaDir: File by lazy {
        File(context.filesDir, "biblia").apply { mkdirs() }
    }

    private val fallbackFile: File by lazy {
        File(bibliaDir, FALLBACK_FILE_NAME)
    }

    private val prefs by lazy {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun hasFallbackDownloaded(): Boolean =
        fallbackFile.exists() && fallbackFile.length() > 10_000L

    fun getBibleFontSizeSp(defaultSize: Int = DEFAULT_BIBLE_FONT_SIZE_SP): Int {
        val stored = prefs.getInt(KEY_BIBLE_FONT_SIZE_SP, defaultSize)
        return stored.coerceIn(MIN_BIBLE_FONT_SIZE_SP, MAX_BIBLE_FONT_SIZE_SP)
    }

    fun setBibleFontSizeSp(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(MIN_BIBLE_FONT_SIZE_SP, MAX_BIBLE_FONT_SIZE_SP)
        prefs.edit().putInt(KEY_BIBLE_FONT_SIZE_SP, clamped).apply()
    }

    /**
     * Indexa automáticamente en SQLite en el primer arranque todas las traducciones
     * empaquetadas (incluyendo RVR1909 completo con 66 libros / 31.102 versículos) y
     * cualquier archivo JSON local del usuario, unificando la fuente de datos para
     * "Biblia", "Comparar Versiculo" y vistas previas.
     */
    suspend fun initializeUnifiedIndex(versions: List<BibleVersionOption>) = withContext(Dispatchers.IO) {
        indexMutex.withLock {
            val seededCounts = localDb.getSeededVerseCounts()
            var anySeeded = false

            if ((seededCounts[FALLBACK_CODE] ?: 0) < 30_000) {
                val rvrOption = BibleVersionOption(
                    code = FALLBACK_CODE,
                    name = "Reina-Valera 1909",
                    description = "Texto bíblico completo offline.",
                    assetFileName = FALLBACK_FILE_NAME
                )
                val parsedRvr = readAndParseOption(rvrOption)
                if (parsedRvr.isNotEmpty()) {
                    localDb.replaceVersionBooks(FALLBACK_CODE, rvrOption.name, parsedRvr)
                    anySeeded = true
                }
            }

            val savedAssetSeedVersion = prefs.getInt(KEY_ASSET_SEED_VERSION, 1)
            val needsAssetRefresh = savedAssetSeedVersion < CURRENT_ASSET_SEED_VERSION

            versions.forEach { option ->
                val currentCount = seededCounts[option.code] ?: 0
                val threshold = if (option.code == FALLBACK_CODE) 30_000 else 1
                val shouldSeedBundledUpdate = needsAssetRefresh && !option.isCustom && !option.assetFileName.isNullOrBlank()
                if (currentCount < threshold || shouldSeedBundledUpdate) {
                    val parsed = readAndParseOption(option)
                    if (parsed.isNotEmpty()) {
                        if (currentCount < threshold) {
                            localDb.replaceVersionBooks(option.code, option.name, parsed)
                        } else {
                            localDb.mergeVersionBooks(option.code, option.name, parsed)
                        }
                        anySeeded = true
                    }
                }
            }
            if (needsAssetRefresh) {
                prefs.edit().putInt(KEY_ASSET_SEED_VERSION, CURRENT_ASSET_SEED_VERSION).apply()
            }

            if (anySeeded || _indexedVersions.value.isEmpty()) {
                val allFromDb = localDb.loadAllVersions().toMutableMap()
                versions.forEach { option ->
                    if (!allFromDb.containsKey(option.code)) {
                        allFromDb[option.code] = cache[option.code] ?: emptyMap()
                    }
                }
                allFromDb.forEach { (code, map) ->
                    cache[code] = map
                }
                _indexedVersions.value = allFromDb.toMap()
                allFromDb[FALLBACK_CODE]?.takeIf { it.isNotEmpty() }?.let { rvrMap ->
                    getOrBuildSearchIndex(FALLBACK_CODE, rvrMap)
                }
            } else {
                // Asegurar que las claves de versiones solicitadas existan en el mapa unificado
                val missingKeys = versions.map { it.code }.filterNot { _indexedVersions.value.containsKey(it) }
                if (missingKeys.isNotEmpty()) {
                    _indexedVersions.update { current ->
                        val next = current.toMutableMap()
                        missingKeys.forEach { code ->
                            next[code] = cache[code] ?: emptyMap()
                        }
                        next
                    }
                }
            }
        }
    }

    /**
     * Prioridad de respaldo sin depender de red:
     * 1) Caché / SQLite ya indexado
     * 2) context.filesDir/biblia/rvr1909.json
     * 3) app/src/main/assets/biblia/rvr1909.json empaquetado en el APK
     */
    suspend fun loadFallbackRvr1909(): BibleBookTextMap = withContext(Dispatchers.IO) {
        cache[FALLBACK_CODE]?.takeIf { it.size >= 60 }?.let { return@withContext it }

        val fromDb = runCatching { localDb.loadVersionMap(FALLBACK_CODE) }.getOrDefault(emptyMap())
        if (fromDb.size >= 60) {
            publishVersionMap(FALLBACK_CODE, fromDb)
            return@withContext fromDb
        }

        if (hasFallbackDownloaded()) {
            val rawLocal = runCatching { fallbackFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
            val parsedLocal = if (rawLocal.isNotBlank()) {
                runCatching { parseBibleJson(rawLocal).books }.getOrNull().orEmpty()
            } else emptyMap()
            if (parsedLocal.isNotEmpty()) {
                localDb.replaceVersionBooks(FALLBACK_CODE, "Reina-Valera 1909", parsedLocal)
                publishVersionMap(FALLBACK_CODE, parsedLocal)
                return@withContext parsedLocal
            }
        }

        val rawAsset = runCatching {
            context.assets.open("biblia/$FALLBACK_FILE_NAME")
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
        }.getOrElse { e ->
            Log.w(TAG, "No se encontró asset biblia/$FALLBACK_FILE_NAME", e)
            ""
        }

        if (rawAsset.isNotBlank()) {
            val parsedAsset = runCatching { parseBibleJson(rawAsset).books }
                .getOrElse { e ->
                    Log.w(TAG, "Error al parsear asset biblia/$FALLBACK_FILE_NAME", e)
                    emptyMap()
                }
            if (parsedAsset.isNotEmpty()) {
                localDb.replaceVersionBooks(FALLBACK_CODE, "Reina-Valera 1909", parsedAsset)
                publishVersionMap(FALLBACK_CODE, parsedAsset)
                return@withContext parsedAsset
            }
        }

        emptyMap()
    }

    suspend fun downloadFullSpanishBible(
        onProgress: (Float?) -> Unit
    ): Result<BibleBookTextMap> = withContext(Dispatchers.IO) {
        runCatching {
            val existing = loadFallbackRvr1909()
            if (existing.size >= 60) {
                onProgress(1f)
                return@runCatching existing
            }

            onProgress(null)
            val errors = mutableListOf<String>()

            for (sourceUrl in FALLBACK_DOWNLOAD_URLS) {
                val attempt = runCatching {
                    downloadAndSaveCleanJson(sourceUrl, onProgress)
                }
                val books = attempt.getOrNull()
                if (books != null && books.size >= 60) {
                    onProgress(1f)
                    localDb.replaceVersionBooks(FALLBACK_CODE, "Reina-Valera 1909", books)
                    publishVersionMap(FALLBACK_CODE, books)
                    return@runCatching books
                } else {
                    val err = attempt.exceptionOrNull()
                    val detail = err?.let { "${it.javaClass.simpleName}: ${it.message}" } ?: "Error desconocido"
                    errors.add(detail)
                    Log.w(TAG, "Fallo descarga desde $sourceUrl -> $detail")
                }
            }

            error(errors.lastOrNull() ?: "No se pudo descargar el archivo JSON de la Biblia.")
        }
    }

    private fun downloadAndSaveCleanJson(
        sourceUrl: String,
        onProgress: (Float?) -> Unit
    ): BibleBookTextMap {
        val connection = (URL(sourceUrl).openConnection() as HttpURLConnection).apply {
            connectTimeout = 15_000
            readTimeout = 15_000
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "JasifaAndroid/1.0")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }

            val totalBytes = connection.contentLengthLong
            val tempFile = File(bibliaDir, "$FALLBACK_FILE_NAME.tmp")

            connection.inputStream.use { input ->
                FileOutputStream(tempFile).use { output ->
                    val buffer = ByteArray(16 * 1024)
                    var downloaded = 0L
                    while (true) {
                        val read = input.read(buffer)
                        if (read == -1) break
                        output.write(buffer, 0, read)
                        downloaded += read
                        if (totalBytes > 0L) {
                            onProgress((downloaded.toFloat() / totalBytes.toFloat()).coerceIn(0f, 0.99f))
                        }
                    }
                }
            }

            val cleanJson = stripBom(tempFile.readText(Charsets.UTF_8))
            val parsed = parseBibleJson(cleanJson)
            require(parsed.verseCount > 1000 && parsed.books.size >= 60) {
                "JSON incompleto (${parsed.books.size} libros, ${parsed.verseCount} versículos)"
            }

            // Guardamos la copia limpia sin BOM UTF-8 en filesDir/biblia/rvr1909.json
            tempFile.delete()
            fallbackFile.writeText(cleanJson, Charsets.UTF_8)
            return parsed.books
        } finally {
            connection.disconnect()
        }
    }

    suspend fun loadVersion(version: BibleVersionOption): BibleBookTextMap =
        withContext(Dispatchers.IO) {
            cache[version.code]?.takeIf { it.isNotEmpty() }?.let { return@withContext it }

            val fromDb = runCatching { localDb.loadVersionMap(version.code) }.getOrDefault(emptyMap())
            if (fromDb.isNotEmpty()) {
                publishVersionMap(version.code, fromDb)
                return@withContext fromDb
            }

            val parsed = readAndParseOption(version)
            if (parsed.isNotEmpty()) {
                localDb.replaceVersionBooks(version.code, version.name, parsed)
            }
            publishVersionMap(version.code, parsed)
            parsed
        }

    suspend fun syncChapterFromRemote(
        version: BibleVersionOption,
        book: String,
        chapter: Int,
        provider: BibleRemoteChapterProvider
    ): Boolean = withContext(Dispatchers.IO) {
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: return@withContext false
        val bookNumber = BibleCatalog.bookNumber(canonicalBook) ?: return@withContext false
        if (chapter <= 0) return@withContext false

        val existingChapter = _indexedVersions.value[version.code]?.get(canonicalBook)?.get(chapter)
        if (!existingChapter.isNullOrEmpty()) return@withContext true

        val fetchedVerses = provider.fetchChapter(version.code, canonicalBook, chapter)
        if (fetchedVerses.isEmpty()) return@withContext false

        localDb.saveChapterVerses(
            versionCode = version.code,
            versionName = version.name,
            bookNumber = bookNumber,
            chapter = chapter,
            verses = fetchedVerses
        )

        indexMutex.withLock {
            val currentMap = cache[version.code] ?: _indexedVersions.value[version.code] ?: emptyMap()
            val merged = mergeChapterIntoMap(currentMap, canonicalBook, chapter, fetchedVerses)
            publishVersionMap(version.code, merged)
        }
        true
    }

    fun lookupVerse(
        indexedMaps: Map<String, BibleBookTextMap>,
        versionCode: String,
        book: String,
        chapter: Int,
        verse: Int
    ): String? {
        val versionMap = indexedMaps[versionCode] ?: return null
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        val bookChapters = versionMap[canonicalBook]
            ?: versionMap[book]
            ?: versionMap.entries.firstOrNull { (key, _) ->
                BibleCatalog.normalizeBookName(key) == canonicalBook
            }?.value
        return bookChapters?.get(chapter)?.get(verse)?.takeIf { it.isNotBlank() }
    }

    fun registerExternalVersionMap(versionCode: String, textMap: BibleBookTextMap) {
        if (textMap.isEmpty()) return
        val normalizedMap = linkedMapOf<String, MutableMap<Int, MutableMap<Int, String>>>()
        textMap.forEach { (rawBook, chapters) ->
            val canonicalBook = BibleCatalog.normalizeBookName(rawBook) ?: rawBook
            val targetChapters = normalizedMap.getOrPut(canonicalBook) { sortedMapOf() }
            chapters.forEach { (ch, verses) ->
                val targetVerses = targetChapters.getOrPut(ch) { sortedMapOf() }
                verses.forEach { (v, txt) ->
                    if (v > 0 && txt.isNotBlank()) targetVerses[v] = txt
                }
            }
        }
        publishVersionMap(versionCode, normalizedMap)
    }

    private fun readAndParseOption(version: BibleVersionOption): BibleBookTextMap {
        val userLocalFile = version.localJsonFileName?.let { File(bibliaDir, it) }
            ?.takeIf { it.exists() }
            ?: File(bibliaDir, "${sanitizeCode(version.code)}.json").takeIf { it.exists() }

        val rawJson = when {
            userLocalFile != null -> runCatching { userLocalFile.readText(Charsets.UTF_8) }.getOrDefault("")
            !version.assetFileName.isNullOrBlank() -> {
                runCatching {
                    context.assets.open("biblia/${version.assetFileName}")
                        .bufferedReader(Charsets.UTF_8)
                        .use { it.readText() }
                }.getOrElse { e ->
                    Log.w(TAG, "No se pudo abrir asset biblia/${version.assetFileName}", e)
                    ""
                }
            }
            else -> ""
        }

        if (rawJson.isBlank()) return emptyMap()
        return runCatching { parseBibleJson(rawJson).books }
            .getOrElse { e ->
                Log.w(TAG, "Error al parsear JSON bíblico de ${version.code}", e)
                emptyMap()
            }
    }

    suspend fun searchVerses(
        activeVersionCode: String,
        activeMap: BibleBookTextMap,
        fallbackMap: BibleBookTextMap,
        rawQuery: String
    ): List<BibleVerse> = withContext(Dispatchers.Default) {
        val normQuery = SearchTextUtils.normalizeForSearch(rawQuery)
        if (normQuery.isEmpty()) return@withContext emptyList()

        val activeEntries = if (activeMap.isNotEmpty()) {
            getOrBuildSearchIndex(activeVersionCode, activeMap)
        } else {
            emptyList()
        }
        val fallbackEntries = if (activeVersionCode != FALLBACK_CODE && fallbackMap.isNotEmpty()) {
            getOrBuildSearchIndex(FALLBACK_CODE, fallbackMap)
        } else {
            emptyList()
        }

        val matches = ArrayList<Pair<Int, BibleVerse>>()
        var counter = 0

        if (activeEntries.isNotEmpty()) {
            for (i in activeEntries.indices) {
                if ((counter++ and 0xFF) == 0) currentCoroutineContext().ensureActive()
                val item = activeEntries[i]
                if (item.normalizedText.contains(normQuery) || item.normalizedRef.contains(normQuery)) {
                    matches.add(
                        item.sortKey to BibleVerse(
                            book = item.book,
                            chapter = item.chapter,
                            verse = item.verse,
                            textByVersion = mapOf(activeVersionCode to item.text),
                            strongCodes = item.strongCodes
                        )
                    )
                }
            }
        }

        if (fallbackEntries.isNotEmpty() && activeMap.size < BibleCatalog.allBooks.size) {
            for (i in fallbackEntries.indices) {
                if ((counter++ and 0xFF) == 0) currentCoroutineContext().ensureActive()
                val item = fallbackEntries[i]
                val coveredByActive = !activeMap[item.book]?.get(item.chapter).isNullOrEmpty()
                if (coveredByActive) continue
                if (item.normalizedText.contains(normQuery) || item.normalizedRef.contains(normQuery)) {
                    matches.add(
                        item.sortKey to BibleVerse(
                            book = item.book,
                            chapter = item.chapter,
                            verse = item.verse,
                            textByVersion = mapOf(FALLBACK_CODE to item.text),
                            strongCodes = item.strongCodes
                        )
                    )
                }
            }
        }

        if (activeEntries.isNotEmpty() && fallbackEntries.isNotEmpty() && matches.size > 1) {
            matches.sortBy { it.first }
        }
        matches.map { it.second }
    }

    suspend fun searchConcordance(
        activeVersionCode: String,
        activeMap: BibleBookTextMap,
        fallbackMap: BibleBookTextMap,
        rawQuery: String,
        mode: ConcordanceSearchMode,
        scopeType: ConcordanceScopeType,
        scopeBook: String?
    ): ConcordanceSearchResult = withContext(Dispatchers.Default) {
        val normQuery = SearchTextUtils.normalizeForSearch(rawQuery)
        if (normQuery.isEmpty()) return@withContext ConcordanceSearchResult()

        val terms = SearchTextUtils.splitNormalizedTerms(rawQuery)
        if (terms.isEmpty()) return@withContext ConcordanceSearchResult()

        val normalizedScopeBook = if (scopeType == ConcordanceScopeType.BOOK) {
            BibleCatalog.normalizeBookName(scopeBook.orEmpty()) ?: scopeBook
        } else null

        val activeEntries = if (activeMap.isNotEmpty()) {
            getOrBuildSearchIndex(activeVersionCode, activeMap)
        } else {
            emptyList()
        }
        val fallbackEntries = if (activeVersionCode != FALLBACK_CODE && fallbackMap.isNotEmpty()) {
            getOrBuildSearchIndex(FALLBACK_CODE, fallbackMap)
        } else {
            emptyList()
        }

        val rawMatches = ArrayList<Pair<Int, ConcordanceMatch>>()
        var counter = 0
        var totalOccurrences = 0
        val matchedBooks = LinkedHashSet<String>()
        val ctx = currentCoroutineContext()

        fun processEntries(
            entries: List<PrecomputedVerseEntry>,
            versionCode: String,
            skipCoveredByActive: Boolean
        ) {
            for (i in entries.indices) {
                if ((counter++ and 0xFF) == 0) ctx.ensureActive()
                val item = entries[i]
                when (scopeType) {
                    ConcordanceScopeType.ALL -> Unit
                    ConcordanceScopeType.OT -> if (item.testament != Testament.OT) continue
                    ConcordanceScopeType.NT -> if (item.testament != Testament.NT) continue
                    ConcordanceScopeType.BOOK -> if (item.book != normalizedScopeBook) continue
                }
                if (skipCoveredByActive && !activeMap[item.book]?.get(item.chapter).isNullOrEmpty()) {
                    continue
                }

                val matchInfo = evaluateConcordanceMatch(item, normQuery, terms, mode)
                if (matchInfo != null) {
                    val (occCount, matchedTerms) = matchInfo
                    totalOccurrences += occCount
                    matchedBooks.add(item.book)
                    rawMatches.add(
                        item.sortKey to ConcordanceMatch(
                            verse = BibleVerse(
                                book = item.book,
                                chapter = item.chapter,
                                verse = item.verse,
                                textByVersion = mapOf(versionCode to item.text),
                                strongCodes = item.strongCodes
                            ),
                            versionCode = versionCode,
                            occurrenceCount = occCount,
                            matchedTerms = matchedTerms
                        )
                    )
                }
            }
        }

        if (activeEntries.isNotEmpty()) {
            processEntries(activeEntries, activeVersionCode, skipCoveredByActive = false)
        }
        if (fallbackEntries.isNotEmpty() && activeMap.size < BibleCatalog.allBooks.size) {
            processEntries(fallbackEntries, FALLBACK_CODE, skipCoveredByActive = true)
        }

        if (rawMatches.size > 1) {
            if (mode == ConcordanceSearchMode.ANY_WORD && terms.size > 1) {
                rawMatches.sortWith(
                    compareByDescending<Pair<Int, ConcordanceMatch>> { it.second.matchedTerms.size }
                        .thenByDescending { it.second.occurrenceCount }
                        .thenBy { it.first }
                )
            } else if (activeEntries.isNotEmpty() && fallbackEntries.isNotEmpty()) {
                rawMatches.sortBy { it.first }
            }
        }

        val matchesList = rawMatches.map { it.second }
        ConcordanceSearchResult(
            matches = matchesList,
            totalOccurrences = totalOccurrences,
            matchedVersesCount = matchesList.size,
            matchedBooksCount = matchedBooks.size,
            highlightTerms = if (mode == ConcordanceSearchMode.EXACT_PHRASE) emptyList() else terms,
            exactHighlightPhrase = if (mode == ConcordanceSearchMode.EXACT_PHRASE) rawQuery.trim() else null
        )
    }

    private fun evaluateConcordanceMatch(
        item: PrecomputedVerseEntry,
        normQuery: String,
        terms: List<String>,
        mode: ConcordanceSearchMode
    ): Pair<Int, List<String>>? {
        return when (mode) {
            ConcordanceSearchMode.EXACT_PHRASE -> {
                val paddedPhrase = SearchTextUtils.toPaddedPlainWords(normQuery)
                val exactCount = countSubstringOccurrences(item.paddedPlainWords, paddedPhrase)
                if (exactCount > 0) {
                    exactCount to listOf(normQuery)
                } else {
                    val rawCount = countSubstringOccurrences(item.normalizedText, normQuery)
                    if (rawCount > 0) rawCount to listOf(normQuery) else null
                }
            }

            ConcordanceSearchMode.ALL_WORDS -> {
                var total = 0
                val found = ArrayList<String>(terms.size)
                for (term in terms) {
                    val cnt = countTermOccurrencesInPadded(item.paddedPlainWords, term)
                    if (cnt <= 0) return null
                    total += cnt
                    found.add(term)
                }
                total to found
            }

            ConcordanceSearchMode.ANY_WORD -> {
                var total = 0
                val found = ArrayList<String>()
                for (term in terms) {
                    val cnt = countTermOccurrencesInPadded(item.paddedPlainWords, term)
                    if (cnt > 0) {
                        total += cnt
                        found.add(term)
                    }
                }
                if (total > 0) total to found else null
            }
        }
    }

    private fun countTermOccurrencesInPadded(paddedPlain: String, term: String): Int {
        val token = if (term.length <= 3) " $term " else " $term"
        return countSubstringOccurrences(paddedPlain, token)
    }

    private fun countSubstringOccurrences(haystack: String, needle: String): Int {
        if (needle.isEmpty() || haystack.length < needle.length) return 0
        var count = 0
        var idx = haystack.indexOf(needle, startIndex = 0)
        val step = (needle.length - 1).coerceAtLeast(1)
        while (idx >= 0) {
            count++
            idx = haystack.indexOf(needle, startIndex = idx + step)
        }
        return count
    }

    private fun getOrBuildSearchIndex(
        versionCode: String,
        map: BibleBookTextMap
    ): List<PrecomputedVerseEntry> {
        val existing = searchIndexCache[versionCode]
        if (existing != null && existing.sourceMap === map) {
            return existing.entries
        }
        val built = buildSearchIndex(map)
        searchIndexCache[versionCode] = VersionSearchSnapshot(map, built)
        return built
    }

    private fun buildSearchIndex(map: BibleBookTextMap): List<PrecomputedVerseEntry> {
        if (map.isEmpty()) return emptyList()
        val result = ArrayList<PrecomputedVerseEntry>(31_102)
        BibleCatalog.allBooks.forEachIndexed { bookIdx, spec ->
            val bName = spec.name
            val bookChapters = map[bName] ?: return@forEachIndexed
            val normBookName = SearchTextUtils.normalizeForSearch(bName)
            val chapterNums = bookChapters.keys.sorted()
            for (chNum in chapterNums) {
                val versesMap = bookChapters[chNum] ?: continue
                val verseNums = versesMap.keys.sorted()
                for (vNum in verseNums) {
                    val text = versesMap[vNum] ?: continue
                    val normText = SearchTextUtils.normalizeForSearch(text)
                    result.add(
                        PrecomputedVerseEntry(
                            book = bName,
                            testament = spec.testament,
                            chapter = chNum,
                            verse = vNum,
                            text = text,
                            normalizedText = normText,
                            paddedPlainWords = SearchTextUtils.toPaddedPlainWords(normText),
                            normalizedRef = "$normBookName $chNum:$vNum",
                            strongCodes = BibleCatalog.strongCodesFor(bName, chNum, vNum),
                            sortKey = bookIdx * 1_000_000 + chNum * 1_000 + vNum
                        )
                    )
                }
            }
        }
        return result
    }

    private fun publishVersionMap(code: String, map: BibleBookTextMap) {
        cache[code] = map
        searchIndexCache.remove(code)
        _indexedVersions.update { it + (code to map) }
    }

    private fun mergeChapterIntoMap(
        existing: BibleBookTextMap,
        canonicalBook: String,
        chapter: Int,
        verses: Map<Int, String>
    ): BibleBookTextMap {
        val mutableBooks = linkedMapOf<String, MutableMap<Int, MutableMap<Int, String>>>()
        existing.forEach { (bookKey, chapters) ->
            val chCopy = sortedMapOf<Int, MutableMap<Int, String>>()
            chapters.forEach { (chNum, vMap) ->
                chCopy[chNum] = vMap.toSortedMap()
            }
            mutableBooks[bookKey] = chCopy
        }
        val targetChapters = mutableBooks.getOrPut(canonicalBook) { sortedMapOf() }
        val targetVerses = targetChapters.getOrPut(chapter) { sortedMapOf() }
        verses.forEach { (vNum, text) ->
            if (vNum > 0 && text.isNotBlank()) {
                targetVerses[vNum] = text
            }
        }
        return mutableBooks
    }

    suspend fun inspectJsonUri(uri: Uri): Result<BibleJsonPreview> = withContext(Dispatchers.IO) {
        runCatching {
            val rawJson = stripBom(
                context.contentResolver.openInputStream(uri)
                    ?.bufferedReader(Charsets.UTF_8)
                    ?.use { it.readText() }
                    .orEmpty()
            )

            require(rawJson.isNotEmpty()) { "El archivo seleccionado está vacío." }
            val parsed = parseBibleJson(rawJson)
            require(parsed.verseCount > 0) {
                "No se encontraron versículos válidos en el JSON seleccionado."
            }

            BibleJsonPreview(
                suggestedCode = parsed.suggestedCode,
                suggestedName = parsed.suggestedName,
                suggestedDescription = parsed.suggestedDescription,
                bookCount = parsed.books.size,
                verseCount = parsed.verseCount,
                rawJson = rawJson
            )
        }
    }

    suspend fun getCustomVersions(): List<BibleVersionOption> = withContext(Dispatchers.IO) {
        val rawIndex = prefs.getString(KEY_CUSTOM_VERSIONS, null) ?: return@withContext emptyList()
        runCatching {
            val arr = JSONArray(stripBom(rawIndex))
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val code = obj.optString("code").trim()
                    val name = obj.optString("name").trim()
                    if (code.isNotEmpty() && name.isNotEmpty()) {
                        add(
                            BibleVersionOption(
                                code = code,
                                name = name,
                                description = obj.optString("description").ifBlank {
                                    "Versión local agregada por el usuario."
                                },
                                isCustom = true,
                                customId = obj.optString("customId"),
                                localJsonFileName = obj.optString("localJsonFileName").ifBlank { null }
                            )
                        )
                    }
                }
            }
        }.getOrElse { emptyList() }
    }

    suspend fun saveCustomVersion(
        code: String,
        name: String,
        description: String,
        rawJson: String?
    ): Result<BibleVersionOption> = withContext(Dispatchers.IO) {
        runCatching {
            val cleanCode = code.trim().uppercase().take(20)
            val cleanName = name.trim().take(120)
            require(cleanCode.length >= 2 && cleanName.length >= 2) {
                "Ingresa una sigla y nombre válidos (mínimo 2 caracteres)."
            }

            val customId = "custom_${System.currentTimeMillis()}"
            var savedFileName: String? = null
            var verseSummary = ""

            if (!rawJson.isNullOrBlank()) {
                val cleanJson = stripBom(rawJson)
                val parsed = parseBibleJson(cleanJson)
                require(parsed.verseCount > 0) {
                    "El archivo JSON no contiene versículos válidos."
                }
                savedFileName = "${sanitizeCode(cleanCode)}.json"
                File(bibliaDir, savedFileName).writeText(cleanJson, Charsets.UTF_8)
                localDb.replaceVersionBooks(cleanCode, cleanName, parsed.books)
                publishVersionMap(cleanCode, parsed.books)
                verseSummary = " (${parsed.books.size} libros, ${parsed.verseCount} versículos)"
            }

            val newVersion = BibleVersionOption(
                code = cleanCode,
                name = cleanName,
                description = description.trim().ifBlank {
                    "Versión local agregada por el usuario$verseSummary."
                },
                isCustom = true,
                customId = customId,
                localJsonFileName = savedFileName
            )

            val updatedList = getCustomVersions().filterNot { it.code == cleanCode } + newVersion
            persistCustomIndex(updatedList)
            newVersion
        }
    }

    suspend fun deleteCustomVersion(customId: String, code: String) = withContext(Dispatchers.IO) {
        val current = getCustomVersions()
        val target = current.firstOrNull { it.customId == customId }
        target?.localJsonFileName?.let { fileName ->
            File(bibliaDir, fileName).delete()
        }
        localDb.deleteVersion(code)
        cache.remove(code)
        _indexedVersions.update { it - code }
        persistCustomIndex(current.filterNot { it.customId == customId })
    }

    private fun persistCustomIndex(list: List<BibleVersionOption>) {
        val arr = JSONArray()
        list.forEach { v ->
            arr.put(
                JSONObject().apply {
                    put("code", v.code)
                    put("name", v.name)
                    put("description", v.description)
                    put("customId", v.customId)
                    put("localJsonFileName", v.localJsonFileName.orEmpty())
                }
            )
        }
        prefs.edit().putString(KEY_CUSTOM_VERSIONS, arr.toString()).apply()
    }

    private data class ParsedBiblePayload(
        val suggestedCode: String,
        val suggestedName: String,
        val suggestedDescription: String,
        val books: BibleBookTextMap,
        val verseCount: Int
    )

    private fun stripBom(input: String): String {
        return input.removePrefix("\uFEFF").trimStart('\uFEFF').trim()
    }

    private fun sanitizeCode(code: String): String {
        return code.trim().replace(Regex("[^A-Za-z0-9_-]"), "_").lowercase()
    }

    private fun parseBibleJson(rawJson: String): ParsedBiblePayload {
        val trimmed = stripBom(rawJson)
        val booksMap = linkedMapOf<String, MutableMap<Int, MutableMap<Int, String>>>()
        var suggestedCode = ""
        var suggestedName = ""
        var suggestedDesc = ""

        if (trimmed.startsWith("[")) {
            val rootArray = JSONArray(trimmed)
            parseUnknownArray(rootArray, booksMap)
        } else {
            val rootObj = JSONObject(trimmed)
            suggestedCode = rootObj.optString("version")
                .ifBlank { rootObj.optString("code") }
                .ifBlank { rootObj.optString("sigla") }
                .ifBlank { rootObj.optString("translation") }
                .trim()
            suggestedName = rootObj.optString("name")
                .ifBlank { rootObj.optString("nombre") }
                .trim()
            suggestedDesc = rootObj.optString("description")
                .ifBlank { rootObj.optString("descripcion") }
                .trim()

            val booksField = rootObj.opt("books")
                ?: rootObj.opt("libros")
                ?: rootObj.opt("verses")
                ?: rootObj.opt("versiculos")
            when (booksField) {
                is JSONObject -> parseBooksObject(booksField, booksMap)
                is JSONArray -> parseUnknownArray(booksField, booksMap)
                else -> parseBooksObject(rootObj, booksMap)
            }
        }

        var totalVerses = 0
        booksMap.values.forEach { chapters ->
            chapters.values.forEach { verses ->
                totalVerses += verses.size
            }
        }

        return ParsedBiblePayload(
            suggestedCode = suggestedCode,
            suggestedName = suggestedName,
            suggestedDescription = suggestedDesc,
            books = booksMap,
            verseCount = totalVerses
        )
    }

    private fun parseUnknownArray(
        array: JSONArray,
        target: MutableMap<String, MutableMap<Int, MutableMap<Int, String>>>
    ) {
        if (array.length() == 0) return
        val first = array.optJSONObject(0) ?: return
        val isBookArray = first.has("chapters") || first.has("capitulos")
        if (isBookArray) {
            parseBookArray(array, target)
        } else {
            parseFlatVerseArray(array, target)
        }
    }

    private fun parseFlatVerseArray(
        versesArray: JSONArray,
        target: MutableMap<String, MutableMap<Int, MutableMap<Int, String>>>
    ) {
        for (i in 0 until versesArray.length()) {
            val item = versesArray.optJSONObject(i) ?: continue
            val rawBook = item.optString("book")
                .ifBlank { item.optString("libro") }
                .ifBlank { item.optString("book_name") }
                .ifBlank { item.optString("BookName") }
                .ifBlank { item.optString("name") }
                .ifBlank { item.optString("abbrev") }
                .ifBlank { item.optString("book_id") }
                .trim()
            val chNum = item.optInt("chapter", item.optInt("capitulo", 0))
            val vNum = item.optInt("verse", item.optInt("versiculo", 0))
            val text = item.optString("text")
                .ifBlank { item.optString("texto") }
                .trim()

            if (rawBook.isEmpty() || chNum <= 0 || vNum <= 0 || text.isEmpty()) continue
            val canonicalBook = BibleCatalog.normalizeBookName(rawBook) ?: rawBook
            target
                .getOrPut(canonicalBook) { sortedMapOf() }
                .getOrPut(chNum) { sortedMapOf() }[vNum] = text
        }
    }

    private fun parseBooksObject(
        booksObj: JSONObject,
        target: MutableMap<String, MutableMap<Int, MutableMap<Int, String>>>
    ) {
        val keys = booksObj.keys()
        while (keys.hasNext()) {
            val rawBookKey = keys.next()
            val value = booksObj.opt(rawBookKey) ?: continue
            if (value !is JSONObject && value !is JSONArray) continue

            val bookName = BibleCatalog.normalizeBookName(rawBookKey) ?: rawBookKey.trim()
            val chapterTarget = target.getOrPut(bookName) { sortedMapOf() }

            when (value) {
                is JSONObject -> parseChaptersObject(value, chapterTarget)
                is JSONArray -> parseChaptersArray(value, chapterTarget)
            }
        }
    }

    private fun parseBookArray(
        booksArray: JSONArray,
        target: MutableMap<String, MutableMap<Int, MutableMap<Int, String>>>
    ) {
        val indexHintEnabled = booksArray.length() == BibleCatalog.allBooks.size
        for (i in 0 until booksArray.length()) {
            val bookObj = booksArray.optJSONObject(i) ?: continue
            val rawName = bookObj.optString("name")
                .ifBlank { bookObj.optString("nombre") }
                .ifBlank { bookObj.optString("book") }
                .ifBlank { bookObj.optString("book_name") }
                .ifBlank { bookObj.optString("abbrev") }
                .ifBlank { bookObj.optString("abrev") }
                .ifBlank { bookObj.optString("short_name") }
                .trim()
            val abbrev = bookObj.optString("abbrev")
                .ifBlank { bookObj.optString("abrev") }
                .trim()
            val indexHint = if (indexHintEnabled) i else null

            val bookName = BibleCatalog.normalizeBookName(rawName, indexHint)
                ?: BibleCatalog.normalizeBookName(abbrev, indexHint)
                ?: rawName.ifBlank { continue }

            val chapterTarget = target.getOrPut(bookName) { sortedMapOf() }
            val chaptersVal = bookObj.opt("chapters") ?: bookObj.opt("capitulos") ?: continue

            when (chaptersVal) {
                is JSONObject -> parseChaptersObject(chaptersVal, chapterTarget)
                is JSONArray -> parseChaptersArray(chaptersVal, chapterTarget)
            }
        }
    }

    private fun parseChaptersObject(
        chaptersObj: JSONObject,
        target: MutableMap<Int, MutableMap<Int, String>>
    ) {
        val chKeys = chaptersObj.keys()
        while (chKeys.hasNext()) {
            val rawCh = chKeys.next()
            val chNum = rawCh.trim().toIntOrNull() ?: continue
            if (chNum <= 0) continue

            val versesVal = chaptersObj.opt(rawCh) ?: continue
            val verseMap = target.getOrPut(chNum) { sortedMapOf() }
            when (versesVal) {
                is JSONObject -> parseVersesObject(versesVal, verseMap)
                is JSONArray -> parseVersesArray(versesVal, verseMap)
            }
        }
    }

    private fun parseChaptersArray(
        chaptersArr: JSONArray,
        target: MutableMap<Int, MutableMap<Int, String>>
    ) {
        for (i in 0 until chaptersArr.length()) {
            val objCh = chaptersArr.optJSONObject(i)
            if (objCh != null && objCh.has("verses")) {
                val chNum = objCh.optInt("chapter", i + 1)
                if (chNum <= 0) continue
                val versesArr = objCh.optJSONArray("verses") ?: continue
                val verseMap = target.getOrPut(chNum) { sortedMapOf() }
                for (j in 0 until versesArr.length()) {
                    val vObj = versesArr.optJSONObject(j)
                    if (vObj != null) {
                        val vNum = vObj.optInt("verse", j + 1)
                        val text = vObj.optString("text").trim()
                        if (vNum > 0 && text.isNotEmpty()) {
                            verseMap[vNum] = text
                        }
                    } else {
                        val text = versesArr.optString(j).trim()
                        if (text.isNotEmpty()) verseMap[j + 1] = text
                    }
                }
            } else {
                val chNum = i + 1
                val versesVal = chaptersArr.opt(i) ?: continue
                val verseMap = target.getOrPut(chNum) { sortedMapOf() }
                when (versesVal) {
                    is JSONObject -> parseVersesObject(versesVal, verseMap)
                    is JSONArray -> parseVersesArray(versesVal, verseMap)
                }
            }
        }
    }

    private fun parseVersesObject(
        versesObj: JSONObject,
        target: MutableMap<Int, String>
    ) {
        val vKeys = versesObj.keys()
        while (vKeys.hasNext()) {
            val rawV = vKeys.next()
            val vNum = rawV.trim().toIntOrNull() ?: continue
            if (vNum <= 0) continue
            val text = versesObj.optString(rawV).trim()
            if (text.isNotEmpty()) {
                target[vNum] = text
            }
        }
    }

    private fun parseVersesArray(
        versesArr: JSONArray,
        target: MutableMap<Int, String>
    ) {
        for (i in 0 until versesArr.length()) {
            val vNum = i + 1
            val text = versesArr.optString(i).trim()
            if (text.isNotEmpty()) {
                target[vNum] = text
            }
        }
    }

    companion object {
        private const val TAG = "BibleJsonRepo"
        private const val PREFS_NAME = "jasifa_bible_versions"
        private const val KEY_CUSTOM_VERSIONS = "custom_versions"
        private const val KEY_BIBLE_FONT_SIZE_SP = "bible_verse_font_size_sp"
        private const val KEY_ASSET_SEED_VERSION = "asset_seed_version"
        private const val CURRENT_ASSET_SEED_VERSION = 2
        const val MIN_BIBLE_FONT_SIZE_SP = 12
        const val MAX_BIBLE_FONT_SIZE_SP = 30
        const val DEFAULT_BIBLE_FONT_SIZE_SP = 18
        const val STEP_BIBLE_FONT_SIZE_SP = 2
        const val FALLBACK_CODE = "RVR1909"
        private const val FALLBACK_FILE_NAME = "rvr1909.json"

        private val FALLBACK_DOWNLOAD_URLS = listOf(
            "https://raw.githubusercontent.com/thiagobodruk/bible/master/json/es_rvr.json",
            "https://cdn.jsdelivr.net/gh/thiagobodruk/bible@master/json/es_rvr.json",
            "https://raw.githubusercontent.com/scrollmapper/bible_databases/master/formats/json/SpaRV.json",
            "https://cdn.jsdelivr.net/gh/scrollmapper/bible_databases@master/formats/json/SpaRV.json"
        )
    }
}
