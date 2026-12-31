package com.example.ui

import android.net.Uri
import android.util.Log
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppTab
import com.example.data.BibleBookTextMap
import com.example.data.BibleCatalog
import com.example.data.BibleCommentaryCatalog
import com.example.data.BibleComparisonRepository
import com.example.data.BibleCustomEntry
import com.example.data.BibleCustomsCatalog
import com.example.data.BibleDictionaryCatalog
import com.example.data.BibleDictionaryEntry
import com.example.data.BibleDictionaryRepository
import com.example.data.BibleExtractAnalysis
import com.example.data.BibleExtractCatalog
import com.example.data.BibleJsonPreview
import com.example.data.BibleJsonRepository
import com.example.data.BibleNumerologyCatalog
import com.example.data.BibleNumerologyEntry
import com.example.data.BibleParallelsCatalog
import com.example.data.BibleTypologyCatalog
import com.example.data.ParallelVerseSuggestion
import com.example.data.ParallelsLookupResult
import com.example.data.ResolvedBibleCommentary
import com.example.data.BibleTypologyEntry
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
import com.example.data.CommentarySearchSuggestion
import com.example.data.CompareViewMode
import com.example.data.ComparedVerseTranslation
import com.example.data.ConcordanceMatch
import com.example.data.ConcordanceScopeType
import com.example.data.ConcordanceSearchMode
import com.example.data.ConcordanceSearchResult
import com.example.data.CrossReferenceCategory
import com.example.data.CrossReferenceHarmonyEntry
import com.example.data.CrossReferencesCatalog
import com.example.data.CrossReferencesRepository
import com.example.data.CustomsCategory
import com.example.data.DictionaryCategory
import com.example.data.ExtractBrowserStep
import com.example.data.ExtractBrowserUiState
import com.example.data.ExtractCardId
import com.example.data.HermeneuticsCatalog
import com.example.data.HermeneuticsSection
import com.example.data.HexegesisCatalog
import com.example.data.HexegesisStep
import com.example.data.ParsedBibleReference
import com.example.data.RevelacionRepository
import com.example.data.SearchTextUtils
import com.example.data.StrongEntry
import com.example.data.StrongLanguage
import com.example.data.StrongLexicon
import com.example.data.StudyNote
import com.example.data.SystematicTheologyCatalog
import com.example.data.Testament
import com.example.data.TheologyDivision
import com.example.data.TypologyCategory
import com.example.data.UiState
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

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

private data class BibleSearchParams(
    val sources: BibleTextSources,
    val versionCode: String,
    val book: String,
    val chapter: Int,
    val query: String
)

