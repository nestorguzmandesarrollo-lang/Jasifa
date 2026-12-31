package com.example.data

import androidx.annotation.Keep
import com.google.firebase.firestore.IgnoreExtraProperties

enum class AppTab(val route: String) {
    BIBLIA("biblia"),
    STRONG("strong"),
    LOGOS("logos"),
    TEOLOGIA("teologia"),
    HERMENEUTICA("hermeneutica"),
    COMENTARIOS_BIBLICOS("comentarios_biblicos"),
    TIPOS_ANTITIPOS("tipos_antitipos"),
    NUMEROLOGIA_BIBLICA("numerologia_biblica"),
    USOS_COSTUMBRES("usos_costumbres"),
    CONCORDANCIA("concordancia"),
    EXTRAER("extraer"),
    PARALELOS("paralelos"),
    HEXEGESIS("hexegesis"),
    DICCIONARIO("diccionario"),
    COMPARAR_VERSICULO("comparar_versiculo"),
    REFERENCIAS_ARMONIAS("referencias_armonias"),
    NOTAS("notas")
}

enum class ExtractCardId(val title: String) {
    COMPARAR("Comparar"),
    CONTEXTO_HISTORICO("Contexto Histórico"),
    USOS_COSTUMBRES("Usos y Costumbres"),
    QUIEN_LO_ESCRIBIO("Quién lo escribió"),
    EXTRACCION_VERSICULO("Extracción del Versículo"),
    REFERENCIA_BIBLICA("Referencia Bíblica")
}

enum class ExtractBrowserStep(val label: String) {
    BOOKS("Libros"),
    CHAPTERS("Capítulos"),
    VERSES("Versículos")
}

enum class ConcordanceSearchMode(val label: String) {
    ANY_WORD("Cualquier palabra"),
    ALL_WORDS("Todas las palabras"),
    EXACT_PHRASE("Frase exacta")
}

enum class ConcordanceScopeType(val label: String) {
    ALL("Toda la Biblia"),
    OT("Antiguo Testamento"),
    NT("Nuevo Testamento"),
    BOOK("Libro específico")
}

data class ConcordanceMatch(
    val verse: BibleVerse,
    val versionCode: String,
    val occurrenceCount: Int,
    val matchedTerms: List<String>
)

data class ConcordanceSearchResult(
    val matches: List<ConcordanceMatch> = emptyList(),
    val totalOccurrences: Int = 0,
    val matchedVersesCount: Int = 0,
    val matchedBooksCount: Int = 0,
    val highlightTerms: List<String> = emptyList(),
    val exactHighlightPhrase: String? = null
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudyNote(
    val id: String = "",
    val titulo: String = "",
    val contenido: String = "",
    val fechaActualizacion: Long = 0L
)

enum class Testament(val label: String) {
    OT("Antiguo Testamento"),
    NT("Nuevo Testamento")
}

data class BibleBookSpec(
    val name: String,
    val testament: Testament,
    val chapterCount: Int,
    val abbreviations: List<String> = emptyList()
)

data class ParsedBibleReference(
    val book: String,
    val chapter: Int,
    val verse: Int? = null,
    val endVerse: Int? = null
)

data class BibleVersionOption(
    val code: String,
    val name: String,
    val description: String,
    val assetFileName: String? = null,
    val isCustom: Boolean = false,
    val customId: String = "",
    val localJsonFileName: String? = null
)

data class BibleVerse(
    val book: String,
    val chapter: Int,
    val verse: Int,
    val textByVersion: Map<String, String>,
    val strongCodes: List<String> = emptyList()
) {
    val reference: String
        get() = "$book $chapter:$verse"

    fun activeVersionKey(preferred: String): String {
        return if (textByVersion.containsKey(preferred)) {
            preferred
        } else {
            textByVersion.keys.firstOrNull() ?: preferred
        }
    }

    fun textForVersion(versionCode: String): String {
        return textByVersion[versionCode]
            ?: textByVersion["RVR1960"]
            ?: textByVersion.values.firstOrNull().orEmpty()
    }
}

enum class StrongLanguage(val label: String, val prefix: String) {
    HEBREW("Hebreo", "H"),
    GREEK("Griego", "G")
}

data class StrongEntry(
    val code: String,
    val language: StrongLanguage,
    val originalWord: String,
    val transliteration: String,
    val pronunciation: String,
    val rootInfo: String,
    val definition: String,
    val usageExample: String,
    val keyVerseRef: String
)
