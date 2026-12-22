package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BibleBookTextMap
import com.example.data.BibleCatalog
import com.example.data.BibleDictionaryCatalog
import com.example.data.BibleDictionaryEntry
import com.example.data.BibleDictionaryRepository
import com.example.data.BibleJsonPreview
import com.example.data.BibleJsonRepository
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
import com.example.data.CompareViewMode
import com.example.data.ComparedVerseTranslation
import com.example.data.DictionaryCategory
import com.example.data.HermeneuticsCatalog
import com.example.data.HermeneuticsSection
import com.example.data.HexegesisCatalog
import com.example.data.HexegesisStep
import com.example.data.ParsedBibleReference
import com.example.data.RevelacionRepository
import com.example.data.StrongEntry
import com.example.data.StrongLanguage
import com.example.data.StrongLexicon
import com.example.data.StudyNote
import com.example.data.SystematicTheologyCatalog
import com.example.data.TheologyDivision
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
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

sealed interface BibleDownloadState {
    data object Idle : BibleDownloadState
    data class Downloading(val progress: Float?) : BibleDownloadState
    data object Ready : BibleDownloadState
    data class Error(val message: String) : BibleDownloadState
}

private data class BibleTextSources(
    val active: BibleBookTextMap = emptyMap(),
    val fallback: BibleBookTextMap = emptyMap()
)

