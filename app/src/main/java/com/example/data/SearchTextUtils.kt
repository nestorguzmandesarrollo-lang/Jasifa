package com.example.data

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import java.text.Normalizer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object SearchTextUtils {

    private val combiningMarksRegex = Regex("\\p{InCombiningDiacriticalMarks}+")
    private val whitespaceRegex = Regex("\\s+")
    private val wordRegex = Regex("[\\p{L}\\p{N}]+")

    private val noteDateFormatShort = ThreadLocal.withInitial {
        SimpleDateFormat("dd MMM · HH:mm", Locale.forLanguageTag("es"))
    }

    private val noteDateFormatFull = ThreadLocal.withInitial {
        SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    }

    fun formatNoteShortDate(timestamp: Long): String {
        val safeTs = if (timestamp > 0L) timestamp else System.currentTimeMillis()
        return noteDateFormatShort.get()?.format(Date(safeTs)).orEmpty()
    }

    fun formatNoteFullDate(timestamp: Long): String {
        val safeTs = if (timestamp > 0L) timestamp else System.currentTimeMillis()
        return noteDateFormatFull.get()?.format(Date(safeTs)).orEmpty()
    }

    /**
     * Normalización rápida sin tildes y en minúsculas:
     * evita asignaciones de Normalizer y Regex en la ruta común (ASCII / español).
     */
    fun normalizeForSearch(input: String): String {
        if (input.isEmpty()) return ""
        val len = input.length
        val sb = StringBuilder(len)
        var pendingSpace = false

        for (i in 0 until len) {
            val ch = input[i]
            val code = ch.code
            if (code in 0x0300..0x036F || code >= 0x0250) {
                return normalizeFallback(input)
            }
            if (ch.isWhitespace()) {
                if (sb.isNotEmpty()) {
                    pendingSpace = true
                }
            } else {
                if (pendingSpace) {
                    sb.append(' ')
                    pendingSpace = false
                }
                sb.append(mapLatinCharFast(ch))
            }
        }
        return sb.toString()
    }

    fun normalizeSingleWord(rawWord: String): String {
        if (rawWord.isEmpty()) return ""
        val len = rawWord.length
        val sb = StringBuilder(len)
        for (i in 0 until len) {
            val ch = rawWord[i]
            val code = ch.code
            if (code in 0x0300..0x036F || code >= 0x0250) {
                return normalizeWordFallback(rawWord)
            }
            val mapped = mapLatinCharFast(ch)
            if (mapped.isLetterOrDigit()) {
                sb.append(mapped)
            }
        }
        return sb.toString()
    }

    fun extractWordMatches(text: String): Sequence<MatchResult> = wordRegex.findAll(text)

    fun buildHighlightedText(
        text: String,
        rawQuery: String,
        highlightStyle: SpanStyle
    ): AnnotatedString {
        val cleanQuery = normalizeForSearch(rawQuery)
        if (cleanQuery.isEmpty() || text.isEmpty()) return AnnotatedString(text)

        // Ruta rápida 1:1 para textos sin marcas combinantes ni caracteres exóticos
        var needsFallback = false
        for (i in 0 until text.length) {
            val code = text[i].code
            if (code in 0x0300..0x036F || code >= 0x0250) {
                needsFallback = true
                break
            }
        }

        if (!needsFallback) {
            val sb = StringBuilder(text.length)
            for (i in 0 until text.length) {
                sb.append(mapLatinCharFast(text[i]))
            }
            val normalizedText = sb.toString()
            var matchIndex = normalizedText.indexOf(cleanQuery, startIndex = 0)
            if (matchIndex < 0) return AnnotatedString(text)

            return buildAnnotatedString {
                append(text)
                while (matchIndex >= 0) {
                    val end = (matchIndex + cleanQuery.length).coerceAtMost(text.length)
                    addStyle(highlightStyle, start = matchIndex, end = end)
                    val nextStart = (matchIndex + cleanQuery.length).coerceAtLeast(matchIndex + 1)
                    matchIndex = if (nextStart < normalizedText.length) {
                        normalizedText.indexOf(cleanQuery, startIndex = nextStart)
                    } else {
                        -1
                    }
                }
            }
        }

        // Ruta segura con mapa de índices para caracteres Unicode combinantes
        val normSb = StringBuilder(text.length)
        val startOffsets = IntArray(text.length)
        var normCount = 0
        for (i in 0 until text.length) {
            val stripped = normalizeSingleCharFallback(text[i])
            for (j in 0 until stripped.length) {
                if (normCount < startOffsets.size) {
                    startOffsets[normCount] = i
                }
                normSb.append(stripped[j])
                normCount++
            }
        }
        val normFull = normSb.toString()
        var matchIdx = normFull.indexOf(cleanQuery, startIndex = 0)
        if (matchIdx < 0) return AnnotatedString(text)

        return buildAnnotatedString {
            append(text)
            while (matchIdx >= 0) {
                val endNorm = matchIdx + cleanQuery.length - 1
                if (matchIdx < normCount && endNorm < normCount) {
                    val origStart = startOffsets[matchIdx]
                    val origEnd = (startOffsets[endNorm] + 1).coerceAtMost(text.length)
                    addStyle(highlightStyle, start = origStart, end = origEnd)
                }
                val nextStart = matchIdx + cleanQuery.length
                matchIdx = if (nextStart < normFull.length) {
                    normFull.indexOf(cleanQuery, startIndex = nextStart)
                } else {
                    -1
                }
            }
        }
    }

    /**
     * Convierte una cadena a minúsculas sin tildes reemplazando cualquier carácter no alfanumérico
     * por espacios, rodeada de un espacio inicial y final para búsquedas rápidas de palabra completa.
     */
    fun toPaddedPlainWords(input: String): String {
        if (input.isEmpty()) return " "
        val norm = normalizeForSearch(input)
        val sb = StringBuilder(norm.length + 2)
        sb.append(' ')
        var lastWasSpace = true
        for (i in 0 until norm.length) {
            val ch = norm[i]
            if (ch.isLetterOrDigit()) {
                sb.append(ch)
                lastWasSpace = false
            } else if (!lastWasSpace) {
                sb.append(' ')
                lastWasSpace = true
            }
        }
        if (!lastWasSpace) sb.append(' ')
        return sb.toString()
    }

    fun splitNormalizedTerms(rawQuery: String): List<String> {
        val norm = normalizeForSearch(rawQuery)
        if (norm.isEmpty()) return emptyList()
        val result = LinkedHashSet<String>()
        val sb = StringBuilder()
        for (i in 0 until norm.length) {
            val ch = norm[i]
            if (ch.isLetterOrDigit()) {
                sb.append(ch)
            } else if (sb.isNotEmpty()) {
                result.add(sb.toString())
                sb.setLength(0)
            }
        }
        if (sb.isNotEmpty()) {
            result.add(sb.toString())
        }
        return result.toList()
    }

    fun buildHighlightedTermsText(
        text: String,
        terms: List<String>,
        exactPhrase: String?,
        highlightStyle: SpanStyle
    ): AnnotatedString {
        if (text.isEmpty()) return AnnotatedString(text)
        if (!exactPhrase.isNullOrBlank()) {
            return buildHighlightedText(text, exactPhrase, highlightStyle)
        }
        val cleanTerms = terms.mapNotNull { t ->
            normalizeSingleWord(t).takeIf { it.isNotEmpty() }
        }.distinct()
        if (cleanTerms.isEmpty()) return AnnotatedString(text)

        val spans = ArrayList<Pair<Int, Int>>()
        for (match in wordRegex.findAll(text)) {
            val normWord = normalizeSingleWord(match.value)
            if (normWord.isEmpty()) continue
            val matched = cleanTerms.any { term ->
                if (term.length <= 3) {
                    normWord == term
                } else {
                    normWord == term || normWord.startsWith(term) || normWord.contains(term)
                }
            }
            if (matched) {
                spans.add(match.range.first to (match.range.last + 1))
            }
        }
        if (spans.isEmpty()) return AnnotatedString(text)
        return buildAnnotatedString {
            append(text)
            for ((start, end) in spans) {
                addStyle(highlightStyle, start = start, end = end)
            }
        }
    }

    private fun normalizeFallback(input: String): String {
        val decomposed = Normalizer.normalize(input.trim().lowercase(Locale.ROOT), Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "")
            .let { whitespaceRegex.replace(it, " ") }
            .trim()
    }

    private fun normalizeWordFallback(rawWord: String): String {
        val decomposed = Normalizer.normalize(rawWord.trim(), Normalizer.Form.NFD)
        val withoutMarks = combiningMarksRegex.replace(decomposed, "").lowercase(Locale.ROOT)
        val sb = StringBuilder(withoutMarks.length)
        for (i in 0 until withoutMarks.length) {
            val ch = withoutMarks[i]
            if (ch.isLetterOrDigit()) sb.append(ch)
        }
        return sb.toString()
    }

    private fun normalizeSingleCharFallback(ch: Char): String {
        val code = ch.code
        if (code in 0x0300..0x036F) return ""
        if (code < 0x0250) return mapLatinCharFast(ch).toString()
        val decomposed = Normalizer.normalize(ch.toString(), Normalizer.Form.NFD)
        return combiningMarksRegex.replace(decomposed, "").lowercase(Locale.ROOT)
    }

    private fun mapLatinCharFast(ch: Char): Char {
        return when (ch) {
            in 'a'..'z', in '0'..'9', ' ' -> ch
            in 'A'..'Z' -> (ch.code + 32).toChar()
            'á', 'à', 'â', 'ä', 'ã', 'å',
            'Á', 'À', 'Â', 'Ä', 'Ã', 'Å' -> 'a'
            'é', 'è', 'ê', 'ë',
            'É', 'È', 'Ê', 'Ë' -> 'e'
            'í', 'ì', 'î', 'ï',
            'Í', 'Ì', 'Î', 'Ï' -> 'i'
            'ó', 'ò', 'ô', 'ö', 'õ',
            'Ó', 'Ò', 'Ô', 'Ö', 'Õ' -> 'o'
            'ú', 'ù', 'û', 'ü',
            'Ú', 'Ù', 'Û', 'Ü' -> 'u'
            'ñ', 'Ñ' -> 'n'
            'ç', 'Ç' -> 'c'
            'ý', 'ÿ', 'Ý', 'Ÿ' -> 'y'
            else -> ch.lowercaseChar()
        }
    }
}
