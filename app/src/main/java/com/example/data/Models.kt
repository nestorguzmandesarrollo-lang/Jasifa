package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

enum class AppTab(val route: String) {
    BIBLIA("biblia"),
    STRONG("strong"),
    LOGOS("logos"),
    NOTAS("notas")
}

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

@Keep
@IgnoreExtraProperties
data class StudyNote(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val verseRef: String = "",
    val bibleVersion: String = "",
    val content: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class CustomBibleVersion(
    @DocumentId val id: String = "",
    val userId: String = "",
    val code: String = "",
    val name: String = "",
    val description: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class BibleVersionOption(
    val code: String,
    val name: String,
    val description: String,
    val isCustom: Boolean = false,
    val customId: String = ""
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
