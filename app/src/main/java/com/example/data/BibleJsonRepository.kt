package com.example.data

import android.content.Context
import android.net.Uri
import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.ConcurrentHashMap

typealias BibleBookTextMap = Map<String, Map<Int, Map<Int, String>>>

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
    private val cache = ConcurrentHashMap<String, BibleBookTextMap>()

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

    /**
     * Prioridad de respaldo sin depender de red:
     * 1) context.filesDir/biblia/rvr1909.json
     * 2) app/src/main/assets/biblia/rvr1909.json empaquetado en el APK
     */
    suspend fun loadFallbackRvr1909(): BibleBookTextMap = withContext(Dispatchers.IO) {
        cache[FALLBACK_CODE]?.let { return@withContext it }

        if (hasFallbackDownloaded()) {
            val rawLocal = runCatching { fallbackFile.readText(Charsets.UTF_8) }.getOrNull().orEmpty()
            val parsedLocal = if (rawLocal.isNotBlank()) {
                runCatching { parseBibleJson(rawLocal).books }.getOrNull().orEmpty()
            } else emptyMap()
            if (parsedLocal.isNotEmpty()) {
                cache[FALLBACK_CODE] = parsedLocal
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
                cache[FALLBACK_CODE] = parsedAsset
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
                    cache[FALLBACK_CODE] = books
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
            cache[version.code]?.let { return@withContext it }

            // Prioridad: archivo importado por el usuario en context.filesDir/biblia/<codigo>.json
            val userLocalFile = version.localJsonFileName?.let { File(bibliaDir, it) }
                ?.takeIf { it.exists() }
                ?: File(bibliaDir, "${sanitizeCode(version.code)}.json").takeIf { it.exists() }

            val rawJson = when {
                userLocalFile != null -> userLocalFile.readText(Charsets.UTF_8)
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

            if (rawJson.isBlank()) {
                return@withContext emptyMap()
            }

            val parsed = runCatching { parseBibleJson(rawJson).books }
                .getOrElse { e ->
                    Log.w(TAG, "Error al parsear JSON bíblico de ${version.code}", e)
                    emptyMap()
                }
            cache[version.code] = parsed
            parsed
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
                cache[cleanCode] = parsed.books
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
        cache.remove(code)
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
                .ifBlank { item.optString("name") }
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
                .ifBlank { bookObj.optString("abbrev") }
                .trim()
            val abbrev = bookObj.optString("abbrev").trim()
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