data class ActiveBiblePreviewState(
    val selectedVersionCode: String = "RVR1960",
    val activeMap: BibleBookTextMap = emptyMap(),
    val fallbackMap: BibleBookTextMap = emptyMap()
) {
    fun lookupVersePreview(reference: String): Pair<String, String>? {
        val parsed = BibleCatalog.parsePassageStart(reference) ?: return null
        val verseNum = parsed.verse ?: 1
        val activeText = activeMap[parsed.book]?.get(parsed.chapter)?.get(verseNum)
            ?.takeIf { it.isNotBlank() }
        if (activeText != null) return selectedVersionCode to activeText

        val fallbackText = fallbackMap[parsed.book]?.get(parsed.chapter)?.get(verseNum)
            ?.takeIf { it.isNotBlank() }
        if (fallbackText != null) return BibleJsonRepository.FALLBACK_CODE to fallbackText

        return null
    }
}

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
class RevelacionViewModel(
    private val repository: RevelacionRepository,
    private val bibleJsonRepository: BibleJsonRepository,
    private val dictionaryRepository: BibleDictionaryRepository? = null,
    private val crossReferencesRepository: CrossReferencesRepository? = null,
    comparisonRepository: BibleComparisonRepository? = null,
    private val savedStateHandle: SavedStateHandle = SavedStateHandle()
) : ViewModel() {

    private val comparisonRepo: BibleComparisonRepository =
        comparisonRepository ?: BibleComparisonRepository(bibleJsonRepository)

    private val _activeTab = MutableStateFlow(
        savedStateHandle.get<String>(STATE_ACTIVE_TAB)
            ?.let { route -> AppTab.entries.firstOrNull { it.route == route } }
            ?: AppTab.BIBLIA
    )
    val activeTab: StateFlow<AppTab> = _activeTab.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    // --- BIBLIA STATE ---
    private val _selectedVersionCode = MutableStateFlow(
        savedStateHandle.get<String>(STATE_VERSION_CODE) ?: "RVR1960"
    )
    val selectedVersionCode: StateFlow<String> = _selectedVersionCode.asStateFlow()

    private val _selectedBook = MutableStateFlow(
        savedStateHandle.get<String>(STATE_BOOK) ?: "Hebreos"
    )
    val selectedBook: StateFlow<String> = _selectedBook.asStateFlow()

    private val _selectedChapter = MutableStateFlow(
        savedStateHandle.get<Int>(STATE_CHAPTER) ?: 4
    )
    val selectedChapter: StateFlow<Int> = _selectedChapter.asStateFlow()

    private val _selectedVerseNumber = MutableStateFlow<Int?>(
        if (savedStateHandle.contains(STATE_VERSE)) {
            savedStateHandle.get<Int>(STATE_VERSE)?.takeIf { it > 0 }
        } else {
            12
        }
    )
    val selectedVerseNumber: StateFlow<Int?> = _selectedVerseNumber.asStateFlow()

    private val _bibleSearchQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_BIBLE_QUERY) ?: ""
    )
    val bibleSearchQuery: StateFlow<String> = _bibleSearchQuery.asStateFlow()

    private val _bibleVerseFontSizeSp = MutableStateFlow(
        (savedStateHandle.get<Int>(STATE_BIBLE_FONT_SIZE)
            ?: bibleJsonRepository.getBibleFontSizeSp())
            .coerceIn(
                BibleJsonRepository.MIN_BIBLE_FONT_SIZE_SP,
                BibleJsonRepository.MAX_BIBLE_FONT_SIZE_SP
            )
    )
    val bibleVerseFontSizeSp: StateFlow<Int> = _bibleVerseFontSizeSp.asStateFlow()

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

    private val _activeBibleContent: StateFlow<BibleBookTextMap> = combine(
        bibleJsonRepository.indexedVersions,
        _selectedVersionCode
    ) { indexed, code ->
        indexed[code].orEmpty()
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = emptyMap()
    )

    private val _fallbackBibleContent: StateFlow<BibleBookTextMap> =
        bibleJsonRepository.indexedVersions
            .map { indexed -> indexed[BibleJsonRepository.FALLBACK_CODE].orEmpty() }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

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

    val bibleReferenceSuggestions: StateFlow<List<String>> = combine(
        _bibleSearchQuery,
        matchedReference
    ) { query, parsedRef ->
        val trimmed = query.trim()
        if (trimmed.isEmpty() || (parsedRef != null && parsedRef.verse != null)) {
            emptyList()
        } else {
            BibleCatalog.suggestReferences(trimmed)
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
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
        BibleSearchParams(sources, versionCode, book, chapter, query)
    }.flatMapLatest { params ->
        flow {
            val trimmed = params.query.trim()
            val parsedRef = BibleCatalog.parseReference(trimmed)

            if (trimmed.isNotEmpty() && parsedRef == null) {
                if (trimmed.length >= 2) {
                    delay(WORD_SEARCH_DEBOUNCE_MILLIS)
                }
                emit(
                    bibleJsonRepository.searchVerses(
                        activeVersionCode = params.versionCode,
                        activeMap = params.sources.active,
                        fallbackMap = params.sources.fallback,
                        rawQuery = trimmed
                    )
                )
            } else {
                val targetBook = parsedRef?.book ?: params.book
                val targetChapter = parsedRef?.chapter ?: params.chapter
                val activeChapter = params.sources.active[targetBook]?.get(targetChapter).orEmpty()
                val fallbackChapter = params.sources.fallback[targetBook]?.get(targetChapter).orEmpty()
                val allVerseNumbers = (activeChapter.keys + fallbackChapter.keys).toSortedSet()

                val verses = allVerseNumbers.mapNotNull { vNum ->
                    val textByVer = linkedMapOf<String, String>()
                    activeChapter[vNum]?.takeIf { it.isNotBlank() }?.let { textByVer[params.versionCode] = it }
                    fallbackChapter[vNum]?.takeIf { it.isNotBlank() }?.let {
                        textByVer.putIfAbsent(BibleJsonRepository.FALLBACK_CODE, it)
                    }
                    if (textByVer.isEmpty()) {
                        null
                    } else {
                        BibleVerse(
                            book = targetBook,
                            chapter = targetChapter,
                            verse = vNum,
                            textByVersion = textByVer,
                            strongCodes = BibleCatalog.strongCodesFor(targetBook, targetChapter, vNum)
                        )
                    }
                }
                emit(verses)
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    // --- STRONG STATE ---
    private val _strongQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_STRONG_QUERY) ?: ""
    )
    val strongQuery: StateFlow<String> = _strongQuery.asStateFlow()

    private val _strongLanguage = MutableStateFlow<StrongLanguage?>(
        savedStateHandle.get<String>(STATE_STRONG_LANG)
            ?.let { name -> StrongLanguage.entries.firstOrNull { it.name == name } }
    )
    val strongLanguage: StateFlow<StrongLanguage?> = _strongLanguage.asStateFlow()

    val filteredStrongEntries: StateFlow<List<StrongEntry>> = combine(
        _strongQuery,
        _strongLanguage
    ) { query, lang ->
        query to lang
    }.flatMapLatest { (query, lang) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(StrongLexicon.search(query, lang))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = StrongLexicon.entries
        )

    // --- TEOLOGÍA SISTEMÁTICA STATE ---
    private val _theologyQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_THEOLOGY_QUERY) ?: ""
    )
    val theologyQuery: StateFlow<String> = _theologyQuery.asStateFlow()

    private val _selectedTheologyDivisionId = MutableStateFlow<String?>(
        savedStateHandle.get<String>(STATE_THEOLOGY_DIV)
    )
    val selectedTheologyDivisionId: StateFlow<String?> = _selectedTheologyDivisionId.asStateFlow()

    val filteredTheologyDivisions: StateFlow<List<TheologyDivision>> = combine(
        _theologyQuery,
        _selectedTheologyDivisionId
    ) { query, divisionId ->
        query to divisionId
    }.flatMapLatest { (query, divisionId) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(SystematicTheologyCatalog.filter(query, divisionId))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = SystematicTheologyCatalog.divisions
        )

    // --- HERMENÉUTICA STATE ---
    private val _hermeneuticsQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_HERMENEUTICS_QUERY) ?: ""
    )
    val hermeneuticsQuery: StateFlow<String> = _hermeneuticsQuery.asStateFlow()

    private val _selectedHermeneuticsSectionId = MutableStateFlow<String?>(
        savedStateHandle.get<String>(STATE_HERMENEUTICS_SEC)
    )
    val selectedHermeneuticsSectionId: StateFlow<String?> = _selectedHermeneuticsSectionId.asStateFlow()

    val filteredHermeneuticsSections: StateFlow<List<HermeneuticsSection>> = combine(
        _hermeneuticsQuery,
        _selectedHermeneuticsSectionId
    ) { query, sectionId ->
        query to sectionId
    }.flatMapLatest { (query, sectionId) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(HermeneuticsCatalog.filter(query, sectionId))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HermeneuticsCatalog.sections
        )

    // --- HEXEGESIS STATE ---
    private val _hexegesisQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_HEXEGESIS_QUERY) ?: ""
    )
    val hexegesisQuery: StateFlow<String> = _hexegesisQuery.asStateFlow()

    private val _selectedHexegesisStepId = MutableStateFlow<String?>(
        savedStateHandle.get<String>(STATE_HEXEGESIS_STEP)
    )
    val selectedHexegesisStepId: StateFlow<String?> = _selectedHexegesisStepId.asStateFlow()

    val filteredHexegesisSteps: StateFlow<List<HexegesisStep>> = combine(
        _hexegesisQuery,
        _selectedHexegesisStepId
    ) { query, stepId ->
        query to stepId
    }.flatMapLatest { (query, stepId) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(HexegesisCatalog.filter(query, stepId))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = HexegesisCatalog.steps
        )

    // --- DICCIONARIO BIBLICO STATE ---
    private val _allDictionaryEntries = MutableStateFlow(
        BibleDictionaryCatalog.defaultEntries.sortedBy { BibleDictionaryCatalog.normalizeForSearch(it.term) }
    )
    private val _dictionaryQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_DICT_QUERY) ?: ""
    )
    val dictionaryQuery: StateFlow<String> = _dictionaryQuery.asStateFlow()

    private val _selectedDictionaryCategory = MutableStateFlow<DictionaryCategory?>(
        savedStateHandle.get<String>(STATE_DICT_CAT)
            ?.let { name -> DictionaryCategory.entries.firstOrNull { it.name == name } }
    )
    val selectedDictionaryCategory: StateFlow<DictionaryCategory?> = _selectedDictionaryCategory.asStateFlow()

    private val _selectedDictionaryLetter = MutableStateFlow<Char?>(
        savedStateHandle.get<String>(STATE_DICT_LETTER)?.firstOrNull()
    )
    val selectedDictionaryLetter: StateFlow<Char?> = _selectedDictionaryLetter.asStateFlow()

    val availableDictionaryLetters: StateFlow<Set<Char>> = combine(
        _allDictionaryEntries,
        _selectedDictionaryCategory
    ) { entries, category ->
        entries
            .filter { category == null || it.category == category }
            .mapNotNull { BibleDictionaryCatalog.initialLetter(it.term) }
            .toSet()
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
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
        Quadruple(entries, query, category, letter)
    }.flatMapLatest { (entries, query, category, letter) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(BibleDictionaryCatalog.filter(entries, query, category, letter))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleDictionaryCatalog.defaultEntries.sortedBy {
                BibleDictionaryCatalog.normalizeForSearch(it.term)
            }
        )

    // --- COMPARAR VERSICULO STATE ---
    private val _compareReferenceQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_COMPARE_QUERY) ?: "Hebreos 4:12"
    )
    val compareReferenceQuery: StateFlow<String> = _compareReferenceQuery.asStateFlow()

    private val _compareBook = MutableStateFlow(
        savedStateHandle.get<String>(STATE_COMPARE_BOOK) ?: "Hebreos"
    )
    val compareBook: StateFlow<String> = _compareBook.asStateFlow()

    private val _compareChapter = MutableStateFlow(
        savedStateHandle.get<Int>(STATE_COMPARE_CHAPTER) ?: 4
    )
    val compareChapter: StateFlow<Int> = _compareChapter.asStateFlow()

    private val _compareVerse = MutableStateFlow(
        savedStateHandle.get<Int>(STATE_COMPARE_VERSE) ?: 12
    )
    val compareVerse: StateFlow<Int> = _compareVerse.asStateFlow()

    private val _selectedCompareVersionCodes = MutableStateFlow(
        savedStateHandle.get<ArrayList<String>>(STATE_COMPARE_VERSIONS)?.toList()
            ?: listOf("RVR1960", "RVR1909", "LBLA")
    )
    val selectedCompareVersionCodes: StateFlow<List<String>> = _selectedCompareVersionCodes.asStateFlow()

    private val _compareViewMode = MutableStateFlow(
        savedStateHandle.get<String>(STATE_COMPARE_MODE)
            ?.let { name -> CompareViewMode.entries.firstOrNull { it.name == name } }
            ?: CompareViewMode.STACKED
    )
    val compareViewMode: StateFlow<CompareViewMode> = _compareViewMode.asStateFlow()

    private val _highlightCompareDifferences = MutableStateFlow(
        savedStateHandle.get<Boolean>(STATE_COMPARE_HIGHLIGHT) ?: false
    )
    val highlightCompareDifferences: StateFlow<Boolean> = _highlightCompareDifferences.asStateFlow()

    private val _loadingCompareChapterKeys = MutableStateFlow<Set<String>>(emptySet())
    private val attemptedRemoteSyncKeys = ConcurrentHashMap.newKeySet<String>()
    private val _unifiedIndexReady = MutableStateFlow(false)

    val compareLoadedVerseCounts: StateFlow<Map<String, Int>> =
        comparisonRepo.indexedVersions
            .map { indexed ->
                indexed.mapValues { (_, bookMap) ->
                    bookMap.values.sumOf { chapters ->
                        chapters.values.sumOf { verses -> verses.size }
                    }
                }
            }
            .flowOn(Dispatchers.Default)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyMap()
            )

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
        comparisonRepo.indexedVersions
    ) { book, chapter, indexedMaps ->
        comparisonRepo.chapterVerseCount(indexedMaps, book, chapter)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = BibleCatalog.verseCount("Hebreos", 4)
    )

    val canGoPreviousCompareVerse: StateFlow<Boolean> = combine(
        _compareBook,
        _compareChapter,
        _compareVerse
    ) { book, chapter, verse ->
        BibleCatalog.previousReference(book, chapter, verse) != null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = true
    )

    val canGoNextCompareVerse: StateFlow<Boolean> = combine(
        _compareBook,
        _compareChapter,
        _compareVerse,
        compareMaxVerseInChapter
    ) { book, chapter, verse, maxV ->
        BibleCatalog.nextReference(book, chapter, verse, maxV) != null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = true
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
        comparisonRepo.indexedVersions,
        _loadingCompareChapterKeys
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val available = values[0] as List<BibleVersionOption>
        @Suppress("UNCHECKED_CAST")
        val selectedCodes = values[1] as List<String>
        val book = values[2] as String
        val chapter = values[3] as Int
        val verse = values[4] as Int
        @Suppress("UNCHECKED_CAST")
        val indexedMaps = values[5] as Map<String, BibleBookTextMap>
        @Suppress("UNCHECKED_CAST")
        val loadingKeys = values[6] as Set<String>

        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        selectedCodes.mapNotNull { code ->
            val option = available.firstOrNull { it.code == code } ?: return@mapNotNull null
            val text = comparisonRepo.lookupVerse(indexedMaps, code, canonicalBook, chapter, verse)
            val syncKey = "$code|$canonicalBook|$chapter"
            val isLoading = text == null && syncKey in loadingKeys

            ComparedVerseTranslation(
                version = option,
                text = text,
                isMissingLocalFile = text == null && !isLoading,
                isLoading = isLoading
            )
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val compareReferenceSuggestions: StateFlow<List<String>> = combine(
        _compareReferenceQuery,
        _compareBook,
        _compareChapter,
        _compareVerse
    ) { query, book, chapter, verse ->
        val trimmed = query.trim()
        val activeFormatted = "$book $chapter:$verse"
        if (trimmed.isEmpty() || trimmed.equals(activeFormatted, ignoreCase = true)) {
            emptyList()
        } else {
            val suggestions = BibleCatalog.suggestReferences(trimmed)
            if (suggestions.size == 1 && suggestions.first().equals(activeFormatted, ignoreCase = true)) {
                emptyList()
            } else {
                suggestions
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    // --- REFERENCIAS CRUZADAS ARMONIAS STATE ---
    private val _allCrossRefEntries = MutableStateFlow(CrossReferencesCatalog.defaultEntries)
    private val _crossRefQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CROSSREF_QUERY) ?: ""
    )
    val crossRefQuery: StateFlow<String> = _crossRefQuery.asStateFlow()

    private val _selectedCrossRefCategory = MutableStateFlow<CrossReferenceCategory?>(
        savedStateHandle.get<String>(STATE_CROSSREF_CAT)
            ?.let { name -> CrossReferenceCategory.entries.firstOrNull { it.name == name } }
    )
    val selectedCrossRefCategory: StateFlow<CrossReferenceCategory?> = _selectedCrossRefCategory.asStateFlow()

    val filteredCrossRefEntries: StateFlow<List<CrossReferenceHarmonyEntry>> = combine(
        _allCrossRefEntries,
        _crossRefQuery,
        _selectedCrossRefCategory
    ) { entries, query, category ->
        Triple(entries, query, category)
    }.flatMapLatest { (entries, query, category) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(CrossReferencesCatalog.filter(entries, query, category))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = CrossReferencesCatalog.defaultEntries
        )

    // --- TIPOS Y ANTITIPOS DE LA BIBLIA STATE ---
    private val _typologyQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_TYPOLOGY_QUERY) ?: ""
    )
    val typologyQuery: StateFlow<String> = _typologyQuery.asStateFlow()

    private val _selectedTypologyCategory = MutableStateFlow<TypologyCategory?>(
        savedStateHandle.get<String>(STATE_TYPOLOGY_CAT)
            ?.let { name -> TypologyCategory.entries.firstOrNull { it.name == name } }
    )
    val selectedTypologyCategory: StateFlow<TypologyCategory?> = _selectedTypologyCategory.asStateFlow()

    val filteredTypologyEntries: StateFlow<List<BibleTypologyEntry>> = combine(
        _typologyQuery,
        _selectedTypologyCategory
    ) { query, category ->
        query to category
    }.flatMapLatest { (query, category) ->
        flow {
            if (query.trim().length >= 3) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(BibleTypologyCatalog.filter(query, category))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleTypologyCatalog.entries
        )

    // --- NUMEROLOGÍA BÍBLICA STATE ---
    private val _numerologyQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_NUMEROLOGY_QUERY) ?: ""
    )
    val numerologyQuery: StateFlow<String> = _numerologyQuery.asStateFlow()

    val filteredNumerologyEntries: StateFlow<List<BibleNumerologyEntry>> = _numerologyQuery
        .flatMapLatest { query ->
            flow {
                emit(BibleNumerologyCatalog.filter(query))
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleNumerologyCatalog.entries
        )

    val activeBiblePreviewState: StateFlow<ActiveBiblePreviewState> = combine(
        _selectedVersionCode,
        _activeBibleContent,
        _fallbackBibleContent
    ) { versionCode, activeMap, fallbackMap ->
        ActiveBiblePreviewState(
            selectedVersionCode = versionCode,
            activeMap = activeMap,
            fallbackMap = fallbackMap
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = ActiveBiblePreviewState()
    )

    // --- COMENTARIOS BÍBLICOS STATE ---
    private val _commentaryQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_COMMENTARY_QUERY) ?: ""
    )
    val commentaryQuery: StateFlow<String> = _commentaryQuery.asStateFlow()

    private val resolvedCommentaries: StateFlow<List<ResolvedBibleCommentary>> = activeBiblePreviewState
        .map { previewState -> BibleCommentaryCatalog.resolveEntries(previewState) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCommentaryCatalog.resolveEntries(ActiveBiblePreviewState())
        )

    val commentaryKeywordChips: StateFlow<List<String>> = resolvedCommentaries
        .map { entries -> BibleCommentaryCatalog.extractKeywordChips(entries) }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCommentaryCatalog.extractKeywordChips(
                BibleCommentaryCatalog.resolveEntries(ActiveBiblePreviewState())
            )
        )

    val commentarySuggestions: StateFlow<List<CommentarySearchSuggestion>> = combine(
        resolvedCommentaries,
        _commentaryQuery
    ) { entries, query ->
        entries to query
    }.flatMapLatest { (entries, query) ->
        flow {
            if (query.trim().isEmpty()) {
                emit(emptyList())
            } else {
                emit(BibleCommentaryCatalog.buildSmartSuggestions(entries, query))
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val filteredCommentaries: StateFlow<List<ResolvedBibleCommentary>> = combine(
        resolvedCommentaries,
        activeBiblePreviewState,
        _commentaryQuery
    ) { entries, previewState, query ->
        Triple(entries, previewState, query)
    }.flatMapLatest { (entries, previewState, query) ->
        flow {
            val trimmed = query.trim()
            if (trimmed.length >= 3 && BibleCatalog.parseReference(trimmed) == null) {
                delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            }
            val curated = BibleCommentaryCatalog.filter(entries, trimmed)
            if (curated.isNotEmpty() || trimmed.isEmpty()) {
                emit(curated)
            } else {
                val parsedRef = BibleCatalog.parseReference(trimmed)
                val dynamic = parsedRef?.let {
                    BibleCommentaryCatalog.buildDynamicReferenceFallback(it, previewState)
                }
                emit(if (dynamic != null) listOf(dynamic) else emptyList())
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCommentaryCatalog.resolveEntries(ActiveBiblePreviewState())
        )

    // --- USOS Y COSTUMBRES STATE ---
    private val _customsQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CUSTOMS_QUERY) ?: ""
    )
    val customsQuery: StateFlow<String> = _customsQuery.asStateFlow()

    private val _selectedCustomsCategory = MutableStateFlow<CustomsCategory?>(
        savedStateHandle.get<String>(STATE_CUSTOMS_CAT)
            ?.let { name -> CustomsCategory.entries.firstOrNull { it.name == name } }
    )
    val selectedCustomsCategory: StateFlow<CustomsCategory?> = _selectedCustomsCategory.asStateFlow()

    val filteredCustomsEntries: StateFlow<List<BibleCustomEntry>> = combine(
        _customsQuery,
        _selectedCustomsCategory
    ) { query, category ->
        query to category
    }.flatMapLatest { (query, category) ->
        flow {
            if (query.trim().length >= 2) delay(MODULE_SEARCH_DEBOUNCE_MILLIS)
            emit(BibleCustomsCatalog.filter(query, category))
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = BibleCustomsCatalog.entries
        )

    // --- CONCORDANCIA BÍBLICA STATE ---
    private val _concordanceQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CONCORDANCE_QUERY) ?: ""
    )
    val concordanceQuery: StateFlow<String> = _concordanceQuery.asStateFlow()

    private val _concordanceMode = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CONCORDANCE_MODE)
            ?.let { name -> ConcordanceSearchMode.entries.firstOrNull { it.name == name } }
            ?: ConcordanceSearchMode.ANY_WORD
    )
    val concordanceMode: StateFlow<ConcordanceSearchMode> = _concordanceMode.asStateFlow()

    private val _concordanceScopeType = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CONCORDANCE_SCOPE_TYPE)
            ?.let { name -> ConcordanceScopeType.entries.firstOrNull { it.name == name } }
            ?: ConcordanceScopeType.ALL
    )
    val concordanceScopeType: StateFlow<ConcordanceScopeType> = _concordanceScopeType.asStateFlow()

    private val _concordanceScopeBook = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CONCORDANCE_SCOPE_BOOK) ?: "Hebreos"
    )
    val concordanceScopeBook: StateFlow<String> = _concordanceScopeBook.asStateFlow()

    private val _concordanceVersionCode = MutableStateFlow(
        savedStateHandle.get<String>(STATE_CONCORDANCE_VERSION) ?: _selectedVersionCode.value
    )
    val concordanceVersionCode: StateFlow<String> = _concordanceVersionCode.asStateFlow()

    val concordanceSearchResult: StateFlow<ConcordanceSearchResult> = combine(
        bibleJsonRepository.indexedVersions,
        _concordanceVersionCode,
        _concordanceQuery,
        _concordanceMode,
        _concordanceScopeType,
        _concordanceScopeBook
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val indexed = values[0] as Map<String, BibleBookTextMap>
        val versionCode = values[1] as String
        val query = values[2] as String
        val mode = values[3] as ConcordanceSearchMode
        val scopeType = values[4] as ConcordanceScopeType
        val scopeBook = values[5] as String
        Triple(indexed, versionCode, Triple(query, mode, scopeType to scopeBook))
    }.flatMapLatest { (indexed, versionCode, params) ->
        val (query, mode, scopePair) = params
        val (scopeType, scopeBook) = scopePair
        flow {
            val trimmed = query.trim()
            if (trimmed.isEmpty()) {
                emit(ConcordanceSearchResult())
            } else {
                if (trimmed.length >= 2) {
                    delay(WORD_SEARCH_DEBOUNCE_MILLIS)
                }
                emit(
                    bibleJsonRepository.searchConcordance(
                        activeVersionCode = versionCode,
                        activeMap = indexed[versionCode].orEmpty(),
                        fallbackMap = indexed[BibleJsonRepository.FALLBACK_CODE].orEmpty(),
                        rawQuery = trimmed,
                        mode = mode,
                        scopeType = scopeType,
                        scopeBook = scopeBook
                    )
                )
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ConcordanceSearchResult()
        )

    // --- EXTRAER STATE ---
    private val _extractQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_EXTRACT_QUERY) ?: ""
    )
    val extractQuery: StateFlow<String> = _extractQuery.asStateFlow()

    private val _selectedExtractRef = MutableStateFlow<ParsedBibleReference?>(
        savedStateHandle.get<String>(STATE_EXTRACT_REF)
            ?.takeIf { it.isNotBlank() }
            ?.let { BibleCatalog.parsePassageStart(it) ?: BibleCatalog.parseReference(it) }
    )

    private val _expandedExtractCards = MutableStateFlow<Set<ExtractCardId>>(
        savedStateHandle.get<ArrayList<String>>(STATE_EXTRACT_EXPANDED)
            ?.mapNotNull { name -> ExtractCardId.entries.firstOrNull { it.name == name } }
            ?.toSet()
            ?: emptySet()
    )
    val expandedExtractCards: StateFlow<Set<ExtractCardId>> = _expandedExtractCards.asStateFlow()

    val extractSuggestions: StateFlow<List<String>> = combine(
        _extractQuery,
        _selectedExtractRef
    ) { query, selectedRef ->
        val trimmed = query.trim()
        if (trimmed.isEmpty()) {
            emptyList()
        } else {
            val activeFormatted = selectedRef?.let { ref ->
                val maxV = BibleCatalog.verseCount(ref.book, ref.chapter)
                val v = (ref.verse ?: 1).coerceIn(1, maxV)
                "${ref.book} ${ref.chapter}:$v"
            }
            if (activeFormatted != null && trimmed.equals(activeFormatted, ignoreCase = true)) {
                emptyList()
            } else {
                val suggestions = BibleExtractCatalog.suggestReferences(trimmed)
                if (activeFormatted != null && suggestions.size == 1 && suggestions.first().equals(activeFormatted, ignoreCase = true)) {
                    emptyList()
                } else {
                    suggestions
                }
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val extractAnalysis: StateFlow<BibleExtractAnalysis?> = combine(
        _selectedExtractRef,
        _selectedVersionCode,
        compareAvailableVersions,
        comparisonRepo.indexedVersions,
        _loadingCompareChapterKeys,
        _allCrossRefEntries
    ) { values ->
        val selectedRef = values[0] as? ParsedBibleReference ?: return@combine null
        val preferredCode = values[1] as String
        @Suppress("UNCHECKED_CAST")
        val available = values[2] as List<BibleVersionOption>
        @Suppress("UNCHECKED_CAST")
        val indexedMaps = values[3] as Map<String, BibleBookTextMap>
        @Suppress("UNCHECKED_CAST")
        val loadingKeys = values[4] as Set<String>
        @Suppress("UNCHECKED_CAST")
        val crossRefs = values[5] as List<CrossReferenceHarmonyEntry>

        BibleExtractCatalog.buildAnalysis(
            targetRef = selectedRef,
            preferredVersionCode = preferredCode,
            availableVersions = available,
            indexedMaps = indexedMaps,
            loadingChapterKeys = loadingKeys,
            crossRefEntries = crossRefs
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
        )

    private val _extractBrowserExpanded = MutableStateFlow(
        savedStateHandle.get<Boolean>(STATE_EXTRACT_BROWSER_EXPANDED) ?: false
    )
    private val _extractBrowserStep = MutableStateFlow(
        savedStateHandle.get<String>(STATE_EXTRACT_BROWSER_STEP)
            ?.let { name -> ExtractBrowserStep.entries.firstOrNull { it.name == name } }
            ?: ExtractBrowserStep.BOOKS
    )
    private val _extractBrowserTestament = MutableStateFlow<Testament?>(
        savedStateHandle.get<String>(STATE_EXTRACT_BROWSER_TESTAMENT)
            ?.let { name -> Testament.entries.firstOrNull { it.name == name } }
    )
    private val _extractBrowserBookFilter = MutableStateFlow(
        savedStateHandle.get<String>(STATE_EXTRACT_BROWSER_BOOK_FILTER) ?: ""
    )
    private val _extractBrowserBook = MutableStateFlow<String?>(
        savedStateHandle.get<String>(STATE_EXTRACT_BROWSER_BOOK)
            ?: _selectedExtractRef.value?.book
    )
    private val _extractBrowserChapter = MutableStateFlow<Int?>(
        savedStateHandle.get<Int>(STATE_EXTRACT_BROWSER_CHAPTER)?.takeIf { it > 0 }
            ?: _selectedExtractRef.value?.chapter
    )
    private val _extractBrowserShowPreviews = MutableStateFlow(
        savedStateHandle.get<Boolean>(STATE_EXTRACT_BROWSER_PREVIEWS) ?: true
    )

    val extractBrowserState: StateFlow<ExtractBrowserUiState> = combine(
        _extractBrowserExpanded,
        _extractBrowserStep,
        _extractBrowserTestament,
        _extractBrowserBookFilter,
        _extractBrowserBook,
        _extractBrowserChapter,
        _extractBrowserShowPreviews,
        _selectedExtractRef,
        _selectedVersionCode,
        comparisonRepo.indexedVersions
    ) { values ->
        val isExpanded = values[0] as Boolean
        val step = values[1] as ExtractBrowserStep
        val testament = values[2] as? Testament
        val bookFilter = values[3] as String
        val book = values[4] as? String
        val chapter = values[5] as? Int
        val showPreviews = values[6] as Boolean
        val selectedRef = values[7] as? ParsedBibleReference
        val preferredVersion = values[8] as String
        @Suppress("UNCHECKED_CAST")
        val indexedMaps = values[9] as Map<String, BibleBookTextMap>

        val chapterVerses = if (book != null && chapter != null) {
            BibleExtractCatalog.buildChapterVerseItems(
                book = book,
                chapter = chapter,
                preferredVersionCode = preferredVersion,
                indexedMaps = indexedMaps
            )
        } else {
            emptyList()
        }

        val activeVerseInCurrentChapter = if (
            selectedRef != null &&
            book != null &&
            chapter != null &&
            selectedRef.book == book &&
            selectedRef.chapter == chapter
        ) {
            selectedRef.verse ?: 1
        } else {
            null
        }

        ExtractBrowserUiState(
            isExpanded = isExpanded,
            step = step,
            testamentFilter = testament,
            bookFilterQuery = bookFilter,
            selectedBook = book,
            selectedChapter = chapter,
            selectedVerse = activeVerseInCurrentChapter,
            showVersePreviews = showPreviews,
            chapterVerses = chapterVerses
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = ExtractBrowserUiState()
        )

    // --- PARALELOS STATE ---
    private val _parallelsQuery = MutableStateFlow(
        savedStateHandle.get<String>(STATE_PARALLELS_QUERY) ?: ""
    )
    val parallelsQuery: StateFlow<String> = _parallelsQuery.asStateFlow()

    private val _selectedParallelsRefInput = MutableStateFlow<String?>(
        savedStateHandle.get<String>(STATE_PARALLELS_REF)?.takeIf { it.isNotBlank() }
    )

    val parallelsSuggestions: StateFlow<List<ParallelVerseSuggestion>> = combine(
        _parallelsQuery,
        _selectedParallelsRefInput,
        _selectedVersionCode,
        comparisonRepo.indexedVersions,
        _allCrossRefEntries
    ) { query, selectedInput, versionCode, indexedMaps, crossRefs ->
        ParallelsSearchParams(
            query = query,
            selectedInput = selectedInput,
            versionCode = versionCode,
            indexedMaps = indexedMaps,
            crossRefs = crossRefs
        )
    }.flatMapLatest { params ->
        flow {
            val trimmed = params.query.trim()
            if (trimmed.isEmpty()) {
                emit(emptyList())
            } else {
                val activeSelected = params.selectedInput?.trim()
                if (activeSelected != null && trimmed.equals(activeSelected, ignoreCase = true)) {
                    emit(emptyList())
                } else {
                    if (trimmed.length >= 2) {
                        delay(PARALLELS_DEBOUNCE_MILLIS)
                    }
                    emit(
                        BibleParallelsCatalog.suggestVerseMatches(
                            rawQuery = trimmed,
                            preferredVersionCode = params.versionCode,
                            indexedMaps = params.indexedMaps,
                            crossRefEntries = params.crossRefs
                        )
                    )
                }
            }
        }
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = emptyList()
        )

    val parallelsLookupResult: StateFlow<ParallelsLookupResult?> = combine(
        _selectedParallelsRefInput,
        _selectedVersionCode,
        comparisonRepo.indexedVersions,
        _allCrossRefEntries
    ) { selectedInput, versionCode, indexedMaps, crossRefs ->
        val refInput = selectedInput?.trim()?.takeIf { it.isNotEmpty() } ?: return@combine null
        BibleParallelsCatalog.buildParallelsLookup(
            referenceInput = refInput,
            preferredVersionCode = versionCode,
            indexedMaps = indexedMaps,
            crossRefEntries = crossRefs
        )
    }
        .flowOn(Dispatchers.Default)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
            initialValue = null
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
            _isBibleLoading.value = true
            val custom = bibleJsonRepository.getCustomVersions()
            _customVersions.value = custom
            val allToIndex = (BibleCatalog.defaultVersions + rvr1909CompareOption + custom)
                .distinctBy { it.code }
            comparisonRepo.ensureLoaded(allToIndex)
            val fullRvr = bibleJsonRepository.indexedVersions.value[BibleJsonRepository.FALLBACK_CODE].orEmpty()
            if (fullRvr.size >= 60) {
                _bibleDownloadState.value = BibleDownloadState.Ready
            } else {
                startFullBibleDownload()
            }
            _isBibleLoading.value = false
            _unifiedIndexReady.value = true
        }
        viewModelScope.launch {
            combine(
                _unifiedIndexReady,
                _compareBook,
                _compareChapter,
                _selectedCompareVersionCodes,
                compareAvailableVersions
            ) { ready, book, chapter, selectedCodes, available ->
                if (!ready) return@combine
                syncMissingCompareChapters(book, chapter, selectedCodes, available)
            }.collect {}
        }
        viewModelScope.launch {
            combine(
                _unifiedIndexReady,
                _selectedExtractRef,
                compareAvailableVersions
            ) { ready, extractRef, available ->
                if (!ready || extractRef == null) return@combine
                syncMissingCompareChapters(
                    book = extractRef.book,
                    chapter = extractRef.chapter,
                    selectedCodes = available.map { it.code },
                    available = available
                )
            }.collect {}
        }
        viewModelScope.launch {
            combine(
                _unifiedIndexReady,
                _extractBrowserBook,
                _extractBrowserChapter,
                _selectedVersionCode,
                compareAvailableVersions
            ) { ready, book, chapter, activeCode, available ->
                if (!ready || book.isNullOrBlank() || chapter == null) return@combine
                syncMissingCompareChapters(
                    book = book,
                    chapter = chapter,
                    selectedCodes = listOf(activeCode),
                    available = available
                )
            }.collect {}
        }
        viewModelScope.launch {
            combine(
                _unifiedIndexReady,
                parallelsLookupResult,
                _selectedVersionCode,
                compareAvailableVersions
            ) { ready, lookup, activeCode, available ->
                if (!ready || lookup == null || lookup.hasInvalidFormat) return@combine
                syncMissingCompareChapters(
                    book = lookup.selectedBook,
                    chapter = lookup.selectedChapter,
                    selectedCodes = listOf(activeCode),
                    available = available
                )
                lookup.parallels.forEach { p ->
                    syncMissingCompareChapters(
                        book = p.book,
                        chapter = p.chapter,
                        selectedCodes = listOf(activeCode),
                        available = available
                    )
                }
            }.collect {}
        }
        dictionaryRepository?.let { dictRepo ->
            viewModelScope.launch {
                _allDictionaryEntries.value = dictRepo.loadEntries()
            }
        }
        crossReferencesRepository?.let { crossRepo ->
            viewModelScope.launch {
                _allCrossRefEntries.value = crossRepo.loadEntries()
            }
        }
    }

    private fun syncMissingCompareChapters(
        book: String,
        chapter: Int,
        selectedCodes: List<String>,
        available: List<BibleVersionOption>
    ) {
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        val currentIndexed = bibleJsonRepository.indexedVersions.value

        selectedCodes.forEach { code ->
            val option = available.firstOrNull { it.code == code } ?: return@forEach
            if (!comparisonRepo.supportsRemoteSync(code)) return@forEach
            val existingChapter = currentIndexed[code]?.get(canonicalBook)?.get(chapter)
            if (!existingChapter.isNullOrEmpty()) return@forEach

            val syncKey = "$code|$canonicalBook|$chapter"
            if (!attemptedRemoteSyncKeys.add(syncKey)) return@forEach

            viewModelScope.launch {
                _loadingCompareChapterKeys.update { it + syncKey }
                try {
                    comparisonRepo.syncMissingChapter(option, canonicalBook, chapter)
                } finally {
                    _loadingCompareChapterKeys.update { it - syncKey }
                }
            }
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
            onSuccess = {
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
        savedStateHandle[STATE_ACTIVE_TAB] = tab.route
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
        savedStateHandle[STATE_VERSION_CODE] = code
        viewModelScope.launch {
            loadVersionContent(code)
        }
    }

    private suspend fun loadVersionContent(code: String) {
        _isBibleLoading.value = true
        val versions = BibleCatalog.defaultVersions + rvr1909CompareOption + _customVersions.value
        val option = versions.firstOrNull { it.code == code } ?: BibleCatalog.defaultVersions.first()
        bibleJsonRepository.loadVersion(option)
        _isBibleLoading.value = false
    }

    fun selectBook(book: String) {
        val canonical = BibleCatalog.normalizeBookName(book) ?: book
        _selectedBook.value = canonical
        _selectedChapter.value = 1
        _selectedVerseNumber.value = 1
        savedStateHandle[STATE_BOOK] = canonical
        savedStateHandle[STATE_CHAPTER] = 1
        savedStateHandle[STATE_VERSE] = 1
    }

    fun selectChapter(chapter: Int) {
        val maxChapters = BibleCatalog.bookSpec(_selectedBook.value)?.chapterCount ?: 1
        val safeChapter = chapter.coerceIn(1, maxChapters)
        _selectedChapter.value = safeChapter
        _selectedVerseNumber.value = 1
        savedStateHandle[STATE_CHAPTER] = safeChapter
        savedStateHandle[STATE_VERSE] = 1
    }

    fun selectVerse(verseNumber: Int?) {
        _selectedVerseNumber.value = verseNumber
        savedStateHandle[STATE_VERSE] = verseNumber ?: -1
    }

    fun decreaseBibleVerseFontSize() {
        updateBibleVerseFontSize(
            _bibleVerseFontSizeSp.value - BibleJsonRepository.STEP_BIBLE_FONT_SIZE_SP
        )
    }

    fun increaseBibleVerseFontSize() {
        updateBibleVerseFontSize(
            _bibleVerseFontSizeSp.value + BibleJsonRepository.STEP_BIBLE_FONT_SIZE_SP
        )
    }

    private fun updateBibleVerseFontSize(targetSp: Int) {
        val clamped = targetSp.coerceIn(
            BibleJsonRepository.MIN_BIBLE_FONT_SIZE_SP,
            BibleJsonRepository.MAX_BIBLE_FONT_SIZE_SP
        )
        if (clamped == _bibleVerseFontSizeSp.value) return
        _bibleVerseFontSizeSp.value = clamped
        savedStateHandle[STATE_BIBLE_FONT_SIZE] = clamped
        bibleJsonRepository.setBibleFontSizeSp(clamped)
    }

    fun updateBibleSearch(query: String) {
        _bibleSearchQuery.value = query
        savedStateHandle[STATE_BIBLE_QUERY] = query
        val parsedRef = BibleCatalog.parseReference(query)
        if (parsedRef != null) {
            _selectedBook.value = parsedRef.book
            _selectedChapter.value = parsedRef.chapter
            _selectedVerseNumber.value = parsedRef.verse
            savedStateHandle[STATE_BOOK] = parsedRef.book
            savedStateHandle[STATE_CHAPTER] = parsedRef.chapter
            savedStateHandle[STATE_VERSE] = parsedRef.verse ?: -1
        }
    }

    fun selectBibleReferenceSuggestion(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference) ?: return
        _selectedBook.value = parsed.book
        _selectedChapter.value = parsed.chapter
        _selectedVerseNumber.value = parsed.verse ?: 1
        _bibleSearchQuery.value = ""
        savedStateHandle[STATE_BOOK] = parsed.book
        savedStateHandle[STATE_CHAPTER] = parsed.chapter
        savedStateHandle[STATE_VERSE] = parsed.verse ?: 1
        savedStateHandle[STATE_BIBLE_QUERY] = ""
    }

    fun confirmBibleSearch() {
        val parsed = BibleCatalog.parseReference(_bibleSearchQuery.value)
        if (parsed != null) {
            val targetVerse = parsed.verse ?: 1
            _selectedBook.value = parsed.book
            _selectedChapter.value = parsed.chapter
            _selectedVerseNumber.value = targetVerse
            savedStateHandle[STATE_BOOK] = parsed.book
            savedStateHandle[STATE_CHAPTER] = parsed.chapter
            savedStateHandle[STATE_VERSE] = targetVerse
        }
    }

    fun openSearchResult(verse: BibleVerse) {
        _selectedBook.value = verse.book
        _selectedChapter.value = verse.chapter
        _selectedVerseNumber.value = verse.verse
        _bibleSearchQuery.value = ""
        savedStateHandle[STATE_BOOK] = verse.book
        savedStateHandle[STATE_CHAPTER] = verse.chapter
        savedStateHandle[STATE_VERSE] = verse.verse
        savedStateHandle[STATE_BIBLE_QUERY] = ""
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
                    savedStateHandle[STATE_VERSION_CODE] = newOption.code
                    loadVersionContent(newOption.code)
                    val currentSelectedCompare = _selectedCompareVersionCodes.value
                    if (newOption.code !in currentSelectedCompare && currentSelectedCompare.size < 5) {
                        val nextCompare = currentSelectedCompare + newOption.code
                        _selectedCompareVersionCodes.value = nextCompare
                        savedStateHandle[STATE_COMPARE_VERSIONS] = ArrayList(nextCompare)
                    }
                    _statusMessage.value = if (!rawJson.isNullOrBlank()) {
                        "Versión ${newOption.code} importada y guardada en la base local."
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
            val updatedCustom = bibleJsonRepository.getCustomVersions()
            _customVersions.value = updatedCustom
            val remainingAvailable = (BibleCatalog.defaultVersions + rvr1909CompareOption + updatedCustom)
                .map { it.code }
                .toSet()
            _selectedCompareVersionCodes.update { selected ->
                val filtered = selected.filter { it in remainingAvailable }
                val next = if (filtered.size >= 2) {
                    filtered
                } else {
                    (filtered + listOf("RVR1960", "RVR1909", "LBLA")).distinct().take(3)
                }
                savedStateHandle[STATE_COMPARE_VERSIONS] = ArrayList(next)
                next
            }
            comparisonRepo.ensureLoaded(BibleCatalog.defaultVersions + rvr1909CompareOption + updatedCustom)
            if (_selectedVersionCode.value == code) {
                _selectedVersionCode.value = "RVR1960"
                savedStateHandle[STATE_VERSION_CODE] = "RVR1960"
                loadVersionContent("RVR1960")
            }
            _statusMessage.value = "Versión $code eliminada."
        }
    }

    fun openStrongWithCode(code: String) {
        _strongLanguage.value = null
        _strongQuery.value = code
        savedStateHandle[STATE_STRONG_LANG] = null
        savedStateHandle[STATE_STRONG_QUERY] = code
        selectTab(AppTab.STRONG)
    }

    fun updateStrongQuery(query: String) {
        _strongQuery.value = query
        savedStateHandle[STATE_STRONG_QUERY] = query
    }

    fun selectStrongLanguage(language: StrongLanguage?) {
        _strongLanguage.value = language
        savedStateHandle[STATE_STRONG_LANG] = language?.name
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
        selectTab(AppTab.NOTAS)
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
        selectTab(AppTab.NOTAS)
    }

    fun updateTheologyQuery(query: String) {
        _theologyQuery.value = query
        savedStateHandle[STATE_THEOLOGY_QUERY] = query
    }

    fun selectTheologyDivision(divisionId: String?) {
        _selectedTheologyDivisionId.value = divisionId
        savedStateHandle[STATE_THEOLOGY_DIV] = divisionId
    }

    fun openBibleReferenceFromTheology(reference: String) {
        val parsed = BibleCatalog.parseReference(reference)
        if (parsed != null) {
            _bibleSearchQuery.value = ""
            _selectedBook.value = parsed.book
            _selectedChapter.value = parsed.chapter
            _selectedVerseNumber.value = parsed.verse
            savedStateHandle[STATE_BIBLE_QUERY] = ""
            savedStateHandle[STATE_BOOK] = parsed.book
            savedStateHandle[STATE_CHAPTER] = parsed.chapter
            savedStateHandle[STATE_VERSE] = parsed.verse ?: -1
            selectTab(AppTab.BIBLIA)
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
        selectTab(AppTab.NOTAS)
    }

    fun updateHermeneuticsQuery(query: String) {
        _hermeneuticsQuery.value = query
        savedStateHandle[STATE_HERMENEUTICS_QUERY] = query
    }

    fun selectHermeneuticsSection(sectionId: String?) {
        _selectedHermeneuticsSectionId.value = sectionId
        savedStateHandle[STATE_HERMENEUTICS_SEC] = sectionId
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
        selectTab(AppTab.NOTAS)
    }

    fun updateHexegesisQuery(query: String) {
        _hexegesisQuery.value = query
        savedStateHandle[STATE_HEXEGESIS_QUERY] = query
    }

    fun selectHexegesisStep(stepId: String?) {
        _selectedHexegesisStepId.value = stepId
        savedStateHandle[STATE_HEXEGESIS_STEP] = stepId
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
        selectTab(AppTab.NOTAS)
    }

    fun updateDictionaryQuery(query: String) {
        _dictionaryQuery.value = query
        savedStateHandle[STATE_DICT_QUERY] = query
    }

    fun selectDictionaryCategory(category: DictionaryCategory?) {
        _selectedDictionaryCategory.value = category
        savedStateHandle[STATE_DICT_CAT] = category?.name
    }

    fun selectDictionaryLetter(letter: Char?) {
        _selectedDictionaryLetter.value = letter
        savedStateHandle[STATE_DICT_LETTER] = letter?.toString()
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
        selectTab(AppTab.NOTAS)
    }

    private fun persistCompareSelection(book: String, chapter: Int, verse: Int, query: String) {
        _compareBook.value = book
        _compareChapter.value = chapter
        _compareVerse.value = verse
        _compareReferenceQuery.value = query
        savedStateHandle[STATE_COMPARE_BOOK] = book
        savedStateHandle[STATE_COMPARE_CHAPTER] = chapter
        savedStateHandle[STATE_COMPARE_VERSE] = verse
        savedStateHandle[STATE_COMPARE_QUERY] = query
    }

    fun updateCompareReferenceQuery(query: String) {
        _compareReferenceQuery.value = query
        savedStateHandle[STATE_COMPARE_QUERY] = query
        val parsed = BibleCatalog.parseReference(query)
        if (parsed != null) {
            val maxV = comparisonRepo.chapterVerseCount(
                comparisonRepo.indexedVersions.value,
                parsed.book,
                parsed.chapter
            )
            val safeV = (parsed.verse ?: 1).coerceIn(1, maxV)
            _compareBook.value = parsed.book
            _compareChapter.value = parsed.chapter
            _compareVerse.value = safeV
            savedStateHandle[STATE_COMPARE_BOOK] = parsed.book
            savedStateHandle[STATE_COMPARE_CHAPTER] = parsed.chapter
            savedStateHandle[STATE_COMPARE_VERSE] = safeV
        }
    }

    fun selectCompareQuickReference(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference)
        if (parsed != null) {
            val maxV = comparisonRepo.chapterVerseCount(
                comparisonRepo.indexedVersions.value,
                parsed.book,
                parsed.chapter
            )
            val targetVerse = (parsed.verse ?: 1).coerceIn(1, maxV)
            persistCompareSelection(parsed.book, parsed.chapter, targetVerse, "${parsed.book} ${parsed.chapter}:$targetVerse")
        }
    }

    fun confirmCompareReferenceQuery() {
        val current = _compareReferenceQuery.value.trim()
        val parsed = BibleCatalog.parseReference(current)
        if (parsed != null) {
            selectCompareQuickReference(current)
            return
        }
        val firstSuggestion = compareReferenceSuggestions.value.firstOrNull()
        if (firstSuggestion != null) {
            selectCompareQuickReference(firstSuggestion)
        }
    }

    fun selectCompareBook(book: String) {
        val canonical = BibleCatalog.bookSpec(book)?.name ?: book
        persistCompareSelection(canonical, 1, 1, "$canonical 1:1")
    }

    fun selectCompareChapter(chapter: Int) {
        val book = _compareBook.value
        val maxChapters = BibleCatalog.bookSpec(book)?.chapterCount ?: 1
        val safeChapter = chapter.coerceIn(1, maxChapters)
        persistCompareSelection(book, safeChapter, 1, "$book $safeChapter:1")
    }

    fun selectCompareVerse(verse: Int) {
        val book = _compareBook.value
        val chapter = _compareChapter.value
        val maxV = compareMaxVerseInChapter.value
        val safeVerse = verse.coerceIn(1, maxV)
        persistCompareSelection(book, chapter, safeVerse, "$book $chapter:$safeVerse")
    }

    fun previousCompareVerse() {
        val prev = BibleCatalog.previousReference(
            _compareBook.value,
            _compareChapter.value,
            _compareVerse.value
        ) ?: return
        val maxV = comparisonRepo.chapterVerseCount(
            comparisonRepo.indexedVersions.value,
            prev.book,
            prev.chapter
        )
        val safeVerse = (prev.verse ?: maxV).coerceIn(1, maxV)
        persistCompareSelection(prev.book, prev.chapter, safeVerse, "${prev.book} ${prev.chapter}:$safeVerse")
    }

    fun nextCompareVerse() {
        val next = BibleCatalog.nextReference(
            book = _compareBook.value,
            chapter = _compareChapter.value,
            verse = _compareVerse.value,
            maxVerseOverride = compareMaxVerseInChapter.value
        ) ?: return
        val safeVerse = (next.verse ?: 1).coerceAtLeast(1)
        persistCompareSelection(next.book, next.chapter, safeVerse, "${next.book} ${next.chapter}:$safeVerse")
    }

    fun toggleCompareVersion(code: String) {
        val current = _selectedCompareVersionCodes.value
        if (code in current) {
            if (current.size <= 2) {
                _statusMessage.value = "Selecciona al menos 2 traducciones para comparar."
                return
            }
            val next = current.filterNot { it == code }
            _selectedCompareVersionCodes.value = next
            savedStateHandle[STATE_COMPARE_VERSIONS] = ArrayList(next)
        } else {
            if (current.size >= 5) {
                _statusMessage.value = "Puedes comparar hasta 5 traducciones a la vez."
                return
            }
            val next = current + code
            _selectedCompareVersionCodes.value = next
            savedStateHandle[STATE_COMPARE_VERSIONS] = ArrayList(next)
            viewModelScope.launch {
                val target = compareAvailableVersions.value.filter { it.code == code }
                comparisonRepo.ensureLoaded(target)
            }
        }
    }

    fun setCompareViewMode(mode: CompareViewMode) {
        _compareViewMode.value = mode
        savedStateHandle[STATE_COMPARE_MODE] = mode.name
    }

    fun setHighlightCompareDifferences(enabled: Boolean) {
        _highlightCompareDifferences.value = enabled
        savedStateHandle[STATE_COMPARE_HIGHLIGHT] = enabled
    }

    fun formatSingleTranslationForCopy(item: ComparedVerseTranslation): String {
        val ref = "${_compareBook.value} ${_compareChapter.value}:${_compareVerse.value}"
        val verseText = item.text ?: return "$ref (${item.version.code}) — Sin datos locales"
        return "«$verseText» — $ref (${item.version.code})"
    }

    fun startNoteFromSingleTranslation(item: ComparedVerseTranslation) {
        val book = _compareBook.value
        val chapter = _compareChapter.value
        val verse = _compareVerse.value
        val ref = "$book $chapter:$verse"
        val verseText = item.text ?: return
        val strongs = BibleCatalog.strongCodesFor(book, chapter, verse)

        _selectedNoteId.value = null
        val content = buildString {
            appendLine("«$verseText» — $ref (${item.version.code} · ${item.version.name})")
            if (strongs.isNotEmpty()) {
                appendLine()
                appendLine("Códigos Strong asociados: ${strongs.joinToString(", ")}")
            }
            appendLine()
            appendLine("Observaciones:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Estudio: $ref (${item.version.code})",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        _activeTab.value = AppTab.NOTAS
    }

    fun formatComparisonForCopy(): String {
        val ref = "${_compareBook.value} ${_compareChapter.value}:${_compareVerse.value}"
        val availableItems = comparedTranslations.value.filter { !it.text.isNullOrBlank() }
        if (availableItems.isEmpty()) {
            return "$ref\n\n(No hay texto cargado todavía para esta cita.)"
        }
        return buildString {
            appendLine(ref)
            appendLine()
            availableItems.forEach { item ->
                appendLine("${item.version.code}: «${item.text}»")
            }
        }.trimEnd()
    }

    fun startNoteFromComparison() {
        val book = _compareBook.value
        val chapter = _compareChapter.value
        val verse = _compareVerse.value
        val ref = "$book $chapter:$verse"
        val availableItems = comparedTranslations.value.filter { !it.text.isNullOrBlank() }
        if (availableItems.isEmpty()) {
            _statusMessage.value = "Aún no hay texto disponible en las traducciones seleccionadas para guardar."
            return
        }
        val strongs = BibleCatalog.strongCodesFor(book, chapter, verse)

        _selectedNoteId.value = null
        val content = buildString {
            appendLine("Comparativa bíblica · $ref")
            appendLine()
            availableItems.forEach { item ->
                appendLine("${item.version.code} (${item.version.name}):")
                appendLine("«${item.text}»")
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

    fun updateTypologyQuery(query: String) {
        _typologyQuery.value = query
        savedStateHandle[STATE_TYPOLOGY_QUERY] = query
    }

    fun selectTypologyCategory(category: TypologyCategory?) {
        _selectedTypologyCategory.value = category
        savedStateHandle[STATE_TYPOLOGY_CAT] = category?.name
    }

    fun clearTypologyFilters() {
        _typologyQuery.value = ""
        _selectedTypologyCategory.value = null
        savedStateHandle[STATE_TYPOLOGY_QUERY] = ""
        savedStateHandle[STATE_TYPOLOGY_CAT] = null
    }

    fun openBibleReferenceFromTypology(reference: String) {
        openBibleReferenceFromHarmony(reference)
    }

    fun openCompareReferenceFromTypology(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference)
        if (parsed != null) {
            val maxV = comparisonRepo.chapterVerseCount(
                comparisonRepo.indexedVersions.value,
                parsed.book,
                parsed.chapter
            )
            val targetVerse = (parsed.verse ?: 1).coerceIn(1, maxV)
            persistCompareSelection(parsed.book, parsed.chapter, targetVerse, "${parsed.book} ${parsed.chapter}:$targetVerse")
            selectTab(AppTab.COMPARAR_VERSICULO)
        } else {
            _statusMessage.value = "No se pudo comparar la referencia $reference."
        }
    }

    fun startNoteFromTypology(entry: BibleTypologyEntry) {
        _selectedNoteId.value = null
        val previewState = activeBiblePreviewState.value
        val content = buildString {
            appendLine("Tipos y Antitipos · ${entry.title}")
            appendLine("Categoría: ${entry.category.label} · ${entry.basisKind.label}")
            appendLine()
            appendLine("Tipo (Antiguo Testamento): ${entry.typeTitle}")
            appendLine(entry.typeDescription)
            appendLine("Citas AT: ${entry.typeRefs.joinToString(", ")}")
            entry.typeRefs.firstOrNull()?.let { firstOt ->
                previewState.lookupVersePreview(firstOt)?.let { (ver, txt) ->
                    appendLine("Texto ($ver · $firstOt): «$txt»")
                }
            }
            appendLine()
            appendLine("Antitipo (Nuevo Testamento): ${entry.antitypeTitle}")
            appendLine(entry.antitypeDescription)
            appendLine("Citas NT: ${entry.antitypeRefs.joinToString(", ")}")
            entry.antitypeRefs.firstOrNull()?.let { firstNt ->
                previewState.lookupVersePreview(firstNt)?.let { (ver, txt) ->
                    appendLine("Texto ($ver · $firstNt): «$txt»")
                }
            }
            appendLine()
            appendLine("Base bíblica y alcance:")
            appendLine(entry.basisExplanation)
            if (entry.strongCodes.isNotEmpty()) {
                appendLine()
                appendLine("Términos Strong: ${entry.strongCodes.joinToString(", ")}")
            }
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Tipología: ${entry.title}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateNumerologyQuery(query: String) {
        val sanitized = query.filter { it.isDigit() }.take(6)
        _numerologyQuery.value = sanitized
        savedStateHandle[STATE_NUMEROLOGY_QUERY] = sanitized
    }

    fun clearNumerologyQuery() {
        _numerologyQuery.value = ""
        savedStateHandle[STATE_NUMEROLOGY_QUERY] = ""
    }

    fun openBibleReferenceFromNumerology(reference: String) {
        openBibleReferenceFromHarmony(reference)
    }

    fun startNoteFromNumerology(entry: BibleNumerologyEntry) {
        _selectedNoteId.value = null
        val previewState = activeBiblePreviewState.value
        val content = buildString {
            appendLine("Numerología Bíblica · Número ${entry.numberText}: ${entry.title}")
            appendLine()
            appendLine("Significado simbólico tradicional:")
            appendLine(entry.symbolicMeaning)
            appendLine()
            appendLine("Uso en el Antiguo Testamento:")
            appendLine(entry.oldTestamentUsage)
            appendLine()
            appendLine("Uso en el Nuevo Testamento:")
            appendLine(entry.newTestamentUsage)
            appendLine()
            appendLine("Citas bíblicas clave:")
            entry.keyRefs.forEach { ref ->
                val preview = previewState.lookupVersePreview(ref)
                if (preview != null) {
                    appendLine("- $ref (${preview.first}): «${preview.second}»")
                } else {
                    appendLine("- $ref")
                }
            }
            appendLine()
            appendLine(BibleNumerologyCatalog.disclaimerText)
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Numerología Bíblica: ${entry.numberText} (${entry.title})",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateCommentaryQuery(query: String) {
        _commentaryQuery.value = query
        savedStateHandle[STATE_COMMENTARY_QUERY] = query
    }

    fun selectCommentarySuggestion(suggestion: CommentarySearchSuggestion) {
        _commentaryQuery.value = suggestion.queryValue
        savedStateHandle[STATE_COMMENTARY_QUERY] = suggestion.queryValue
    }

    fun confirmCommentarySearch() {
        val trimmed = _commentaryQuery.value.trim()
        val parsed = BibleCatalog.parseReference(trimmed)
        if (parsed != null) {
            val canonical = BibleCommentaryCatalog.formatCanonicalReference(parsed)
            _commentaryQuery.value = canonical
            savedStateHandle[STATE_COMMENTARY_QUERY] = canonical
        }
    }

    fun clearCommentaryQuery() {
        _commentaryQuery.value = ""
        savedStateHandle[STATE_COMMENTARY_QUERY] = ""
    }

    fun openBibleReferenceFromCommentary(reference: String) {
        openBibleReferenceFromHarmony(reference)
    }

    fun startNoteFromCommentary(item: ResolvedBibleCommentary) {
        _selectedNoteId.value = null
        val entry = item.entry
        val content = buildString {
            appendLine("Comentarios Bíblicos · ${entry.reference} (${item.versionCode})")
            appendLine("Fuente: ${entry.sourceAuthor}")
            appendLine(entry.sectionTitle)
            appendLine()
            appendLine("Texto bíblico (${item.versionCode}):")
            appendLine("«${item.verseText}»")
            appendLine()
            appendLine("Contexto histórico y literario:")
            appendLine(entry.contextualSummary)
            appendLine()
            appendLine("Análisis exegético por frase:")
            entry.phraseNotes.forEach { note ->
                val strongSuffix = note.strongCode?.let { " [$it]" }.orEmpty()
                appendLine("- «${note.phrase}»$strongSuffix: ${note.grammaticalAndLiterarySense}")
            }
            appendLine()
            appendLine("Aplicación práctica:")
            appendLine(entry.practicalApplication)
            if (entry.crossReferences.isNotEmpty()) {
                appendLine()
                appendLine("Referencias cruzadas: ${entry.crossReferences.joinToString(", ")}")
            }
            if (entry.strongCodes.isNotEmpty()) {
                appendLine()
                appendLine("Códigos Strong relacionados: ${entry.strongCodes.joinToString(", ")}")
            }
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Comentario: ${entry.reference}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateConcordanceQuery(query: String) {
        _concordanceQuery.value = query
        savedStateHandle[STATE_CONCORDANCE_QUERY] = query
    }

    fun clearConcordanceQuery() {
        _concordanceQuery.value = ""
        savedStateHandle[STATE_CONCORDANCE_QUERY] = ""
    }

    fun selectConcordanceMode(mode: ConcordanceSearchMode) {
        _concordanceMode.value = mode
        savedStateHandle[STATE_CONCORDANCE_MODE] = mode.name
    }

    fun selectConcordanceScopeType(scopeType: ConcordanceScopeType) {
        _concordanceScopeType.value = scopeType
        savedStateHandle[STATE_CONCORDANCE_SCOPE_TYPE] = scopeType.name
    }

    fun selectConcordanceScopeBook(book: String) {
        val canonical = BibleCatalog.normalizeBookName(book) ?: book
        _concordanceScopeBook.value = canonical
        _concordanceScopeType.value = ConcordanceScopeType.BOOK
        savedStateHandle[STATE_CONCORDANCE_SCOPE_BOOK] = canonical
        savedStateHandle[STATE_CONCORDANCE_SCOPE_TYPE] = ConcordanceScopeType.BOOK.name
    }

    fun selectConcordanceVersion(code: String) {
        _concordanceVersionCode.value = code
        savedStateHandle[STATE_CONCORDANCE_VERSION] = code
        viewModelScope.launch {
            val option = compareAvailableVersions.value.firstOrNull { it.code == code }
            if (option != null) {
                bibleJsonRepository.loadVersion(option)
            }
        }
    }

    fun openBibleReferenceFromConcordance(match: ConcordanceMatch) {
        val verse = match.verse
        _bibleSearchQuery.value = ""
        _selectedBook.value = verse.book
        _selectedChapter.value = verse.chapter
        _selectedVerseNumber.value = verse.verse
        savedStateHandle[STATE_BIBLE_QUERY] = ""
        savedStateHandle[STATE_BOOK] = verse.book
        savedStateHandle[STATE_CHAPTER] = verse.chapter
        savedStateHandle[STATE_VERSE] = verse.verse
        selectTab(AppTab.BIBLIA)
    }

    fun startNoteFromConcordance(match: ConcordanceMatch) {
        val verse = match.verse
        val verseText = verse.textForVersion(match.versionCode)
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("Concordancia · ${verse.reference} (${match.versionCode})")
            if (_concordanceQuery.value.isNotBlank()) {
                appendLine("Búsqueda: «${_concordanceQuery.value.trim()}» (${_concordanceMode.value.label})")
            }
            appendLine()
            appendLine("«$verseText»")
            if (verse.strongCodes.isNotEmpty()) {
                appendLine()
                appendLine("Términos Strong: ${verse.strongCodes.joinToString(", ")}")
            }
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Concordancia: ${verse.reference}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateExtractQuery(query: String) {
        _extractQuery.value = query
        savedStateHandle[STATE_EXTRACT_QUERY] = query
    }

    fun confirmExtractSearch() {
        val trimmed = _extractQuery.value.trim()
        if (trimmed.isEmpty()) return
        val direct = BibleCatalog.parseReference(trimmed)
        if (direct != null) {
            selectExtractReference(trimmed)
            return
        }
        val firstSuggestion = extractSuggestions.value.firstOrNull()
            ?: BibleExtractCatalog.suggestReferences(trimmed).firstOrNull()
        if (firstSuggestion != null) {
            selectExtractReference(firstSuggestion)
        } else {
            _statusMessage.value = "No se encontró esa cita bíblica. Ejemplo: Hebreos 4:12"
        }
    }

    fun selectExtractReference(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference)
            ?: BibleCatalog.parseReference(reference)
        if (parsed == null) {
            _statusMessage.value = "No se pudo interpretar la referencia $reference."
            return
        }
        val canonicalBook = BibleCatalog.normalizeBookName(parsed.book) ?: parsed.book
        val bookSpec = BibleCatalog.bookSpec(canonicalBook)
        val maxChapters = bookSpec?.chapterCount ?: 1
        val safeChapter = parsed.chapter.coerceIn(1, maxChapters)
        val maxVerses = BibleCatalog.verseCount(canonicalBook, safeChapter)
        val safeVerse = (parsed.verse ?: 1).coerceIn(1, maxVerses)
        val normalizedRef = ParsedBibleReference(
            book = canonicalBook,
            chapter = safeChapter,
            verse = safeVerse
        )
        val formatted = "$canonicalBook $safeChapter:$safeVerse"

        _selectedExtractRef.value = normalizedRef
        _extractQuery.value = formatted
        _extractBrowserBook.value = canonicalBook
        _extractBrowserChapter.value = safeChapter
        _extractBrowserTestament.value = bookSpec?.testament
        _extractBrowserStep.value = ExtractBrowserStep.VERSES

        savedStateHandle[STATE_EXTRACT_REF] = formatted
        savedStateHandle[STATE_EXTRACT_QUERY] = formatted
        savedStateHandle[STATE_EXTRACT_BROWSER_BOOK] = canonicalBook
        savedStateHandle[STATE_EXTRACT_BROWSER_CHAPTER] = safeChapter
        savedStateHandle[STATE_EXTRACT_BROWSER_TESTAMENT] = bookSpec?.testament?.name
        savedStateHandle[STATE_EXTRACT_BROWSER_STEP] = ExtractBrowserStep.VERSES.name
    }

    fun clearExtractSelection() {
        _extractQuery.value = ""
        _selectedExtractRef.value = null
        _extractBrowserBook.value = null
        _extractBrowserChapter.value = null
        _extractBrowserBookFilter.value = ""
        _extractBrowserStep.value = ExtractBrowserStep.BOOKS

        savedStateHandle[STATE_EXTRACT_QUERY] = ""
        savedStateHandle[STATE_EXTRACT_REF] = null
        savedStateHandle[STATE_EXTRACT_BROWSER_BOOK] = null
        savedStateHandle[STATE_EXTRACT_BROWSER_CHAPTER] = -1
        savedStateHandle[STATE_EXTRACT_BROWSER_BOOK_FILTER] = ""
        savedStateHandle[STATE_EXTRACT_BROWSER_STEP] = ExtractBrowserStep.BOOKS.name
    }

    fun toggleExtractBrowserExpanded() {
        val next = !_extractBrowserExpanded.value
        _extractBrowserExpanded.value = next
        savedStateHandle[STATE_EXTRACT_BROWSER_EXPANDED] = next
    }

    fun openExtractBrowserAtStep(step: ExtractBrowserStep) {
        val resolvedStep = when (step) {
            ExtractBrowserStep.BOOKS -> ExtractBrowserStep.BOOKS
            ExtractBrowserStep.CHAPTERS -> {
                if (_extractBrowserBook.value != null) ExtractBrowserStep.CHAPTERS
                else ExtractBrowserStep.BOOKS
            }
            ExtractBrowserStep.VERSES -> {
                when {
                    _extractBrowserBook.value != null && _extractBrowserChapter.value != null -> ExtractBrowserStep.VERSES
                    _extractBrowserBook.value != null -> ExtractBrowserStep.CHAPTERS
                    else -> ExtractBrowserStep.BOOKS
                }
            }
        }
        _extractBrowserExpanded.value = true
        _extractBrowserStep.value = resolvedStep
        savedStateHandle[STATE_EXTRACT_BROWSER_EXPANDED] = true
        savedStateHandle[STATE_EXTRACT_BROWSER_STEP] = resolvedStep.name
    }

    fun selectExtractBrowserTestament(testament: Testament?) {
        _extractBrowserTestament.value = testament
        savedStateHandle[STATE_EXTRACT_BROWSER_TESTAMENT] = testament?.name
    }

    fun updateExtractBrowserBookFilter(query: String) {
        _extractBrowserBookFilter.value = query
        savedStateHandle[STATE_EXTRACT_BROWSER_BOOK_FILTER] = query
    }

    fun toggleExtractBrowserVersePreviews() {
        val next = !_extractBrowserShowPreviews.value
        _extractBrowserShowPreviews.value = next
        savedStateHandle[STATE_EXTRACT_BROWSER_PREVIEWS] = next
    }

    fun selectExtractBrowserBook(book: String) {
        val canonicalBook = BibleCatalog.normalizeBookName(book) ?: book
        val bookSpec = BibleCatalog.bookSpec(canonicalBook)
        _extractBrowserBook.value = canonicalBook
        _extractBrowserChapter.value = null
        _extractBrowserTestament.value = bookSpec?.testament
        _extractBrowserStep.value = ExtractBrowserStep.CHAPTERS
        _extractBrowserExpanded.value = true

        savedStateHandle[STATE_EXTRACT_BROWSER_BOOK] = canonicalBook
        savedStateHandle[STATE_EXTRACT_BROWSER_CHAPTER] = -1
        savedStateHandle[STATE_EXTRACT_BROWSER_TESTAMENT] = bookSpec?.testament?.name
        savedStateHandle[STATE_EXTRACT_BROWSER_STEP] = ExtractBrowserStep.CHAPTERS.name
        savedStateHandle[STATE_EXTRACT_BROWSER_EXPANDED] = true
    }

    fun selectExtractBrowserChapter(chapter: Int) {
        val book = _extractBrowserBook.value ?: return
        val maxChapters = BibleCatalog.bookSpec(book)?.chapterCount ?: 1
        val safeChapter = chapter.coerceIn(1, maxChapters)
        _extractBrowserChapter.value = safeChapter
        _extractBrowserStep.value = ExtractBrowserStep.VERSES
        _extractBrowserExpanded.value = true

        savedStateHandle[STATE_EXTRACT_BROWSER_CHAPTER] = safeChapter
        savedStateHandle[STATE_EXTRACT_BROWSER_STEP] = ExtractBrowserStep.VERSES.name
        savedStateHandle[STATE_EXTRACT_BROWSER_EXPANDED] = true
    }

    fun selectExtractBrowserVerse(verse: Int) {
        val book = _extractBrowserBook.value ?: return
        val chapter = _extractBrowserChapter.value ?: 1
        selectExtractReference("$book $chapter:$verse")
        _extractBrowserExpanded.value = false
        savedStateHandle[STATE_EXTRACT_BROWSER_EXPANDED] = false
    }

    fun toggleExtractCard(cardId: ExtractCardId) {
        val current = _expandedExtractCards.value
        val next = if (cardId in current) current - cardId else current + cardId
        _expandedExtractCards.value = next
        savedStateHandle[STATE_EXTRACT_EXPANDED] = ArrayList(next.map { it.name })
    }

    fun updateParallelsQuery(query: String) {
        _parallelsQuery.value = query
        savedStateHandle[STATE_PARALLELS_QUERY] = query
        if (query.isBlank() && _selectedParallelsRefInput.value != null) {
            _selectedParallelsRefInput.value = null
            savedStateHandle[STATE_PARALLELS_REF] = null
        }
    }

    fun confirmParallelsSearch() {
        val trimmed = _parallelsQuery.value.trim()
        if (trimmed.isEmpty()) return
        val direct = BibleCatalog.parsePassageStart(trimmed) ?: BibleCatalog.parseReference(trimmed)
        if (direct != null) {
            val canonicalBook = BibleCatalog.normalizeBookName(direct.book)
            val spec = canonicalBook?.let { BibleCatalog.bookSpec(it) }
            if (canonicalBook != null && spec != null) {
                val maxV = if (direct.chapter in 1..spec.chapterCount) {
                    BibleCatalog.verseCount(canonicalBook, direct.chapter)
                } else {
                    0
                }
                val v = direct.verse ?: 1
                if (direct.chapter in 1..spec.chapterCount && v in 1..maxV) {
                    selectParallelsReference("$canonicalBook ${direct.chapter}:$v")
                    return
                }
            }
            // Formato o capítulo/versículo fuera de rango: mostrar tarjeta de error claro
            _selectedParallelsRefInput.value = trimmed
            savedStateHandle[STATE_PARALLELS_REF] = trimmed
            return
        }

        val firstSuggestion = parallelsSuggestions.value.firstOrNull()
            ?: BibleParallelsCatalog.suggestVerseMatches(
                rawQuery = trimmed,
                preferredVersionCode = _selectedVersionCode.value,
                indexedMaps = comparisonRepo.indexedVersions.value,
                crossRefEntries = _allCrossRefEntries.value
            ).firstOrNull()
        if (firstSuggestion != null) {
            selectParallelsReference(firstSuggestion.reference)
        } else {
            _selectedParallelsRefInput.value = trimmed
            savedStateHandle[STATE_PARALLELS_REF] = trimmed
        }
    }

    fun selectParallelsReference(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference)
            ?: BibleCatalog.parseReference(reference)
        if (parsed == null) {
            _selectedParallelsRefInput.value = reference.trim()
            savedStateHandle[STATE_PARALLELS_REF] = reference.trim()
            return
        }
        val canonicalBook = BibleCatalog.normalizeBookName(parsed.book)
        val spec = canonicalBook?.let { BibleCatalog.bookSpec(it) }
        if (canonicalBook == null || spec == null) {
            _selectedParallelsRefInput.value = reference.trim()
            savedStateHandle[STATE_PARALLELS_REF] = reference.trim()
            return
        }
        val safeChapter = parsed.chapter.coerceIn(1, spec.chapterCount)
        val maxV = BibleCatalog.verseCount(canonicalBook, safeChapter)
        val safeVerse = (parsed.verse ?: 1).coerceIn(1, maxV)
        val formatted = "$canonicalBook $safeChapter:$safeVerse"

        _parallelsQuery.value = formatted
        _selectedParallelsRefInput.value = formatted
        savedStateHandle[STATE_PARALLELS_QUERY] = formatted
        savedStateHandle[STATE_PARALLELS_REF] = formatted
    }

    fun clearParallelsSelection() {
        _parallelsQuery.value = ""
        _selectedParallelsRefInput.value = null
        savedStateHandle[STATE_PARALLELS_QUERY] = ""
        savedStateHandle[STATE_PARALLELS_REF] = null
    }

    fun openBibleReferenceFromParallels(reference: String) {
        openBibleReferenceFromHarmony(reference)
    }

    fun startNoteFromParallels(result: ParallelsLookupResult) {
        _selectedNoteId.value = null
        val content = buildString {
            appendLine("Paralelos · ${result.selectedReference} (${result.selectedVersionCode})")
            appendLine()
            appendLine("«${result.selectedVerseText}»")
            if (result.parallels.isNotEmpty()) {
                appendLine()
                appendLine("Pasajes paralelos:")
                result.parallels.forEach { p ->
                    appendLine("- ${p.reference} [${p.relationType.label} · ${p.versionCode}]: «${p.verseText}»")
                }
            }
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Paralelos: ${result.selectedReference}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateCustomsQuery(query: String) {
        _customsQuery.value = query
        savedStateHandle[STATE_CUSTOMS_QUERY] = query
    }

    fun selectCustomsCategory(category: CustomsCategory?) {
        _selectedCustomsCategory.value = category
        savedStateHandle[STATE_CUSTOMS_CAT] = category?.name
    }

    fun clearCustomsFilters() {
        _customsQuery.value = ""
        _selectedCustomsCategory.value = null
        savedStateHandle[STATE_CUSTOMS_QUERY] = ""
        savedStateHandle[STATE_CUSTOMS_CAT] = null
    }

    fun openBibleReferenceFromCustoms(reference: String) {
        openBibleReferenceFromHarmony(reference)
    }

    fun openCompareReferenceFromCustoms(reference: String) {
        openCompareReferenceFromTypology(reference)
    }

    fun startNoteFromCustoms(entry: BibleCustomEntry) {
        _selectedNoteId.value = null
        val previewState = activeBiblePreviewState.value
        val content = buildString {
            appendLine("Usos y Costumbres · ${entry.title}")
            appendLine("Categoría: ${entry.category.label} · ${entry.periodTag}")
            appendLine()
            appendLine("Resumen:")
            appendLine(entry.summary)
            appendLine()
            appendLine("Contexto histórico-cultural:")
            appendLine(entry.historicalCulturalContext)
            appendLine()
            appendLine("Relevancia para interpretar el pasaje:")
            appendLine(entry.interpretiveRelevance)
            appendLine()
            appendLine("Citas bíblicas:")
            entry.bibleRefs.forEach { ref ->
                val preview = previewState.lookupVersePreview(ref)
                if (preview != null) {
                    appendLine("- $ref (${preview.first}): «${preview.second}»")
                } else {
                    appendLine("- $ref")
                }
            }
            appendLine()
            appendLine("Reflexiones personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Costumbres: ${entry.title}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
    }

    fun updateCrossRefQuery(query: String) {
        _crossRefQuery.value = query
        savedStateHandle[STATE_CROSSREF_QUERY] = query
    }

    fun selectCrossRefCategory(category: CrossReferenceCategory?) {
        _selectedCrossRefCategory.value = category
        savedStateHandle[STATE_CROSSREF_CAT] = category?.name
    }

    fun openBibleReferenceFromHarmony(reference: String) {
        val parsed = BibleCatalog.parsePassageStart(reference)
        if (parsed != null) {
            _bibleSearchQuery.value = ""
            _selectedBook.value = parsed.book
            _selectedChapter.value = parsed.chapter
            _selectedVerseNumber.value = parsed.verse
            savedStateHandle[STATE_BIBLE_QUERY] = ""
            savedStateHandle[STATE_BOOK] = parsed.book
            savedStateHandle[STATE_CHAPTER] = parsed.chapter
            savedStateHandle[STATE_VERSE] = parsed.verse ?: -1
            selectTab(AppTab.BIBLIA)
        } else {
            _statusMessage.value = "No se pudo abrir la referencia $reference."
        }
    }

    fun startNoteFromHarmony(entry: CrossReferenceHarmonyEntry) {
        _selectedNoteId.value = null
        val preview = activeBiblePreviewState.value.lookupVersePreview(entry.baseRef)
        val content = buildString {
            appendLine("${entry.title} (${entry.category.label})")
            appendLine("Tema: ${entry.theme}")
            appendLine()
            appendLine("Explicación:")
            appendLine(entry.explanation)
            appendLine()
            appendLine("Cita base: ${entry.baseRef}")
            if (entry.parallelRefs.isNotEmpty()) {
                appendLine("Pasajes paralelos: ${entry.parallelRefs.joinToString(", ")}")
            }
            if (preview != null) {
                appendLine()
                appendLine("Texto (${preview.first} · ${entry.baseRef}):")
                appendLine("«${preview.second}»")
            }
            appendLine()
            appendLine("Notas personales:")
        }
        _noteDraft.value = NoteDraft(
            id = repository.generateNoteId(),
            titulo = "Armonía: ${entry.title}",
            contenido = content,
            isEditingExisting = false
        )
        _isNoteEditorOpen.value = true
        selectTab(AppTab.NOTAS)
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
        val dateStr = SearchTextUtils.formatNoteFullDate(timestamp)

        return buildString {
            appendLine("JASIFÁ · NOTA DE ESTUDIO")
            appendLine("Título: ${titulo.ifBlank { "Sin título" }}")
            appendLine("Fecha: $dateStr")
            appendLine("----------------------------------------")
            appendLine(contenido.ifBlank { "(Sin contenido)" })
        }
    }

    private data class ParallelsSearchParams(
        val query: String,
        val selectedInput: String?,
        val versionCode: String,
        val indexedMaps: Map<String, BibleBookTextMap>,
        val crossRefs: List<CrossReferenceHarmonyEntry>
    )

    private data class Quadruple<A, B, C, D>(
        val first: A,
        val second: B,
        val third: C,
        val fourth: D
    )

    private companion object {
        const val TAG = "RevelacionVM"
        const val STOP_TIMEOUT_MILLIS = 5000L
        const val WORD_SEARCH_DEBOUNCE_MILLIS = 120L
        const val PARALLELS_DEBOUNCE_MILLIS = 180L
        const val MODULE_SEARCH_DEBOUNCE_MILLIS = 60L

        const val STATE_ACTIVE_TAB = "active_tab"
        const val STATE_VERSION_CODE = "selected_version_code"
        const val STATE_BOOK = "selected_book"
        const val STATE_CHAPTER = "selected_chapter"
        const val STATE_VERSE = "selected_verse"
        const val STATE_BIBLE_QUERY = "bible_search_query"
        const val STATE_BIBLE_FONT_SIZE = "bible_verse_font_size_sp"
        const val STATE_STRONG_QUERY = "strong_query"
        const val STATE_STRONG_LANG = "strong_lang"
        const val STATE_THEOLOGY_QUERY = "theology_query"
        const val STATE_THEOLOGY_DIV = "theology_div"
        const val STATE_HERMENEUTICS_QUERY = "hermeneutics_query"
        const val STATE_HERMENEUTICS_SEC = "hermeneutics_sec"
        const val STATE_HEXEGESIS_QUERY = "hexegesis_query"
        const val STATE_HEXEGESIS_STEP = "hexegesis_step"
        const val STATE_DICT_QUERY = "dict_query"
        const val STATE_DICT_CAT = "dict_cat"
        const val STATE_DICT_LETTER = "dict_letter"
        const val STATE_COMPARE_QUERY = "compare_ref_query"
        const val STATE_COMPARE_BOOK = "compare_book"
        const val STATE_COMPARE_CHAPTER = "compare_chapter"
        const val STATE_COMPARE_VERSE = "compare_verse"
        const val STATE_COMPARE_VERSIONS = "compare_versions"
        const val STATE_COMPARE_MODE = "compare_view_mode"
        const val STATE_COMPARE_HIGHLIGHT = "compare_highlight_diff"
        const val STATE_CROSSREF_QUERY = "crossref_query"
        const val STATE_CROSSREF_CAT = "crossref_cat"
        const val STATE_TYPOLOGY_QUERY = "typology_query"
        const val STATE_TYPOLOGY_CAT = "typology_cat"
        const val STATE_NUMEROLOGY_QUERY = "numerology_query"
        const val STATE_COMMENTARY_QUERY = "commentary_query"
        const val STATE_CUSTOMS_QUERY = "customs_query"
        const val STATE_CUSTOMS_CAT = "customs_cat"
        const val STATE_CONCORDANCE_QUERY = "concordance_query"
        const val STATE_CONCORDANCE_MODE = "concordance_mode"
        const val STATE_CONCORDANCE_SCOPE_TYPE = "concordance_scope_type"
        const val STATE_CONCORDANCE_SCOPE_BOOK = "concordance_scope_book"
        const val STATE_CONCORDANCE_VERSION = "concordance_version"
        const val STATE_EXTRACT_QUERY = "extract_query"
        const val STATE_EXTRACT_REF = "extract_selected_ref"
        const val STATE_EXTRACT_EXPANDED = "extract_expanded_cards"
        const val STATE_EXTRACT_BROWSER_EXPANDED = "extract_browser_expanded"
        const val STATE_EXTRACT_BROWSER_STEP = "extract_browser_step"
        const val STATE_EXTRACT_BROWSER_TESTAMENT = "extract_browser_testament"
        const val STATE_EXTRACT_BROWSER_BOOK_FILTER = "extract_browser_book_filter"
        const val STATE_EXTRACT_BROWSER_BOOK = "extract_browser_book"
        const val STATE_EXTRACT_BROWSER_CHAPTER = "extract_browser_chapter"
        const val STATE_EXTRACT_BROWSER_PREVIEWS = "extract_browser_previews"
        const val STATE_PARALLELS_QUERY = "parallels_query"
        const val STATE_PARALLELS_REF = "parallels_selected_ref"
    }
}
