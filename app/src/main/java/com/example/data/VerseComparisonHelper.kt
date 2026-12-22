package com.example.data

import java.text.Normalizer

enum class CompareViewMode(val label: String) {
    STACKED("Tarjetas apiladas"),
    PARALLEL("En paralelo (2 columnas)")
}

data class ComparedVerseTranslation(
    val version: BibleVersionOption,
    val text: String?,
    val isMissingLocalFile: Boolean
)

object VerseComparisonHelper {

    private val wordRegex = Regex("[\\p{L}\\p{N}]+")

    fun normalizeWord(rawWord: String): String {
        return Normalizer.normalize(rawWord.trim(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")
            .lowercase()
            .replace(Regex("[^\\p{L}\\p{N}]"), "")
    }

    /**
     * Calcula el conjunto de palabras normalizadas que varían entre las traducciones cargadas.
     * Toda palabra presente en TODAS las versiones cargadas no se marca; las palabras que faltan
     * en al menos una traducción cargada se devuelven para ser resaltadas en dorado suave.
     */
    fun computeDifferingNormalizedWords(texts: List<String>): Set<String> {
        val validTexts = texts.map { it.trim() }.filter { it.isNotEmpty() }
        if (validTexts.size < 2) return emptySet()

        val wordSets = validTexts.map { text ->
            wordRegex.findAll(text)
                .map { normalizeWord(it.value) }
                .filter { it.isNotEmpty() }
                .toSet()
        }

        val allWords = wordSets.flatten().toSet()
        val commonWords = wordSets.reduce { acc, set -> acc.intersect(set) }
        return allWords - commonWords
    }
}
