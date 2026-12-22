package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BibleCatalog
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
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
    val id: String = "",
    val titulo: String = "",
    val contenido: String = "",
    val isEditingExisting: Boolean = false
)

class RevelacionViewModel(
    private val repository: RevelacionRepository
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

    private val _customVersions = MutableStateFlow<List<BibleVersionOption>>(emptyList())

    val allBibleVersions: StateFlow<List<BibleVersionOption>> = _customVersions
        .map { custom -> BibleCatalog.defaultVersions + custom }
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
        repository.observeNotes()
            .map<List<StudyNote>, UiState<List<StudyNote>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, "Error observing notes", rootError)
                emit(UiState.Error(rootError.message ?: "Error al cargar las notas de Firestore"))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    private val _noteDraft = MutableStateFlow(
        NoteDraft(id = repository.generateNoteId())
    )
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
        val cleanCode = code.trim().uppercase().take(20)
        val cleanName = name.trim().take(120)
        if (cleanCode.length < 2 || cleanName.length < 2) {
            _statusMessage.value = "Ingresa una sigla y nombre válidos (mínimo 2 caracteres)."
            return
        }
        val customId = "custom_${System.currentTimeMillis()}"
        _customVersions.value = _customVersions.value.filterNot { it.code == cleanCode } +
            BibleVersionOption(
                code = cleanCode,
                name = cleanName,
                description = description.trim().ifBlank { "Versión agregada por el usuario." },
                isCustom = true,
                customId = customId
            )
        _selectedVersionCode.value = cleanCode
        _statusMessage.value = "Versión $cleanCode agregada correctamente."
    }

    fun deleteCustomBibleVersion(customId: String, code: String) {
        _customVersions.value = _customVersions.value.filterNot { it.customId == customId }
        if (_selectedVersionCode.value == code) {
            _selectedVersionCode.value = "RVR1960"
        }
        _statusMessage.value = "Versión $code eliminada."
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

    fun startNoteFromVerse(verse: BibleVerse, versionCode: String) {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Estudio: ${verse.reference} ($versionCode)",
            contenido = "«${verse.textForVersion(versionCode)}» — ${verse.reference} ($versionCode)\n\nObservaciones:\n",
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun startNoteFromStrong(entry: StrongEntry) {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Raíz Strong ${entry.code} (${entry.transliteration})",
            contenido = "${entry.code} — ${entry.originalWord} (${entry.transliteration})\n" +
                "Idioma: ${entry.language.label} · ${entry.keyVerseRef}\n" +
                "Raíz: ${entry.rootInfo}\n" +
                "Significado: ${entry.definition}\n" +
                "Uso bíblico: ${entry.usageExample}\n\nNotas personales:\n",
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun startNewNote() {
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "",
            contenido = "",
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
    }

    fun selectNoteForPreview(note: StudyNote) {
        _selectedNoteId.value = note.id
    }

    fun startEditingNote(note: StudyNote) {
        _selectedNoteId.value = note.id
        _noteDraft.value = NoteDraft(
            id = note.id,
            titulo = note.titulo,
            contenido = note.contenido,
            isEditingExisting = true
        )
        _isNoteEditorOpen.value = true
    }

    fun closeNoteEditor() {
        _isNoteEditorOpen.value = false
    }

    fun updateDraftTitle(titulo: String) {
        _noteDraft.value = _noteDraft.value.copy(titulo = titulo)
    }

    fun updateDraftContent(contenido: String) {
        _noteDraft.value = _noteDraft.value.copy(contenido = contenido)
    }

    fun saveCurrentNote() {
        val draft = _noteDraft.value
        val cleanTitle = draft.titulo.trim()
        val cleanContent = draft.contenido.trim()
        if (cleanTitle.isEmpty()) {
            _statusMessage.value = "Escribe un título antes de guardar."
            return
        }
        if (cleanContent.isEmpty()) {
            _statusMessage.value = "Escribe el contenido de la nota antes de guardar."
            return
        }
        if (_isSavingNote.value) return

        val noteId = draft.id.ifBlank { repository.generateNoteId() }
        viewModelScope.launch {
            _isSavingNote.value = true
            val res = repository.saveNote(
                id = noteId,
                titulo = cleanTitle,
                contenido = cleanContent
            )
            res.fold(
                onSuccess = { saved ->
                    _selectedNoteId.value = saved.id
                    _noteDraft.value = draft.copy(
                        id = saved.id,
                        titulo = saved.titulo,
                        contenido = saved.contenido,
                        isEditingExisting = true
                    )
                    _statusMessage.value = "Guardado en Firestore"
                },
                onFailure = { e ->
                    val errDetail = e.message ?: e.localizedMessage ?: e.toString()
                    _statusMessage.value = "Error al guardar en Firestore: $errDetail"
                }
            )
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
                    if (_noteDraft.value.id == noteId) {
                        _noteDraft.value = NoteDraft(id = repository.generateNoteId())
                    }
                    _statusMessage.value = "Nota eliminada de Firestore"
                },
                onFailure = { e ->
                    val errDetail = e.message ?: e.localizedMessage ?: e.toString()
                    _statusMessage.value = "Error al eliminar: $errDetail"
                }
            )
        }
    }

    fun formatActiveNoteForShare(): String {
        val draft = _noteDraft.value
        val notes = (notesState.value as? UiState.Success)?.data.orEmpty()
        val selected = notes.firstOrNull { it.id == _selectedNoteId.value }

        val titulo = if (_isNoteEditorOpen.value && draft.titulo.isNotBlank()) {
            draft.titulo
        } else {
            selected?.titulo ?: draft.titulo
        }
        val contenido = if (_isNoteEditorOpen.value && draft.contenido.isNotBlank()) {
            draft.contenido
        } else {
            selected?.contenido ?: draft.contenido
        }
        val timestamp = selected?.fechaActualizacion?.takeIf { it > 0L } ?: System.currentTimeMillis()
        val dateStr = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date(timestamp))

        return buildString {
            appendLine("JASIFÁ · NOTA DE ESTUDIO")
            appendLine("Título: ${titulo.ifBlank { "Sin título" }}")
            appendLine("Fecha: $dateStr")
            appendLine("----------------------------------------")
            appendLine(contenido.ifBlank { "(Sin contenido)" })
        }
    }

    private companion object {
        const val TAG = "RevelacionVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
    }
}
