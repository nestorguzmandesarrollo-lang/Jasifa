package com.example.ui.screens

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.BibleCatalog
import com.example.data.BibleJsonPreview
import com.example.data.BibleJsonRepository
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
import com.example.data.ParsedBibleReference
import com.example.ui.BibleDownloadState
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.components.rememberHighlightedText
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.RadiantCreamGold

private val BibliaHighlightStyle = SpanStyle(
    background = BibliaGold.copy(alpha = 0.28f),
    color = BibliaGold,
    fontWeight = FontWeight.Bold
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BibliaScreen(
    versions: List<BibleVersionOption>,
    selectedVersionCode: String,
    displayedVersionCode: String,
    isUsingFallbackTranslation: Boolean,
    selectedBook: String,
    selectedChapter: Int,
    selectedVerseNumber: Int?,
    loadedChaptersForBook: Set<Int>,
    searchQuery: String,
    matchedReference: ParsedBibleReference?,
    referenceSuggestions: List<String> = emptyList(),
    isWordSearchActive: Boolean,
    isBibleLoading: Boolean,
    bibleDownloadState: BibleDownloadState,
    verses: List<BibleVerse>,
    verseFontSizeSp: Int = BibleJsonRepository.DEFAULT_BIBLE_FONT_SIZE_SP,
    onDecreaseFontSize: () -> Unit = {},
    onIncreaseFontSize: () -> Unit = {},
    onSelectVersion: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectReferenceSuggestion: (String) -> Unit = {},
    onConfirmSearch: () -> Unit = {},
    onOpenSearchResult: (BibleVerse) -> Unit,
    onRetryDownload: () -> Unit,
    onInspectJsonFile: (Uri, (Result<BibleJsonPreview>) -> Unit) -> Unit,
    onAddVersion: (code: String, name: String, description: String, rawJson: String?) -> Unit,
    onDeleteCustomVersion: (customId: String, code: String) -> Unit,
    onStudyStrongCode: (String) -> Unit,
    onCreateNoteFromVerse: (BibleVerse, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddVersionDialog by remember { mutableStateOf(false) }
    var showBookPickerDialog by remember { mutableStateOf(false) }
    var expandChapterGrid by remember { mutableStateOf(false) }

    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val mainListState = rememberLazyListState()
    val chapterRowState = rememberLazyListState()
    val verseRowState = rememberLazyListState()

    val activeVersionOption = versions.firstOrNull { it.code == selectedVersionCode } ?: versions.first()
    val activeBookSpec = BibleCatalog.bookSpec(selectedBook)
    val totalChapters = activeBookSpec?.chapterCount ?: 1
    val chaptersList = remember(selectedBook, totalChapters) { (1..totalChapters).toList() }
    val copiedMsg = stringResource(R.string.biblia_copied_msg)

    LaunchedEffect(selectedBook, selectedChapter) {
        val idx = (selectedChapter - 1).coerceAtLeast(0)
        if (idx < chaptersList.size) {
            chapterRowState.animateScrollToItem(idx)
        }
    }

    LaunchedEffect(selectedVerseNumber, verses, isWordSearchActive) {
        if (!isWordSearchActive && selectedVerseNumber != null && verses.isNotEmpty()) {
            val verseIdx = verses.indexOfFirst { it.verse == selectedVerseNumber }
            if (verseIdx >= 0) {
                verseRowState.animateScrollToItem(verseIdx)
                mainListState.animateScrollToItem(index = 3 + verseIdx)
            }
        }
    }

    val quickBooksDisplay = remember(selectedBook) {
        if (selectedBook in BibleCatalog.quickBooks) {
            BibleCatalog.quickBooks
        } else {
            listOf(selectedBook) + BibleCatalog.quickBooks
        }
    }

    LazyColumn(
        state = mainListState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(contentType = "hero") {
            HeroArtworkBanner()
        }

        // Tarjeta de versiones + descarga inicial discreta + "+ Agregar versión"
        item(contentType = "versions") {
            VersionsSelectorCard(
                versions = versions,
                selectedVersionCode = selectedVersionCode,
                activeVersionOption = activeVersionOption,
                bibleDownloadState = bibleDownloadState,
                onSelectVersion = onSelectVersion,
                onRetryDownload = onRetryDownload,
                onOpenAddDialog = { showAddVersionDialog = true },
                onDeleteCustomVersion = onDeleteCustomVersion
            )
        }

        // Buscador + Selector completo de 66 libros + Capítulos + Versículos + Etiqueta de traducción activa
        item(contentType = "controls") {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.biblia_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = BibliaGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onSearchQueryChange("") },
                                modifier = Modifier.testTag("biblia_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda"
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onConfirmSearch()
                        }
                    ),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BibliaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = BibliaCardBg,
                        unfocusedContainerColor = BibliaCardBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biblia_search_input")
                )

                if (referenceSuggestions.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Ir directo a cita:",
                            style = MaterialTheme.typography.labelMedium,
                            color = BibliaGold
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(
                                items = referenceSuggestions,
                                key = { it },
                                contentType = { "biblia_ref_suggestion" }
                            ) { suggestion ->
                                CompactGoldPillChip(
                                    label = suggestion,
                                    leadingIcon = Icons.Rounded.MenuBook,
                                    onClick = {
                                        focusManager.clearFocus()
                                        onSelectReferenceSuggestion(suggestion)
                                    },
                                    containerColor = BibliaNightBg,
                                    contentColor = BibliaGold,
                                    borderColor = BibliaGold.copy(alpha = 0.65f),
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.testTag("biblia_suggestion_$suggestion")
                                )
                            }
                        }
                    }
                }

                if (matchedReference != null) {
                    Surface(
                        color = BibliaGold.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val verseSuffix = when {
                                matchedReference.verse != null && matchedReference.endVerse != null && matchedReference.endVerse > matchedReference.verse ->
                                    ":${matchedReference.verse}-${matchedReference.endVerse}"
                                matchedReference.verse != null -> ":${matchedReference.verse}"
                                else -> ""
                            }
                            Text(
                                text = "Referencia abierta: ${matchedReference.book} ${matchedReference.chapter}$verseSuffix",
                                style = MaterialTheme.typography.labelLarge,
                                color = BibliaGold
                            )
                            TextButton(onClick = { onSearchQueryChange("") }) {
                                Text("Limpiar", color = RadiantCreamGold)
                            }
                        }
                    }
                }

                if (!isWordSearchActive) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = BibliaCardBg),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        shape = MaterialTheme.shapes.large
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = selectedBook,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = BibliaGold
                                    )
                                    Text(
                                        text = "${activeBookSpec?.testament?.label ?: "Biblia"} · $totalChapters capítulos",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                OutlinedButton(
                                    onClick = { showBookPickerDialog = true },
                                    border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.7f)),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    modifier = Modifier.testTag("open_all_books_button")
                                ) {
                                    Text(
                                        text = "66 Libros",
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = "Abrir catálogo de 66 libros",
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }

                            // Barra rápida de libros
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                quickBooksDisplay.forEach { book ->
                                    val selected = book == selectedBook
                                    FilterChip(
                                        selected = selected,
                                        onClick = { onSelectBook(book) },
                                        label = {
                                            Text(
                                                text = book,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            containerColor = BibliaNightBg,
                                            labelColor = MaterialTheme.colorScheme.onSurface,
                                            selectedContainerColor = BibliaGold,
                                            selectedLabelColor = BibliaNightBg
                                        ),
                                        border = FilterChipDefaults.filterChipBorder(
                                            enabled = true,
                                            selected = selected,
                                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                                            selectedBorderColor = BibliaGold
                                        ),
                                        modifier = Modifier.testTag("quick_book_$book")
                                    )
                                }
                            }

                            // Selector interactivo de capítulos (1..N)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Capítulos (1–$totalChapters)",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantCreamGold
                                )
                                TextButton(
                                    onClick = { expandChapterGrid = !expandChapterGrid },
                                    modifier = Modifier.testTag("toggle_chapter_grid_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Apps,
                                        contentDescription = null,
                                        tint = BibliaGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (expandChapterGrid) "Ocultar cuadrícula" else "Cuadrícula",
                                        color = BibliaGold,
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                }
                            }

                            if (expandChapterGrid) {
                                LazyVerticalGrid(
                                    columns = GridCells.Adaptive(minSize = 52.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(max = 260.dp)
                                ) {
                                    gridItems(
                                        items = chaptersList,
                                        key = { it },
                                        contentType = { "chapter_grid_pill" }
                                    ) { ch ->
                                        ChapterNumberPill(
                                            number = ch,
                                            isSelected = ch == selectedChapter,
                                            hasLoadedJson = ch in loadedChaptersForBook,
                                            onClick = { onSelectChapter(ch) }
                                        )
                                    }
                                }
                            } else {
                                LazyRow(
                                    state = chapterRowState,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(
                                        items = chaptersList,
                                        key = { it },
                                        contentType = { "chapter_pill" }
                                    ) { ch ->
                                        ChapterNumberPill(
                                            number = ch,
                                            isSelected = ch == selectedChapter,
                                            hasLoadedJson = ch in loadedChaptersForBook,
                                            onClick = { onSelectChapter(ch) }
                                        )
                                    }
                                }
                            }

                            // Selector interactivo de versículos del capítulo activo
                            if (verses.isNotEmpty()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.FormatListNumbered,
                                            contentDescription = null,
                                            tint = BibliaGold,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "Ir al versículo",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RadiantCreamGold
                                        )
                                    }
                                    if (selectedVerseNumber != null) {
                                        TextButton(onClick = { onSelectVerse(null) }) {
                                            Text(
                                                text = "Ver todos",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = BibliaGoldDeep
                                            )
                                        }
                                    }
                                }

                                LazyRow(
                                    state = verseRowState,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(
                                        items = verses,
                                        key = { it.verse },
                                        contentType = { "verse_jump_pill" }
                                    ) { v ->
                                        val isVerseSelected = v.verse == selectedVerseNumber
                                        Surface(
                                            color = if (isVerseSelected) BibliaGold else BibliaNightBg,
                                            shape = RoundedCornerShape(10.dp),
                                            border = BorderStroke(
                                                width = 1.dp,
                                                color = if (isVerseSelected) BibliaGold else MaterialTheme.colorScheme.outlineVariant
                                            ),
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .defaultMinSize(minWidth = 44.dp, minHeight = 40.dp)
                                                .clickable { onSelectVerse(v.verse) }
                                                .testTag("verse_jump_${v.verse}")
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            ) {
                                                Text(
                                                    text = "v.${v.verse}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    fontWeight = if (isVerseSelected) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (isVerseSelected) BibliaNightBg else RadiantCreamGold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Etiqueta discreta indicando la traducción mostrada en pantalla
                    if (verses.isNotEmpty()) {
                        Surface(
                            color = if (isUsingFallbackTranslation) {
                                BibliaGold.copy(alpha = 0.10f)
                            } else {
                                BibliaCardBg
                            },
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isUsingFallbackTranslation) {
                                    BibliaGoldDeep.copy(alpha = 0.5f)
                                } else {
                                    MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("displayed_translation_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = if (isUsingFallbackTranslation) BibliaGold else BibliaGoldDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isUsingFallbackTranslation) {
                                        "Mostrando respaldo $displayedVersionCode · Selección: $selectedVersionCode"
                                    } else {
                                        "Mostrando $selectedBook $selectedChapter · Traducción $displayedVersionCode"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isUsingFallbackTranslation) BibliaGold else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    Text(
                        text = "${verses.size} resultado(s) para «${searchQuery.trim()}»",
                        style = MaterialTheme.typography.labelLarge,
                        color = BibliaGold
                    )
                }
            }
        }

        when {
            isBibleLoading -> {
                item(contentType = "loading") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = BibliaGold)
                    }
                }
            }

            verses.isEmpty() -> {
                item(contentType = "empty") {
                    MissingChapterOrEmptyCard(
                        isWordSearchActive = isWordSearchActive,
                        searchQuery = searchQuery,
                        selectedBook = selectedBook,
                        selectedChapter = selectedChapter,
                        selectedVersionCode = selectedVersionCode,
                        bibleDownloadState = bibleDownloadState,
                        loadedChaptersForBook = loadedChaptersForBook,
                        onSelectChapter = onSelectChapter,
                        onRetryDownload = onRetryDownload,
                        onOpenImportDialog = { showAddVersionDialog = true },
                        onClearSearch = { onSearchQueryChange("") }
                    )
                }
            }

            else -> {
                items(
                    items = verses,
                    key = { "${it.activeVersionKey(selectedVersionCode)}_${it.book}_${it.chapter}_${it.verse}" },
                    contentType = { "verse_card" }
                ) { verse ->
                    val actualVersionCode = verse.activeVersionKey(selectedVersionCode)
                    val text = verse.textForVersion(actualVersionCode)
                    val rangeStart = matchedReference?.verse
                    val rangeEnd = matchedReference?.endVerse
                    val isHighlighted = if (!isWordSearchActive) {
                        if (rangeStart != null && rangeEnd != null) {
                            verse.verse in rangeStart..rangeEnd
                        } else {
                            selectedVerseNumber == verse.verse
                        }
                    } else {
                        false
                    }

                    VerseReadingCard(
                        verse = verse,
                        versionCode = actualVersionCode,
                        verseText = text,
                        verseFontSizeSp = verseFontSizeSp,
                        canDecreaseFont = verseFontSizeSp > BibleJsonRepository.MIN_BIBLE_FONT_SIZE_SP,
                        canIncreaseFont = verseFontSizeSp < BibleJsonRepository.MAX_BIBLE_FONT_SIZE_SP,
                        highlightQuery = if (isWordSearchActive) searchQuery.trim() else "",
                        isHighlighted = isHighlighted,
                        onDecreaseFontSize = onDecreaseFontSize,
                        onIncreaseFontSize = onIncreaseFontSize,
                        onCardTap = {
                            if (isWordSearchActive) {
                                onOpenSearchResult(verse)
                            } else {
                                onSelectVerse(if (isHighlighted) null else verse.verse)
                            }
                        },
                        onCopyClick = {
                            clipboard.setText(
                                AnnotatedString("«$text» — ${verse.reference} ($actualVersionCode)")
                            )
                            onShowMessage(copiedMsg)
                        },
                        onSendToNotesClick = {
                            onCreateNoteFromVerse(verse, actualVersionCode)
                        },
                        onStudyStrongCode = onStudyStrongCode
                    )
                }
            }
        }
    }

    if (showBookPickerDialog) {
        BookPickerDialog(
            selectedBook = selectedBook,
            onSelectBook = onSelectBook,
            onDismiss = { showBookPickerDialog = false }
        )
    }

    if (showAddVersionDialog) {
        AddBibleVersionDialog(
            onInspectJsonFile = onInspectJsonFile,
            onDismiss = { showAddVersionDialog = false },
            onConfirm = { code, name, desc, rawJson ->
                onAddVersion(code, name, desc, rawJson)
                showAddVersionDialog = false
            }
        )
    }
}