class RevelacionViewModel(
    private val repository: RevelacionRepository,
    private val bibleJsonRepository: BibleJsonRepository,
    private val dictionaryRepository: BibleDictionaryRepository? = null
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

    private val _selectedVerseNumber = MutableStateFlow<Int?>(12)
    val selectedVerseNumber: StateFlow<Int?> = _selectedVerseNumber.asStateFlow()

    private val _bibleSearchQuery = MutableStateFlow("")
    val bibleSearchQuery: StateFlow<String> = _bibleSearchQuery.asStateFlow()

    private val _isBibleLoading = MutableStateFlow(true)
    val isBibleLoading: StateFlow<Boolean> = _isBibleLoading.asStateFlow()

    private val _bibleDownloadState = MutableStateFlow<BibleDownloadState>(BibleDownloadState.Idle)
    val bibleDownloadState: StateFlow<BibleDownloadState> = _bibleDownloadState.asStateFlow()

    private val _customVersions = MutableStateFlow<List<BibleVersionOption>>(emptyList())

    val allBibleVersions: StateFlow<List<BibleVersionOption>> = _customVersions
        .map { custom -> BibleCatalog.defaultVersions + custom }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCatalog.defaultVersions
        )

    private val _activeBibleContent = MutableStateFlow<BibleBookTextMap>(emptyMap())
    private val _fallbackBibleContent = MutableStateFlow<BibleBookTextMap>(emptyMap())

    private val _bibleSources = combine(
        _activeBibleContent,
        _fallbackBibleContent
    ) { active, fallback ->
        BibleTextSources(active = active, fallback = fallback)
    }

    val loadedChaptersForSelectedBook: StateFlow<Set<Int>> = combine(
        _bibleSources,
        _selectedBook
    ) { sources, book ->
        val activeChapters = sources.active[book]?.keys.orEmpty()
        val fallbackChapters = sources.fallback[book]?.keys.orEmpty()
        activeChapters + fallbackChapters
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptySet()
    )

    val matchedReference: StateFlow<ParsedBibleReference?> = _bibleSearchQuery
        .map { query -> BibleCatalog.parseReference(query) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    val isWordSearchActive: StateFlow<Boolean> = combine(
        _bibleSearchQuery,
        matchedReference
    ) { query, parsedRef ->
        query.trim().isNotEmpty() && parsedRef == null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = false
    )

    val displayedVersionCode: StateFlow<String> = combine(
        _bibleSources,
        _selectedVersionCode,
        _selectedBook,
        _selectedChapter,
        _bibleSearchQuery
    ) { sources, versionCode, book, chapter, query ->
        val parsedRef = BibleCatalog.parseReference(query)
        val targetBook = parsedRef?.book ?: book
        val targetChapter = parsedRef?.chapter ?: chapter

        val activeVerses = sources.active[targetBook]?.get(targetChapter)
        if (!activeVerses.isNullOrEmpty()) {
            versionCode
        } else if (!sources.fallback[targetBook]?.get(targetChapter).isNullOrEmpty()) {
            BibleJsonRepository.FALLBACK_CODE
        } else {
            versionCode
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = "RVR1960"
    )

    val isUsingFallbackTranslation: StateFlow<Boolean> = combine(
        displayedVersionCode,
        _selectedVersionCode,
        isWordSearchActive
    ) { displayed, selected, wordSearch ->
        !wordSearch && displayed != selected && displayed == BibleJsonRepository.FALLBACK_CODE
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = false
    )

    val filteredVerses: StateFlow<List<BibleVerse>> = combine(
        _bibleSources,
        _selectedVersionCode,
        _selectedBook,
        _selectedChapter,
        _bibleSearchQuery
    ) { sources, versionCode, book, chapter, query ->
        val trimmed = query.trim()
        val parsedRef = BibleCatalog.parseReference(trimmed)

        if (trimmed.isNotEmpty() && parsedRef == null) {
            val normalizedQuery = BibleCatalog.normalizeText(trimmed)

            buildList {
                BibleCatalog.allBooks.forEach { spec ->
                    val bName = spec.name
                    val activeBook = sources.active[bName].orEmpty()
                    val fallbackBook = sources.fallback[bName].orEmpty()
                    val chapterNums = (activeBook.keys + fallbackBook.keys).toSortedSet()

                    chapterNums.forEach { chNum ->
                        val activeChapter = activeBook[chNum]
                        val useActive = !activeChapter.isNullOrEmpty()
                        val versesMap = if (useActive) activeChapter.orEmpty() else fallbackBook[chNum].orEmpty()
                        val sourceCode = if (useActive) versionCode else BibleJsonRepository.FALLBACK_CODE

                        versesMap.toSortedMap().forEach { (vNum, text) ->
                            val matches = text.contains(trimmed, ignoreCase = true) ||
                                BibleCatalog.normalizeText(text).contains(normalizedQuery) ||
                                BibleCatalog.normalizeText("$bName $chNum:$vNum").contains(normalizedQuery)
                            if (matches) {
                                add(
                                    BibleVerse(
                                        book = bName,
                                        chapter = chNum,
                                        verse = vNum,
                                        textByVersion = mapOf(sourceCode to text),
                                        strongCodes = BibleCatalog.strongCodesFor(bName, chNum, vNum)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val targetBook = parsedRef?.book ?: book
            val targetChapter = parsedRef?.chapter ?: chapter
            val activeChapter = sources.active[targetBook]?.get(targetChapter)
            val useActive = !activeChapter.isNullOrEmpty()
            val chapterVerses = if (useActive) {
                activeChapter.orEmpty()
            } else {
                sources.fallback[targetBook]?.get(targetChapter).orEmpty()
            }
            val sourceCode = if (useActive) versionCode else BibleJsonRepository.FALLBACK_CODE

            chapterVerses.toSortedMap().map { (vNum, text) ->
                BibleVerse(
                    book = targetBook,
                    chapter = targetChapter,
                    verse = vNum,
                    textByVersion = mapOf(sourceCode to text),
                    strongCodes = BibleCatalog.strongCodesFor(targetBook, targetChapter, vNum)
                )
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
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

    // --- TEOLOGÍA SISTEMÁTICA STATE ---
    private val _theologyQuery = MutableStateFlow("")
    val theologyQuery: StateFlow<String> = _theologyQuery.asStateFlow()

    private val _selectedTheologyDivisionId = MutableStateFlow<String?>(null)
    val selectedTheologyDivisionId: StateFlow<String?> = _selectedTheologyDivisionId.asStateFlow()

    val filteredTheologyDivisions: StateFlow<List<TheologyDivision>> = combine(
        _theologyQuery,
        _selectedTheologyDivisionId
    ) { query, divisionId ->
        SystematicTheologyCatalog.filter(query, divisionId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SystematicTheologyCatalog.divisions
    )

    // --- HERMENÉUTICA STATE ---
    private val _hermeneuticsQuery = MutableStateFlow("")
    val hermeneuticsQuery: StateFlow<String> = _hermeneuticsQuery.asStateFlow()

    private val _selectedHermeneuticsSectionId = MutableStateFlow<String?>(null)
    val selectedHermeneuticsSectionId: StateFlow<String?> = _selectedHermeneuticsSectionId.asStateFlow()

    val filteredHermeneuticsSections: StateFlow<List<HermeneuticsSection>> = combine(
        _hermeneuticsQuery,
        _selectedHermeneuticsSectionId
    ) { query, sectionId ->
        HermeneuticsCatalog.filter(query, sectionId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HermeneuticsCatalog.sections
    )

    // --- HEXEGESIS STATE ---
    private val _hexegesisQuery = MutableStateFlow("")
    val hexegesisQuery: StateFlow<String> = _hexegesisQuery.asStateFlow()

    private val _selectedHexegesisStepId = MutableStateFlow<String?>(null)
    val selectedHexegesisStepId: StateFlow<String?> = _selectedHexegesisStepId.asStateFlow()

    val filteredHexegesisSteps: StateFlow<List<HexegesisStep>> = combine(
        _hexegesisQuery,
        _selectedHexegesisStepId
    ) { query, stepId ->
        HexegesisCatalog.filter(query, stepId)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = HexegesisCatalog.steps
    )

    // --- DICCIONARIO BIBLICO STATE ---
    private val _allDictionaryEntries = MutableStateFlow(
        BibleDictionaryCatalog.defaultEntries.sortedBy { BibleDictionaryCatalog.normalizeForSearch(it.term) }
    )
    private val _dictionaryQuery = MutableStateFlow("")
    val dictionaryQuery: StateFlow<String> = _dictionaryQuery.asStateFlow()

    private val _selectedDictionaryCategory = MutableStateFlow<DictionaryCategory?>(null)
    val selectedDictionaryCategory: StateFlow<DictionaryCategory?> = _selectedDictionaryCategory.asStateFlow()

    private val _selectedDictionaryLetter = MutableStateFlow<Char?>(null)
    val selectedDictionaryLetter: StateFlow<Char?> = _selectedDictionaryLetter.asStateFlow()

    val availableDictionaryLetters: StateFlow<Set<Char>> = combine(
        _allDictionaryEntries,
        _selectedDictionaryCategory
    ) { entries, category ->
        entries
            .filter { category == null || it.category == category }
            .mapNotNull { BibleDictionaryCatalog.initialLetter(it.term) }
            .toSet()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = BibleDictionaryCatalog.defaultEntries
            .mapNotNull { BibleDictionaryCatalog.initialLetter(it.term) }
            .toSet()
    )

    val filteredDictionaryEntries: StateFlow<List<BibleDictionaryEntry>> = combine(
        _allDictionaryEntries,
        _dictionaryQuery,
        _selectedDictionaryCategory,
        _selectedDictionaryLetter
    ) { entries, query, category, letter ->
        BibleDictionaryCatalog.filter(entries, query, category, letter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = BibleDictionaryCatalog.defaultEntries.sortedBy {
            BibleDictionaryCatalog.normalizeForSearch(it.term)
        }
    )

    // --- COMPARAR VERSICULO STATE ---
    private val _compareReferenceQuery = MutableStateFlow("")
    val compareReferenceQuery: StateFlow<String> = _compareReferenceQuery.asStateFlow()

    private val _compareBook = MutableStateFlow("Hebreos")
    val compareBook: StateFlow<String> = _compareBook.asStateFlow()

    private val _compareChapter = MutableStateFlow(4)
    val compareChapter: StateFlow<Int> = _compareChapter.asStateFlow()

    private val _compareVerse = MutableStateFlow(12)
    val compareVerse: StateFlow<Int> = _compareVerse.asStateFlow()

    private val _selectedCompareVersionCodes = MutableStateFlow(listOf("RVR1960", "NVI", "LBLA"))
    val selectedCompareVersionCodes: StateFlow<List<String>> = _selectedCompareVersionCodes.asStateFlow()

    private val _compareViewMode = MutableStateFlow(CompareViewMode.STACKED)
    val compareViewMode: StateFlow<CompareViewMode> = _compareViewMode.asStateFlow()

    private val _highlightCompareDifferences = MutableStateFlow(false)
    val highlightCompareDifferences: StateFlow<Boolean> = _highlightCompareDifferences.asStateFlow()

    private val _loadedCompareMaps = MutableStateFlow<Map<String, BibleBookTextMap>>(emptyMap())

    private val rvr1909CompareOption = BibleVersionOption(
        code = BibleJsonRepository.FALLBACK_CODE,
        name = "Reina-Valera 1909",
        description = "Texto completo offline (66 libros) incluido en la aplicación.",
        assetFileName = "rvr1909.json"
    )

    val compareAvailableVersions: StateFlow<List<BibleVersionOption>> = _customVersions
        .map { custom ->
            val combined = BibleCatalog.defaultVersions + rvr1909CompareOption + custom
            val byCode = linkedMapOf<String, BibleVersionOption>()
            combined.forEach { option ->
                val existing = byCode[option.code]
                if (existing == null || option.isCustom) {
                    byCode[option.code] = option
                }
            }
            byCode.values.toList()
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCatalog.defaultVersions + rvr1909CompareOption
        )

    val compareMaxVerseInChapter: StateFlow<Int> = combine(
        _compareBook,
        _compareChapter,
        _fallbackBibleContent,
        _loadedCompareMaps
    ) { book, chapter, fallbackMap, loadedMaps ->
        val fallbackMax = fallbackMap[book]?.get(chapter)?.keys?.maxOrNull() ?: 0
        val loadedMax = loadedMaps.values.maxOfOrNull { it[book]?.get(chapter)?.keys?.maxOrNull() ?: 0 } ?: 0
        maxOf(fallbackMax, loadedMax, 1)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = 16
    )

    val compareStrongCodes: StateFlow<List<String>> = combine(
        _compareBook,
        _compareChapter,
        _compareVerse
    ) { book, chapter, verse ->
        BibleCatalog.strongCodesFor(book, chapter, verse)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = BibleCatalog.strongCodesFor("Hebreos", 4, 12)
    )

    val comparedTranslations: StateFlow<List<ComparedVerseTranslation>> = combine(
        compareAvailableVersions,
        _selectedCompareVersionCodes,
        _compareBook,
        _compareChapter,
        _compareVerse,
        _fallbackBibleContent,
        _loadedCompareMaps
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val available = values[0] as List<BibleVersionOption>
        @Suppress("UNCHECKED_CAST")
        val selectedCodes = values[1] as List<String>
        val book = values[2] as String
        val chapter = values[3] as Int
        val verse = values[4] as Int
        @Suppress("UNCHECKED_CAST")
        val fallbackMap = values[5] as BibleBookTextMap
        @Suppress("UNCHECKED_CAST")
        val loadedMaps = values[6] as Map<String, BibleBookTextMap>

        selectedCodes.mapNotNull { code ->
            val option = available.firstOrNull { it.code == code } ?: return@mapNotNull null
            val text = if (code == BibleJsonRepository.FALLBACK_CODE) {
                fallbackMap[book]?.get(chapter)?.get(verse)
            } else {
                loadedMaps[code]?.get(book)?.get(chapter)?.get(verse)
            }?.takeIf { it.isNotBlank() }

            ComparedVerseTranslation(
                version = option,
                text = text,
                isMissingLocalFile = text == null
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyList()
    )

    // --- NOTAS STATE ---
    private val _notesRetryTrigger = MutableStateFlow(0)

    @OptIn(ExperimentalCoroutinesApi::class)
    val notesState: StateFlow<UiState<List<StudyNote>>> =
        _notesRetryTrigger
            .flatMapLatest {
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
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    init {
        viewModelScope.launch {
            _customVersions.value = bibleJsonRepository.getCustomVersions()
            loadVersionContent("RVR1960")
        }
        viewModelScope.launch {
            val localFallback = bibleJsonRepository.loadFallbackRvr1909()
            if (localFallback.isNotEmpty()) {
                _fallbackBibleContent.value = localFallback
                _bibleDownloadState.value = BibleDownloadState.Ready
            } else {
                startFullBibleDownload()
            }
        }
        dictionaryRepository?.let { dictRepo ->
            viewModelScope.launch {
                _allDictionaryEntries.value = dictRepo.loadEntries()
            }
        }
        viewModelScope.launch {
            preloadCompareVersions(_selectedCompareVersionCodes.value)
        }
    }

    fun retryFullBibleDownload() {
        if (_bibleDownloadState.value is BibleDownloadState.Downloading) return
        viewModelScope.launch {
            startFullBibleDownload()
        }
    }

    private suspend fun startFullBibleDownload() {
        _bibleDownloadState.value = BibleDownloadState.Downloading(progress = null)
        val result = bibleJsonRepository.downloadFullSpanishBible { progress ->
            _bibleDownloadState.value = BibleDownloadState.Downloading(progress)
        }
        result.fold(
            onSuccess = { fullMap ->
                _fallbackBibleContent.value = fullMap
                _bibleDownloadState.value = BibleDownloadState.Ready
            },
            onFailure = { error ->
                Log.w(TAG, "No se pudo descargar la Biblia completa", error)
                val detail = "${error.javaClass.simpleName}: ${error.message ?: "Error de red"}"
                _bibleDownloadState.value = BibleDownloadState.Error(detail)
            }
        )
    }

    fun retryNotes() {
        _notesRetryTrigger.value += 1
    }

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
        if (_selectedVersionCode.value == code && _activeBibleContent.value.isNotEmpty()) return
        _selectedVersionCode.value = code
        viewModelScope.launch {
            loadVersionContent(code)
        }
    }

    private suspend fun loadVersionContent(code: String) {
        _isBibleLoading.value = true
        val versions = BibleCatalog.defaultVersions + _customVersions.value
        val option = versions.firstOrNull { it.code == code } ?: BibleCatalog.defaultVersions.first()
        _activeBibleContent.value = bibleJsonRepository.loadVersion(option)
        _isBibleLoading.value = false
    }

    fun selectBook(book: String) {
        _selectedBook.value = book
        _selectedChapter.value = 1
        _selectedVerseNumber.value = null
    }

    fun selectChapter(chapter: Int) {
        val maxChapters = BibleCatalog.bookSpec(_selectedBook.value)?.chapterCount ?: 1
        _selectedChapter.value = chapter.coerceIn(1, maxChapters)
        _selectedVerseNumber.value = null
    }

    fun selectVerse(verseNumber: Int?) {
        _selectedVerseNumber.value = verseNumber
    }

    fun updateBibleSearch(query: String) {
        _bibleSearchQuery.value = query
        val parsedRef = BibleCatalog.parseReference(query)
        if (parsedRef != null) {
            _selectedBook.value = parsedRef.book
            _selectedChapter.value = parsedRef.chapter
            _selectedVerseNumber.value = parsedRef.verse
        }
    }

    fun openSearchResult(verse: BibleVerse) {
        _selectedBook.value = verse.book
        _selectedChapter.value = verse.chapter
        _selectedVerseNumber.value = verse.verse
        _bibleSearchQuery.value = ""
    }

    fun inspectBibleJsonFile(uri: Uri, onResult: (Result<BibleJsonPreview>) -> Unit) {
        viewModelScope.launch {
            val result = bibleJsonRepository.inspectJsonUri(uri)
            onResult(result)
        }
    }

    fun addCustomBibleVersion(
        code: String,
        name: String,
        description: String,
        rawJson: String? = null
    ) {
        viewModelScope.launch {
            val result = bibleJsonRepository.saveCustomVersion(code, name, description, rawJson)
            result.fold(
                onSuccess = { newOption ->
                    _customVersions.value = bibleJsonRepository.getCustomVersions()
                    _selectedVersionCode.value = newOption.code
                    loadVersionContent(newOption.code)
                    val importedMap = bibleJsonRepository.loadVersion(newOption)
                    _loadedCompareMaps.value = _loadedCompareMaps.value + (newOption.code to importedMap)
                    _statusMessage.value = if (!rawJson.isNullOrBlank()) {
                        "Versión ${newOption.code} importada y guardada en el dispositivo."
                    } else {
                        "Versión ${newOption.code} agregada correctamente."
                    }
                },
                onFailure = { error ->
                    _statusMessage.value = error.message ?: "No se pudo agregar la versión."
                }
            )
        }
    }

    fun deleteCustomBibleVersion(customId: String, code: String) {
        viewModelScope.launch {
            bibleJsonRepository.deleteCustomVersion(customId, code)
            _customVersions.value = bibleJsonRepository.getCustomVersions()
            if (_selectedVersionCode.value == code) {
                _selectedVersionCode.value = "RVR1960"
                loadVersionContent("RVR1960")
            }
            _statusMessage.value = "Versión $code eliminada."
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

    fun startNoteFromVerse(verse: BibleVerse, preferredVersionCode: String) {
        val actualVersion = verse.activeVersionKey(preferredVersionCode)
        _selectedNoteId.value = null
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Estudio: ${verse.reference} ($actualVersion)",
            contenido = "«${verse.textForVersion(actualVersion)}» — ${verse.reference} ($actualVersion)\n\nObservaciones:\n",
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

    fun updateTheologyQuery(query: String) {
        _theologyQuery.value = query
    }

    fun selectTheologyDivision(divisionId: String?) {
        _selectedTheologyDivisionId.value = divisionId
    }

    fun openBibleReferenceFromTheology(reference: String) {
        val parsed = BibleCatalog.parseReference(reference)
        if (parsed != null) {
            _bibleSearchQuery.value = ""
            _selectedBook.value = parsed.book
            _selectedChapter.value = parsed.chapter
            _selectedVerseNumber.value = parsed.verse
            _activeTab.value = AppTab.BIBLIA
        } else {
            _statusMessage.value = "No se pudo abrir la referencia $reference."
        }
    }

    fun startNoteFromTheology(division: TheologyDivision) {
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("${division.number}. ${division.title} — ${division.subtitle}")
            appendLine()
            appendLine("Resumen:")
            appendLine(division.summary)
            appendLine()
            appendLine("Puntos clave:")
            division.keyPoints.forEach { point ->
                appendLine("• $point")
            }
            appendLine()
            appendLine("Citas bíblicas: ${division.bibleRefs.joinToString(", ")}")
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Teología: ${division.title} (${division.subtitle})",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun updateHermeneuticsQuery(query: String) {
        _hermeneuticsQuery.value = query
    }

    fun selectHermeneuticsSection(sectionId: String?) {
        _selectedHermeneuticsSectionId.value = sectionId
    }

    fun openBibleReferenceFromHermeneutics(reference: String) {
        openBibleReferenceFromTheology(reference)
    }

    fun startNoteFromHermeneutics(section: HermeneuticsSection) {
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("${section.number}. ${section.title} — ${section.subtitle}")
            appendLine()
            appendLine("Resumen:")
            appendLine(section.summary)
            appendLine()
            appendLine("Puntos clave:")
            section.keyPoints.forEach { point ->
                appendLine("• $point")
            }
            appendLine()
            appendLine("Citas bíblicas: ${section.bibleRefs.joinToString(", ")}")
            appendLine()
            appendLine("Reflexiones y práctica:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Hermenéutica: ${section.title}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun updateHexegesisQuery(query: String) {
        _hexegesisQuery.value = query
    }

    fun selectHexegesisStep(stepId: String?) {
        _selectedHexegesisStepId.value = stepId
    }

    fun openBibleReferenceFromHexegesis(reference: String) {
        openBibleReferenceFromTheology(reference)
    }

    fun openStrongFromHexegesis(code: String) {
        openStrongWithCode(code)
    }

    fun startNoteFromHexegesis(step: HexegesisStep) {
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("${step.number}. ${step.title} — ${step.subtitle}")
            appendLine()
            appendLine("Resumen:")
            appendLine(step.summary)
            appendLine()
            appendLine("Pasos prácticos:")
            step.keyPoints.forEach { point ->
                appendLine("• $point")
            }
            appendLine()
            appendLine("Citas bíblicas: ${step.bibleRefs.joinToString(", ")}")
            appendLine()
            appendLine("Notas exegéticas del pasaje:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Hexegesis: ${step.title}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun updateDictionaryQuery(query: String) {
        _dictionaryQuery.value = query
    }

    fun selectDictionaryCategory(category: DictionaryCategory?) {
        _selectedDictionaryCategory.value = category
    }

    fun selectDictionaryLetter(letter: Char?) {
        _selectedDictionaryLetter.value = letter
    }

    fun openBibleReferenceFromDictionary(reference: String) {
        openBibleReferenceFromTheology(reference)
    }

    fun openStrongFromDictionary(code: String) {
        openStrongWithCode(code)
    }

    fun startNoteFromDictionary(entry: BibleDictionaryEntry) {
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("${entry.term} (${entry.category.label})")
            if (entry.etymology.isNotBlank()) {
                appendLine("Etimología: ${entry.etymology}")
            }
            if (!entry.strongCode.isNullOrBlank()) {
                appendLine("Código Strong: ${entry.strongCode}")
            }
            appendLine()
            appendLine("Definición:")
            appendLine(entry.definition)
            if (entry.bibleRefs.isNotEmpty()) {
                appendLine()
                appendLine("Citas bíblicas: ${entry.bibleRefs.joinToString(", ")}")
            }
            appendLine()
            appendLine("Notas personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Diccionario: ${entry.term}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    private suspend fun preloadCompareVersions(codes: List<String>) {
        val available = compareAvailableVersions.value
        val updated = _loadedCompareMaps.value.toMutableMap()
        codes.forEach { code ->
            if (code != BibleJsonRepository.FALLBACK_CODE && !updated.containsKey(code)) {
                val option = available.firstOrNull { it.code == code }
                if (option != null) {
                    updated[code] = bibleJsonRepository.loadVersion(option)
                }
            }
        }
        _loadedCompareMaps.value = updated
    }

    fun updateCompareReferenceQuery(query: String) {
        _compareReferenceQuery.value = query
        val parsed = BibleCatalog.parseReference(query)
        if (parsed != null) {
            _compareBook.value = parsed.book
            _compareChapter.value = parsed.chapter
            _compareVerse.value = parsed.verse ?: 1
        }
    }

    fun selectCompareQuickReference(reference: String) {
        _compareReferenceQuery.value = reference
        val parsed = BibleCatalog.parseReference(reference)
        if (parsed != null) {
            _compareBook.value = parsed.book
            _compareChapter.value = parsed.chapter
            _compareVerse.value = parsed.verse ?: 1
        }
    }

    fun selectCompareBook(book: String) {
        _compareBook.value = book
        _compareChapter.value = 1
        _compareVerse.value = 1
        _compareReferenceQuery.value = ""
    }

    fun selectCompareChapter(chapter: Int) {
        val maxChapters = BibleCatalog.bookSpec(_compareBook.value)?.chapterCount ?: 1
        _compareChapter.value = chapter.coerceIn(1, maxChapters)
        _compareVerse.value = 1
    }

    fun selectCompareVerse(verse: Int) {
        val maxV = compareMaxVerseInChapter.value
        _compareVerse.value = verse.coerceIn(1, maxV)
    }

    fun previousCompareVerse() {
        val currentVerse = _compareVerse.value
        if (currentVerse > 1) {
            _compareVerse.value = currentVerse - 1
            return
        }
        val currentChapter = _compareChapter.value
        if (currentChapter > 1) {
            val prevChapter = currentChapter - 1
            _compareChapter.value = prevChapter
            val book = _compareBook.value
            val fallbackMax = _fallbackBibleContent.value[book]?.get(prevChapter)?.keys?.maxOrNull() ?: 1
            _compareVerse.value = fallbackMax.coerceAtLeast(1)
        }
    }

    fun nextCompareVerse() {
        val currentVerse = _compareVerse.value
        val maxV = compareMaxVerseInChapter.value
        if (currentVerse < maxV) {
            _compareVerse.value = currentVerse + 1
            return
        }
        val book = _compareBook.value
        val maxChapters = BibleCatalog.bookSpec(book)?.chapterCount ?: 1
        val currentChapter = _compareChapter.value
        if (currentChapter < maxChapters) {
            _compareChapter.value = currentChapter + 1
            _compareVerse.value = 1
        }
    }

    fun toggleCompareVersion(code: String) {
        val current = _selectedCompareVersionCodes.value
        if (code in current) {
            if (current.size <= 2) {
                _statusMessage.value = "Selecciona al menos 2 traducciones para comparar."
                return
            }
            _selectedCompareVersionCodes.value = current.filterNot { it == code }
        } else {
            if (current.size >= 5) {
                _statusMessage.value = "Puedes comparar hasta 5 traducciones a la vez."
                return
            }
            _selectedCompareVersionCodes.value = current + code
            viewModelScope.launch {
                preloadCompareVersions(listOf(code))
            }
        }
    }

    fun setCompareViewMode(mode: CompareViewMode) {
        _compareViewMode.value = mode
    }

    fun setHighlightCompareDifferences(enabled: Boolean) {
        _highlightCompareDifferences.value = enabled
    }

    fun formatComparisonForCopy(): String {
        val ref = "${_compareBook.value} ${_compareChapter.value}:${_compareVerse.value}"
        val items = comparedTranslations.value
        return buildString {
            appendLine(ref)
            appendLine()
            items.forEach { item ->
                val lineText = item.text?.let { "«$it»" } ?: "(Sin archivo JSON local para esta versión)"
                appendLine("${item.version.code}: $lineText")
            }
        }.trimEnd()
    }

    fun startNoteFromComparison() {
        val book = _compareBook.value
        val chapter = _compareChapter.value
        val verse = _compareVerse.value
        val ref = "$book $chapter:$verse"
        val items = comparedTranslations.value
        val strongs = BibleCatalog.strongCodesFor(book, chapter, verse)

        _selectedNoteId.value = null
        val content = buildString {
            appendLine("Comparativa bíblica · $ref")
            appendLine()
            items.forEach { item ->
                appendLine("${item.version.code} (${item.version.name}):")
                appendLine(item.text?.let { "«$it»" } ?: "(Sin archivo JSON local para esta versión)")
                appendLine()
            }
            if (strongs.isNotEmpty()) {
                appendLine("Códigos Strong asociados: ${strongs.joinToString(", ")}")
                appendLine()
            }
            appendLine("Observaciones y contrastes:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Comparar: $ref",
            contenido = content,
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
