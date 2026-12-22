package com.example.data

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL

/**
 * Proveedor ligero en línea para sincronizar bajo demanda capítulos faltantes
 * (por ejemplo RVR1960, LBLA, NTV) y almacenarlos en SQLite para uso offline posterior.
 */
class BibleRemoteChapterProvider(
    private val baseUrl: String = DEFAULT_BASE_URL
) {

    fun supportsRemoteSync(versionCode: String): Boolean {
        return mapVersionCodeToSlug(versionCode) != null
    }

    fun mapVersionCodeToSlug(versionCode: String): String? {
        return when (versionCode.trim().uppercase()) {
            "RVR1960", "RV1960" -> "RV1960"
            "LBLA" -> "LBLA"
            "NTV" -> "NTV"
            "BTX3" -> "BTX3"
            "RV2004" -> "RV2004"
            "PDT" -> "PDT"
            "NTBT" -> "NTBT"
            else -> null
        }
    }

    suspend fun fetchChapter(
        versionCode: String,
        book: String,
        chapter: Int
    ): Map<Int, String> = withContext(Dispatchers.IO) {
        val slug = mapVersionCodeToSlug(versionCode) ?: return@withContext emptyMap()
        val bookNum = BibleCatalog.bookNumber(book) ?: return@withContext emptyMap()
        if (chapter <= 0) return@withContext emptyMap()

        val urlString = "${baseUrl.trimEnd('/')}/get-chapter/$slug/$bookNum/$chapter/"
        val connection = (URL(urlString).openConnection() as HttpURLConnection).apply {
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            instanceFollowRedirects = true
            requestMethod = "GET"
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "JASIFA-Android/1.0")
        }

        try {
            val code = connection.responseCode
            if (code !in 200..299) {
                Log.w(TAG, "HTTP $code al consultar $urlString")
                return@withContext emptyMap()
            }
            val rawJson = connection.inputStream
                .bufferedReader(Charsets.UTF_8)
                .use { it.readText() }
            parseBollsChapterJson(rawJson)
        } catch (e: Exception) {
            Log.w(TAG, "Error de red sincronizando $versionCode $book $chapter", e)
            emptyMap()
        } finally {
            connection.disconnect()
        }
    }

    companion object {
        private const val TAG = "BibleRemoteProvider"
        private const val DEFAULT_BASE_URL = "https://bolls.life"
        private const val CONNECT_TIMEOUT_MS = 8_000
        private const val READ_TIMEOUT_MS = 8_000

        private val brRegex = Regex("<br\\s*/?>", RegexOption.IGNORE_CASE)
        private val footnoteRegex = Regex("<sup[^>]*>.*?</sup>", setOf(RegexOption.IGNORE_CASE, RegexOption.DOT_MATCHES_ALL))
        private val htmlTagRegex = Regex("<[^>]+>")
        private val multiSpaceRegex = Regex("\\s+")

        fun parseBollsChapterJson(rawJson: String): Map<Int, String> {
            val trimmed = rawJson.removePrefix("\uFEFF").trimStart('\uFEFF').trim()
            if (!trimmed.startsWith("[")) return emptyMap()

            val arr = runCatching { JSONArray(trimmed) }.getOrNull() ?: return emptyMap()
            if (arr.length() == 0) return emptyMap()

            val parsed = sortedMapOf<Int, String>()
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val verseNum = obj.optInt("verse", 0)
                val cleanText = cleanHtmlVerseText(obj.optString("text", ""))
                if (verseNum <= 0 || cleanText.isBlank()) continue
                if (isAblatedOrNoticeText(cleanText)) {
                    return emptyMap()
                }
                parsed[verseNum] = cleanText
            }
            return parsed
        }

        fun cleanHtmlVerseText(raw: String): String {
            if (raw.isBlank()) return ""
            return raw
                .replace(brRegex, " ")
                .replace(footnoteRegex, "")
                .replace(htmlTagRegex, "")
                .replace("&nbsp;", " ")
                .replace("&amp;", "&")
                .replace("&quot;", "\"")
                .replace("&apos;", "'")
                .replace("&#39;", "'")
                .replace("&lt;", "<")
                .replace("&gt;", ">")
                .replace("&laquo;", "«")
                .replace("&raquo;", "»")
                .replace(multiSpaceRegex, " ")
                .trim()
        }

        fun isAblatedOrNoticeText(text: String): Boolean {
            val normalized = BibleCatalog.normalizeText(text)
            return normalized.contains("biblica, inc") ||
                normalized.contains("prohibio usar la traduccion") ||
                normalized.contains("bolls.life") ||
                normalized.contains("dmca")
        }
    }
}