@Composable
private fun VersionsSelectorCard(
    versions: List<BibleVersionOption>,
    selectedVersionCode: String,
    activeVersionOption: BibleVersionOption,
    bibleDownloadState: BibleDownloadState,
    onSelectVersion: (String) -> Unit,
    onRetryDownload: () -> Unit,
    onOpenAddDialog: () -> Unit,
    onDeleteCustomVersion: (customId: String, code: String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = BibliaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MenuBook,
                        contentDescription = null,
                        tint = BibliaGold,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Versiones de la Biblia",
                        style = MaterialTheme.typography.titleMedium,
                        color = RadiantCreamGold
                    )
                }

                OutlinedButton(
                    onClick = onOpenAddDialog,
                    border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("add_bible_version_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = stringResource(R.string.biblia_add_version),
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(
                    items = versions,
                    key = { it.code + it.customId },
                    contentType = { "version_chip" }
                ) { version ->
                    val isSelected = version.code == selectedVersionCode
                    FilterChip(
                        selected = isSelected,
                        onClick = { onSelectVersion(version.code) },
                        label = {
                            Text(
                                text = version.code,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        trailingIcon = if (version.isCustom) {
                            {
                                IconButton(
                                    onClick = { onDeleteCustomVersion(version.customId, version.code) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar versión ${version.code}",
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = BibliaNightBg,
                            labelColor = MaterialTheme.colorScheme.onSurface,
                            selectedContainerColor = DeepBurnishedGold,
                            selectedLabelColor = RadiantCreamGold
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = isSelected,
                            borderColor = MaterialTheme.colorScheme.outlineVariant,
                            selectedBorderColor = BibliaGold
                        ),
                        modifier = Modifier.testTag("version_chip_${version.code}")
                    )
                }
            }

            Surface(
                color = BibliaNightBg,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "${activeVersionOption.name} (${activeVersionOption.code})",
                        style = MaterialTheme.typography.labelLarge,
                        color = BibliaGold
                    )
                    Text(
                        text = activeVersionOption.description,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Barra de progreso discreta o botón "Reintentar descarga"
            when (bibleDownloadState) {
                is BibleDownloadState.Downloading -> {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("bible_download_progress")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CloudDownload,
                                contentDescription = null,
                                tint = BibliaGold,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "Descargando Biblia completa (66 libros) para lectura sin conexión…",
                                style = MaterialTheme.typography.labelSmall,
                                color = BibliaGold
                            )
                        }
                        if (bibleDownloadState.progress != null) {
                            LinearProgressIndicator(
                                progress = { bibleDownloadState.progress },
                                color = BibliaGold,
                                trackColor = BibliaNightBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        } else {
                            LinearProgressIndicator(
                                color = BibliaGold,
                                trackColor = BibliaNightBg,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                        }
                    }
                }

                is BibleDownloadState.Error -> {
                    Surface(
                        color = BibliaNightBg,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BibliaGoldDeep.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Sin internet para descargar los 66 libros completos.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(
                                    onClick = onRetryDownload,
                                    border = BorderStroke(1.dp, BibliaGold),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("retry_bible_download_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Refresh,
                                        contentDescription = null,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Reintentar descarga",
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                            Text(
                                text = bibleDownloadState.message,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                modifier = Modifier.testTag("download_error_detail")
                            )
                        }
                    }
                }

                else -> Unit
            }
        }
    }
}

@Composable
private fun ChapterNumberPill(
    number: Int,
    isSelected: Boolean,
    hasLoadedJson: Boolean,
    onClick: () -> Unit
) {
    val borderColor = when {
        isSelected -> BibliaGold
        hasLoadedJson -> BibliaGoldDeep.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.outlineVariant
    }
    Surface(
        color = if (isSelected) BibliaGold else BibliaNightBg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(if (isSelected || hasLoadedJson) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .defaultMinSize(minWidth = 44.dp, minHeight = 42.dp)
            .clickable(onClick = onClick)
            .testTag("chapter_button_$number")
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Text(
                text = "$number",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                color = when {
                    isSelected -> BibliaNightBg
                    hasLoadedJson -> RadiantCreamGold
                    else -> MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MissingChapterOrEmptyCard(
    isWordSearchActive: Boolean,
    searchQuery: String,
    selectedBook: String,
    selectedChapter: Int,
    selectedVersionCode: String,
    bibleDownloadState: BibleDownloadState,
    loadedChaptersForBook: Set<Int>,
    onSelectChapter: (Int) -> Unit,
    onRetryDownload: () -> Unit,
    onOpenImportDialog: () -> Unit,
    onClearSearch: () -> Unit
) {
    Surface(
        color = BibliaCardBg,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(1.dp, BibliaGoldDeep.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.AutoStories,
                contentDescription = null,
                tint = BibliaGold,
                modifier = Modifier.size(38.dp)
            )
            Text(
                text = if (isWordSearchActive) {
                    "Sin coincidencias para «$searchQuery»"
                } else if (bibleDownloadState is BibleDownloadState.Downloading) {
                    "Descargando texto completo para $selectedBook $selectedChapter…"
                } else {
                    "Texto de $selectedBook $selectedChapter ($selectedVersionCode) no disponible sin conexión"
                },
                style = MaterialTheme.typography.titleMedium,
                color = RadiantCreamGold,
                textAlign = TextAlign.Center
            )
            Text(
                text = if (isWordSearchActive) {
                    "Prueba con otra palabra clave, una referencia exacta (ej. Hebreos 4:12 o Salmos 23) o descarga la Biblia completa."
                } else {
                    "Conéctate a internet para descargar el respaldo completo de los 66 libros o importa un JSON local con «+ Agregar versión»."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            if (isWordSearchActive) {
                Button(
                    onClick = onClearSearch,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BibliaGold,
                        contentColor = BibliaNightBg
                    ),
                    modifier = Modifier.testTag("biblia_empty_clear_search")
                ) {
                    Text(
                        text = "Limpiar búsqueda",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (!isWordSearchActive && loadedChaptersForBook.isNotEmpty()) {
                Text(
                    text = "Capítulos disponibles en $selectedBook:",
                    style = MaterialTheme.typography.labelMedium,
                    color = BibliaGold
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    loadedChaptersForBook.sorted().take(8).forEach { ch ->
                        key(ch) {
                            CompactGoldPillChip(
                                label = "$selectedBook $ch",
                                onClick = { onSelectChapter(ch) },
                                containerColor = BibliaNightBg,
                                contentColor = BibliaGold,
                                borderColor = BibliaGold.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            if (bibleDownloadState is BibleDownloadState.Error) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = onRetryDownload,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BibliaGold,
                            contentColor = BibliaNightBg
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Reintentar descarga")
                    }
                    Text(
                        text = bibleDownloadState.message,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        textAlign = TextAlign.Center
                    )
                }
            }

            OutlinedButton(
                onClick = onOpenImportDialog,
                border = BorderStroke(1.dp, BibliaGold),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold)
            ) {
                Icon(
                    imageVector = Icons.Rounded.UploadFile,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Importar JSON propio")
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VerseReadingCard(
    verse: BibleVerse,
    versionCode: String,
    verseText: String,
    verseFontSizeSp: Int,
    canDecreaseFont: Boolean,
    canIncreaseFont: Boolean,
    highlightQuery: String,
    isHighlighted: Boolean,
    onDecreaseFontSize: () -> Unit,
    onIncreaseFontSize: () -> Unit,
    onCardTap: () -> Unit,
    onCopyClick: () -> Unit,
    onSendToNotesClick: () -> Unit,
    onStudyStrongCode: (String) -> Unit
) {
    val containerColor = if (isHighlighted) {
        BibliaGold.copy(alpha = 0.12f)
    } else {
        BibliaCardBg
    }
    val borderColor = if (isHighlighted) {
        BibliaGold
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(if (isHighlighted) 1.8.dp else 1.dp, borderColor),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onCardTap)
            .testTag("verse_card_${verse.book}_${verse.chapter}_${verse.verse}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Surface(
                        color = if (isHighlighted) BibliaGold else DeepBurnishedGold,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "${verse.reference} · $versionCode",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isHighlighted) BibliaNightBg else RadiantCreamGold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    VerseFontSizePillButton(
                        label = stringResource(R.string.biblia_font_decrease_label),
                        contentDesc = stringResource(R.string.biblia_font_decrease_cd),
                        enabled = canDecreaseFont,
                        onClick = onDecreaseFontSize,
                        testTag = "verse_font_decrease_${verse.book}_${verse.chapter}_${verse.verse}"
                    )
                    VerseFontSizePillButton(
                        label = stringResource(R.string.biblia_font_increase_label),
                        contentDesc = stringResource(R.string.biblia_font_increase_cd),
                        enabled = canIncreaseFont,
                        onClick = onIncreaseFontSize,
                        testTag = "verse_font_increase_${verse.book}_${verse.chapter}_${verse.verse}"
                    )
                    IconButton(onClick = onCopyClick) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = stringResource(R.string.biblia_action_copy),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(onClick = onSendToNotesClick) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = stringResource(R.string.biblia_action_note),
                            tint = BibliaGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            val dynamicVerseBodyStyle = MaterialTheme.typography.bodyLarge.copy(
                fontSize = verseFontSizeSp.sp,
                lineHeight = (verseFontSizeSp * 1.55f).sp
            )
            Text(
                text = rememberHighlightedText(
                    text = verseText,
                    rawQuery = highlightQuery,
                    highlightStyle = BibliaHighlightStyle
                ),
                style = dynamicVerseBodyStyle,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.testTag("verse_text_${verse.book}_${verse.chapter}_${verse.verse}")
            )

            AnimatedVisibility(visible = isHighlighted) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onCopyClick,
                        border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.7f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Copiar cita")
                    }
                    Button(
                        onClick = onSendToNotesClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BibliaGold,
                            contentColor = BibliaNightBg
                        ),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Enviar a Notas")
                    }
                }
            }

            if (verse.strongCodes.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    verse.strongCodes.forEach { code ->
                        key(code) {
                            CompactGoldPillChip(
                                label = code,
                                leadingIcon = Icons.Rounded.Translate,
                                iconTint = BibliaGold,
                                onClick = { onStudyStrongCode(code) },
                                containerColor = BibliaNightBg,
                                contentColor = RadiantCreamGold,
                                borderColor = MaterialTheme.colorScheme.outline
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun VerseFontSizePillButton(
    label: String,
    contentDesc: String,
    enabled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    IconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier
            .semantics { contentDescription = contentDesc }
            .testTag(testTag)
    ) {
        Surface(
            color = BibliaNightBg.copy(alpha = if (enabled) 1f else 0.45f),
            shape = RoundedCornerShape(8.dp),
            border = BorderStroke(
                width = 1.dp,
                color = BibliaGold.copy(alpha = if (enabled) 0.65f else 0.22f)
            ),
            modifier = Modifier.defaultMinSize(minWidth = 34.dp, minHeight = 28.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = RadiantCreamGold.copy(alpha = if (enabled) 1f else 0.36f),
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}
