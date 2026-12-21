package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BibleCatalog
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
import com.example.data.CustomBibleVersion
import com.example.data.RevelacionRepository
import com.example.data.StrongEntry
import com.example.data.StrongLanguage
import com.example.data.StrongLexicon
import com.example.data.StudyNote
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class NoteDraft(
    val editingNoteId: String? = null,
    val title: String = "",
    val verseRef: String = "",
    val bibleVersion: String = "RVR1960",
    val content: String = ""
)

class RevelacionViewModel(
    private val repository: RevelacionRepository,
    private val currentUserId: String
) : ViewModel() {

    private val _activeTab = MutableStateFlow(AppTab.BIBLIA)
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // --- BIBLIA STATE ---
    private val _selectedVersionCode = MutableStateFlow("RVR1960")
    val selectedVersionCode: StateFlow<String> = _selectedVersionCode.asStateFlow()

    private val _selectedBook = MutableStateFlow("Hebreos")
    val selectedBook: StateFlow<String> = _selectedBook.asStateFlow()

    private val _selectedChapter = MutableStateFlow(4)
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _bibleSearchQuery = MutableStateFlow("")
    val bibleSearchQuery: StateFlow<String> = _bibleSearchQuery.asStateFlow()

    val customVersionsState: StateFlow<UiState<List<CustomBibleVersion>>> =
        repository.observeCustomBibleVersions(currentUserId)
            .map<List<CustomBibleVersion>, UiState<List<CustomBibleVersion>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing custom Bible versions", rootError)
                emit(UiState.Error(rootError.message ?: "Error al cargar versiones"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    val allBibleVersions: StateFlow<List<BibleVersionOption>> = customVersionsState
        .map { state ->
            val custom = (state as? UiState.Success)?.data.orEmpty().map { item ->
                BibleVersionOption(
                    code = item.code,
                    name = item.name,
                    description = item.description.ifBlank { "Versión agregada por el usuario." },
                    isCustom = true,
                    customId = item.id
                )
            }
            BibleCatalog.defaultVersions + custom
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCatalog.defaultVersions
        )

    val filteredVerses: StateFlow<List<BibleVerse>> = combine(
        _selectedBook,
        _selectedChapter,
        _bibleSearchQuery
    ) { book, chapter, query ->
        val trimmed = query.trim()
        if (trimmed.isNotEmpty()) {
            BibleCatalog.verses.filter { v ->
                v.reference.contains(trimmed, ignoreCase = true) ||
                    v.textByVersion.values.any { it.contains(trimmed, ignoreCase = true) }
            }
        } else {
            BibleCatalog.verses.filter { it.book == book && it.chapter == chapter }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = BibleCatalog.verses.filter { it.book == "Hebreos" && it.chapter == 4 }
    )

    // --- STRONG STATE ---
    private val _strongQuery = MutableStateFlow("")
    val strongQuery: StateFlow<String> = _strongQuery.asStateFlow()

    private val _strongLanguage = MutableStateFlow<StrongLanguage?>(null)
    val strongLanguage: StateFlow<StrongLanguage?> = _strongLanguage.asStateFlow()

    val filteredStrongEntries: StateFlow<List<StrongEntry>> = combine(
        _strongQuery,
        _strongLanguage
    ) { query, lang ->
        StrongLexicon.search(query, lang)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = StrongLexicon.entries
    )

    // --- NOTAS STATE ---
    val notesState: StateFlow<UiState<List<StudyNote>>> =
        repository.observeNotes(currentUserId)
            .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing notes", rootError)
                emit(UiState.Error(rootError.message ?: "Error al cargar tus notas"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _noteDraft = MutableStateFlow(NoteDraft())
    val noteDraft: StateFlow<NoteDraft> = _noteDraft.asStateFlow()

    private val _selectedNoteId = MutableStateFlow<String?>(null)
    val selectedNoteId: StateFlow<String?> = _selectedNoteId.asStateFlow()

    private val _isNoteEditorOpen = MutableStateFlow(true)
    val isNoteEditorOpen: StateFlow<Boolean> = _isNoteEditorOpen.asStateFlow()

    private val _isSavingNote = MutableStateFlow(false)
    val isSavingNote: StateFlow<Boolean> = _isSavingNote.asStateFlow()

    fun selectTab(tab: AppTab) {
        _activeTab.value = tab
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }

    fun showStatusMessage(message: String) {
        _statusMessage.value = message
    }

    // Biblia actions
    fun selectVersion(code: String) {
        _selectedVersionCode.value = code
    }

    fun selectBook(book: String) {
        _selectedBook.value = book
        val chapters = BibleCatalog.chaptersForBook(book)
        if (chapters.isNotEmpty()) {
            _selectedChapter.value = chapters.first()
        }
    }

    fun selectChapter(chapter: Int) {
        _selectedChapter.value = chapter
    }

    fun updateBibleSearch(query: String) {
        _bibleSearchQuery.value = query
    }

    fun addCustomBibleVersion(code: String, name: String, description: String) {
        val cleanCode = code.trim().uppercase()
        val cleanName = name.trim()
        if (cleanCode.length < 2 || cleanName.length < 2) {
            _statusMessage.value = "Ingresa una sigla y nombre válidos (mínimo 2 caracteres)."
            return
        }
        viewModelScope.launch {
            val result = repository.addCustomBibleVersion(cleanCode, cleanName, description)
            result.fold(
                onSuccess = {
                    _selectedVersionCode.value = cleanCode
                    _statusMessage.value = "Versión $cleanCode agregada correctamente."
                },
                onFailure = { e ->
                    _statusMessage.value = e.localizedMessage ?: "No se pudo agregar la versión."
                }
            )
        }
    }

    fun deleteCustomBibleVersion(versionId: String, code: String) {
        viewModelScope.launch {
            val result = repository.deleteCustomBibleVersion(versionId)
            result.fold(
                onSuccess = {
                    if (_selectedVersionCode.value == code) {
                        _selectedVersionCode.value = "RVR1960"
                    }
                    _statusMessage.value = "Versión $code eliminada."
                },
                onFailure = { e ->
                    _statusMessage.value = e.localizedMessage ?: "No se pudo eliminar la versión."
                }
            )
        }
    }

    fun openStrongWithCode(code: String) {
        _strongLanguage.value = null
        _strongQuery.value = code
        _activeTab.value = AppTab.STRONG
    }

    fun updateStrongQuery(query: String) {
        _strongQuery.value = query
    }

    fun selectStrongLanguage(language: StrongLanguage?) {
        _strongLanguage.value = language
    }

    // Notas actions
    fun startNoteFromVerse(verse: BibleVerse, versionCode: String) {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            editingNoteId = null,
            title = "Estudio: ${verse.reference}",
            verseRef = verse.reference,
            bibleVersion = versionCode,
            content = "«${verse.textForVersion(versionCode)}» (${verse.reference}, $versionCode)\n\nObservaciones:\n"
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun startNoteFromStrong(entry: StrongEntry) {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            editingNoteId = null,
            title = "Raíz Strong ${entry.code} (${entry.transliteration})",
            verseRef = entry.keyVerseRef,
            bibleVersion = _selectedVersionCode.value,
            content = "${entry.code} — ${entry.originalWord} (${entry.transliteration})\n" +
                "Idioma: ${entry.language.label}\n" +
                "Raíz: ${entry.rootInfo}\n" +
                "Significado: ${entry.definition}\n" +
                "Uso bíblico: ${entry.usageExample}\n\nNotas personales:\n"
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun startNewNote() {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(bibleVersion = _selectedVersionCode.value)
        _isNoteEditorOpen.value = true
    }

    fun selectNoteForPreview(note: StudyNote) {
        _selectedNoteId.value = note.id
    }

    fun startEditingNote(note: StudyNote) {
        _selectedNoteId.value = note.id
        _noteDraft.value = NoteDraft(
            editingNoteId = note.id,
            title = note.title,
            verseRef = note.verseRef,
            bibleVersion = note.bibleVersion.ifBlank { _selectedVersionCode.value },
            content = note.content
        )
        _isNoteEditorOpen.value = true
    }

    fun closeNoteEditor() {
        _isNoteEditorOpen.value = false
    }

    fun updateDraftTitle(title: String) {
        _noteDraft.value = _noteDraft.value.copy(title = title)
    }

    fun updateDraftVerseRef(verseRef: String) {
        _noteDraft.value = _noteDraft.value.copy(verseRef = verseRef)
    }

    fun updateDraftBibleVersion(version: String) {
        _noteDraft.value = _noteDraft.value.copy(bibleVersion = version)
    }

    fun updateDraftContent(content: String) {
        _noteDraft.value = _noteDraft.value.copy(content = content)
    }

    fun saveCurrentNote() {
        val draft = _noteDraft.value
        val title = draft.title.trim()
        val content = draft.content.trim()
        if (title.isEmpty()) {
            _statusMessage.value = "Escribe un título antes de guardar la nota."
            return
        }
        if (content.isEmpty()) {
            _statusMessage.value = "Escribe el contenido de la nota antes de guardar."
            return
        }
        if (_isSavingNote.value) return

        viewModelScope.launch {
            _isSavingNote.value = true
            val editingId = draft.editingNoteId
            if (editingId == null) {
                val res = repository.createNote(
                    title = title,
                    verseRef = draft.verseRef,
                    bibleVersion = draft.bibleVersion,
                    content = content
                )
                res.fold(
                    onSuccess = { newId ->
                        _selectedNoteId.value = newId
                        _noteDraft.value = draft.copy(editingNoteId = newId)
                        _statusMessage.value = "Nota guardada en tu cuenta."
                    },
                    onFailure = { e ->
                        _statusMessage.value = e.localizedMessage ?: "No se pudo guardar la nota."
                    }
                )
            } else {
                val res = repository.updateNote(
                    noteId = editingId,
                    title = title,
                    verseRef = draft.verseRef,
                    bibleVersion = draft.bibleVersion,
                    content = content
                )
                res.fold(
                    onSuccess = {
                        _statusMessage.value = "Cambios guardados correctamente."
                    },
                    onFailure = { e ->
                        _statusMessage.value = e.localizedMessage ?: "No se pudo actualizar la nota."
                    }
                )
            }
            _isSavingNote.value = false
        }
    }

    fun deleteNote(noteId: String) {
        viewModelScope.launch {
            val res = repository.deleteNote(noteId)
            res.fold(
                onSuccess = {
                    if (_selectedNoteId.value == noteId) {
                        _selectedNoteId.value = null
                    }
                    if (_noteDraft.value.editingNoteId == noteId) {
                        _noteDraft.value = NoteDraft(bibleVersion = _selectedVersionCode.value)
                    }
                    _statusMessage.value = "Nota eliminada."
                },
                onFailure = { e ->
                    _statusMessage.value = e.localizedMessage ?: "No se pudo eliminar la nota."
                }
            )
        }
    }

    fun formatSingleNoteForExport(): String {
        val draft = _noteDraft.value
        val notes = (notesState.value as? UiState.Success)?.data.orEmpty()
        val selected = notes.firstOrNull { it.id == _selectedNoteId.value }

        val title = if (_isNoteEditorOpen.value && draft.title.isNotBlank()) draft.title else selected?.title ?: draft.title
        val ref = if (_isNoteEditorOpen.value && draft.content.isNotBlank()) draft.verseRef else selected?.verseRef ?: draft.verseRef
        val ver = if (_isNoteEditorOpen.value && draft.content.isNotBlank()) draft.bibleVersion else selected?.bibleVersion ?: draft.bibleVersion
        val body = if (_isNoteEditorOpen.value && draft.content.isNotBlank()) draft.content else selected?.content ?: draft.content

        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        return buildString {
            appendLine("========================================")
            appendLine("REVELACIÓN · NOTA DE ESTUDIO BÍBLICO")
            appendLine("========================================")
            appendLine("Título: ${title.ifBlank { "Sin título" }}")
            if (ref.isNotBlank()) appendLine("Referencia: $ref")
            if (ver.isNotBlank()) appendLine("Versión: $ver")
            appendLine("Exportado: $dateStr")
            appendLine("----------------------------------------")
            appendLine(body.ifBlank { "(Sin contenido)" })
            appendLine()
        }
    }

    fun formatAllNotesForExport(): String {
        val notes = (notesState.value as? UiState.Success)?.data.orEmpty()
        if (notes.isEmpty()) return formatSingleNoteForExport()
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
        return buildString {
            appendLine("========================================")
            appendLine("REVELACIÓN · CUADERNO DE ESTUDIO BÍBLICO")
            appendLine("Exportado: $dateStr · Total: ${notes.size} notas")
            appendLine("========================================")
            appendLine()
            notes.forEachIndexed { index, note ->
                appendLine("${index + 1}. ${note.title}")
                if (note.verseRef.isNotBlank() || note.bibleVersion.isNotBlank()) {
                    appendLine("   Referencia: ${note.verseRef} ${if (note.bibleVersion.isNotBlank()) "(${note.bibleVersion})" else ""}".trim())
                }
                appendLine("----------------------------------------")
                appendLine(note.content)
                appendLine()
            }
        }
    }

    private companion object {
        const val TAG = "RevelacionVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
