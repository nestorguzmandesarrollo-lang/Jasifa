package com.example.data

enum class CompareViewMode(val label: String) {
    STACKED("Tarjetas apiladas"),
    PARALLEL("En paralelo (2 columnas)")
}

data class ComparedVerseTranslation(
    val version: BibleVersionOption,
    val text: String?,
    val isMissingLocalFile: Boolean,
    val isLoading: Boolean = false
)

object VerseComparisonHelper {

    fun normalizeWord(rawWord: String): String = SearchTextUtils.normalizeSingleWord(rawWord)

    /**
     * Calcula el conjunto de palabras normalizadas que varían entre las traducciones cargadas.
     * Toda palabra presente en TODAS las versiones cargadas no se marca; las palabras que faltan
     * en al menos una traducción cargada se devuelven para ser resaltadas en dorado suave.
     */
    fun computeDifferingNormalizedWords(texts: List<String>): Set<String> {
        val validTexts = texts.mapNotNull { it.trim().takeIf(String::isNotEmpty) }
        if (validTexts.size < 2) return emptySet()

        val wordSets = validTexts.map { text ->
            SearchTextUtils.extractWordMatches(text)
                .map { normalizeWord(it.value) }
                .filter { it.isNotEmpty() }
                .toSet()
        }

        val allWords = hashSetOf<String>()
        wordSets.forEach { allWords.addAll(it) }
        val commonWords = wordSets.reduce { acc, set -> acc.intersect(set) }
        return allWords - commonWords
    }
}
