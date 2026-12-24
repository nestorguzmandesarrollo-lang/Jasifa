package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FilterList
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleCatalog
import com.example.data.BibleVersionOption
import com.example.data.ConcordanceMatch
import com.example.data.ConcordanceScopeType
import com.example.data.ConcordanceSearchMode
import com.example.data.ConcordanceSearchResult
import com.example.data.SearchTextUtils
import com.example.data.Testament
import com.example.ui.components.CompactGoldPillChip

private val ConcNightBg = Color(0xFF0A111A)
private val ConcCardBg = Color(0xFF131E2C)
private val ConcBorderSubtle = Color(0xFF1E2D3F)
private val ConcGold = Color(0xFFF3C669)
private val ConcGoldDeep = Color(0xFFD4A349)
private val ConcTextPrimary = Color(0xFFF5F2EB)
private val ConcTextSecondary = Color(0xFFA0AEC0)

private val ConcHighlightStyle = SpanStyle(
    background = ConcGold,
    color = ConcNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val concordanceExamples = listOf(
    "espada",
    "palabra de Dios",
    "fe obras",
    "gracia",
    "pacto",
    "amor"
)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ConcordanciaScreen(
    query: String,
    searchMode: ConcordanceSearchMode,
    scopeType: ConcordanceScopeType,
    scopeBook: String,
    selectedVersionCode: String,
    availableVersions: List<BibleVersionOption>,
    searchResult: ConcordanceSearchResult,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onSelectMode: (ConcordanceSearchMode) -> Unit,
    onSelectScopeType: (ConcordanceScopeType) -> Unit,
    onSelectScopeBook: (String) -> Unit,
    onSelectVersionCode: (String) -> Unit,
    onOpenVerseInBible: (ConcordanceMatch) -> Unit,
    onSendToNotes: (ConcordanceMatch) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val copiedMsg = stringResource(R.string.concordancia_copied_msg)

    var showBookSheet by remember { mutableStateOf(false) }
    var showVersionSheet by remember { mutableStateOf(false) }

    val trimmedQuery = query.trim()
    val hasActiveQuery = trimmedQuery.isNotEmpty()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Encabezado + selector rápido de traducción
        item(contentType = "conc_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = ConcCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, ConcGold.copy(alpha = 0.55f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = ConcNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ConcGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(46.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                                    contentDescription = null,
                                    tint = ConcGold,
                                    modifier = Modifier.size(23.dp)
                                )
                            }
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = "Concordancia Bíblica",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = ConcGold,
                                modifier = Modifier.testTag("concordancia_header_title")
                            )
                            Text(
                                text = "Rastrea palabras y frases en los 66 libros con conteo exacto y salto directo a Biblia",
                                style = MaterialTheme.typography.bodySmall,
                                color = ConcTextSecondary
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Traducción base",
                            style = MaterialTheme.typography.labelLarge,
                            color = ConcTextSecondary
                        )
                        CompactGoldPillChip(
                            label = "Versión: $selectedVersionCode",
                            leadingIcon = Icons.Rounded.Translate,
                            fontWeight = FontWeight.Bold,
                            onClick = { showVersionSheet = true },
                            containerColor = ConcNightBg,
                            contentColor = ConcGold,
                            borderColor = ConcGold.copy(alpha = 0.7f),
                            modifier = Modifier.testTag("concordancia_version_chip")
                        )
                    }
                }
            }
        }

        // 2. Buscador principal + Modo de búsqueda + Alcance
        item(contentType = "conc_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar palabra o frase (ej. espada, palabra de Dios, fe obras)…",
                            color = ConcTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ConcGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = onClearQuery,
                                modifier = Modifier.testTag("concordancia_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = ConcTextSecondary
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ConcGold,
                        unfocusedBorderColor = ConcBorderSubtle,
                        focusedContainerColor = ConcCardBg,
                        unfocusedContainerColor = ConcCardBg,
                        focusedTextColor = ConcTextPrimary,
                        unfocusedTextColor = ConcTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concordancia_search_input")
                )

                Text(
                    text = "Modo de búsqueda",
                    style = MaterialTheme.typography.labelMedium,
                    color = ConcTextSecondary
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = ConcordanceSearchMode.entries,
                        key = { it.name },
                        contentType = { "conc_mode_chip" }
                    ) { mode ->
                        val selected = mode == searchMode
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectMode(mode) },
                            leadingIcon = if (selected) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = ConcNightBg,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    text = mode.label,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ConcCardBg,
                                labelColor = ConcTextPrimary,
                                selectedContainerColor = ConcGold,
                                selectedLabelColor = ConcNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ConcBorderSubtle,
                                selectedBorderColor = ConcGold
                            ),
                            modifier = Modifier.testTag("concordancia_mode_${mode.name}")
                        )
                    }
                }

                Text(
                    text = "Alcance",
                    style = MaterialTheme.typography.labelMedium,
                    color = ConcTextSecondary
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = ConcordanceScopeType.entries,
                        key = { it.name },
                        contentType = { "conc_scope_chip" }
                    ) { scope ->
                        val selected = scope == scopeType
                        val chipLabel = if (scope == ConcordanceScopeType.BOOK && scopeBook.isNotBlank()) {
                            "Libro: $scopeBook"
                        } else {
                            scope.label
                        }
                        FilterChip(
                            selected = selected,
                            onClick = {
                                if (scope == ConcordanceScopeType.BOOK) {
                                    onSelectScopeType(ConcordanceScopeType.BOOK)
                                    showBookSheet = true
                                } else {
                                    onSelectScopeType(scope)
                                }
                            },
                            leadingIcon = if (scope == ConcordanceScopeType.BOOK) {
                                {
                                    Icon(
                                        imageVector = Icons.Rounded.FilterList,
                                        contentDescription = null,
                                        tint = if (selected) ConcNightBg else ConcGold,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            } else null,
                            label = {
                                Text(
                                    text = chipLabel,
                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ConcCardBg,
                                labelColor = ConcTextPrimary,
                                selectedContainerColor = ConcGold,
                                selectedLabelColor = ConcNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selected,
                                borderColor = ConcBorderSubtle,
                                selectedBorderColor = ConcGold
                            ),
                            modifier = Modifier.testTag("concordancia_scope_${scope.name}")
                        )
                    }
                }
            }
        }

        // 3. Estado inicial, conteo y resultados o estado vacío
        if (!hasActiveQuery) {
            item(contentType = "conc_initial_examples") {
                Surface(
                    color = ConcCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, ConcBorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Consultas rápidas sugeridas",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ConcGold
                        )
                        Text(
                            text = "Escribe una o más palabras para contar apariciones totales y explorar cada versículo en contexto.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ConcTextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            concordanceExamples.forEach { example ->
                                CompactGoldPillChip(
                                    label = example,
                                    onClick = { onQueryChange(example) },
                                    containerColor = ConcNightBg,
                                    contentColor = ConcGold,
                                    borderColor = ConcGoldDeep.copy(alpha = 0.6f),
                                    modifier = Modifier.testTag("concordancia_example_$example")
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // Encabezado con conteo total de apariciones, versículos y libros
            item(contentType = "conc_summary") {
                Surface(
                    color = ConcCardBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, ConcGold.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("concordancia_summary_banner")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${searchResult.totalOccurrences} apariciones · ${searchResult.matchedVersesCount} versículos · ${searchResult.matchedBooksCount} libros",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = ConcGold
                        )
                        val scopeDesc = if (scopeType == ConcordanceScopeType.BOOK) scopeBook else scopeType.label
                        Text(
                            text = "Modo: ${searchMode.label} · Alcance: $scopeDesc · Base: $selectedVersionCode",
                            style = MaterialTheme.typography.labelSmall,
                            color = ConcTextSecondary
                        )
                    }
                }
            }

            if (searchResult.matches.isEmpty()) {
                item(contentType = "conc_empty") {
                    Surface(
                        color = ConcCardBg,
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(1.dp, ConcBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("concordancia_empty_state")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                                contentDescription = null,
                                tint = ConcGold,
                                modifier = Modifier.size(38.dp)
                            )
                            Text(
                                text = "Sin coincidencias para «$trimmedQuery»",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = ConcTextPrimary,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "Prueba cambiando el modo a «Cualquier palabra», ampliando el alcance a «Toda la Biblia» o revisando otro término.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ConcTextSecondary,
                                textAlign = TextAlign.Center
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (scopeType != ConcordanceScopeType.ALL) {
                                    OutlinedButton(
                                        onClick = { onSelectScopeType(ConcordanceScopeType.ALL) },
                                        border = BorderStroke(1.dp, ConcGold.copy(alpha = 0.7f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ConcGold),
                                        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
                                    ) {
                                        Text("Toda la Biblia")
                                    }
                                }
                                Button(
                                    onClick = onClearQuery,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = ConcGold,
                                        contentColor = ConcNightBg
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("concordancia_empty_clear")
                                ) {
                                    Text("Limpiar búsqueda", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            } else {
                items(
                    items = searchResult.matches,
                    key = { "${it.versionCode}_${it.verse.book}_${it.verse.chapter}_${it.verse.verse}" },
                    contentType = { "conc_match_card" }
                ) { match ->
                    ConcordanceMatchCard(
                        match = match,
                        highlightTerms = searchResult.highlightTerms,
                        exactHighlightPhrase = searchResult.exactHighlightPhrase,
                        onOpenInBible = { onOpenVerseInBible(match) },
                        onCopy = {
                            val txt = match.verse.textForVersion(match.versionCode)
                            clipboard.setText(
                                AnnotatedString("«$txt» — ${match.verse.reference} (${match.versionCode})")
                            )
                            onShowMessage(copiedMsg)
                        },
                        onSendToNotes = { onSendToNotes(match) }
                    )
                }
            }
        }
    }

    if (showBookSheet) {
        ConcordanceBookPickerSheet(
            selectedBook = scopeBook,
            onSelectBook = { book ->
                onSelectScopeBook(book)
                showBookSheet = false
            },
            onDismiss = { showBookSheet = false }
        )
    }

    if (showVersionSheet) {
        ConcordanceVersionPickerSheet(
            versions = availableVersions,
            selectedVersionCode = selectedVersionCode,
            onSelectVersion = { code ->
                onSelectVersionCode(code)
                showVersionSheet = false
            },
            onDismiss = { showVersionSheet = false }
        )
    }
}

@Composable
private fun ConcordanceMatchCard(
    match: ConcordanceMatch,
    highlightTerms: List<String>,
    exactHighlightPhrase: String?,
    onOpenInBible: () -> Unit,
    onCopy: () -> Unit,
    onSendToNotes: () -> Unit
) {
    val verseText = match.verse.textForVersion(match.versionCode)
    val highlightedVerse = remember(verseText, highlightTerms, exactHighlightPhrase) {
        SearchTextUtils.buildHighlightedTermsText(
            text = verseText,
            terms = highlightTerms,
            exactPhrase = exactHighlightPhrase,
            highlightStyle = ConcHighlightStyle
        )
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ConcCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, ConcBorderSubtle),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onOpenInBible)
            .testTag("concordancia_card_${match.verse.book}_${match.verse.chapter}_${match.verse.verse}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ConcGold,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = "${match.verse.reference} - ${match.versionCode}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ConcNightBg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                CompactGoldPillChip(
                    label = if (match.occurrenceCount > 1) "${match.occurrenceCount} coincidencias" else "Ir al pasaje",
                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = onOpenInBible,
                    containerColor = ConcNightBg,
                    contentColor = ConcGold,
                    borderColor = ConcGoldDeep.copy(alpha = 0.6f)
                )
            }

            Text(
                text = highlightedVerse,
                style = MaterialTheme.typography.bodyLarge,
                color = ConcTextPrimary
            )

            HorizontalDivider(color = ConcBorderSubtle)

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopy,
                    border = BorderStroke(1.dp, ConcGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ConcGold),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copiar")
                }

                Button(
                    onClick = onSendToNotes,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ConcGold,
                        contentColor = ConcNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Notas", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConcordanceBookPickerSheet(
    selectedBook: String,
    onSelectBook: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var bookSearch by remember { mutableStateOf("") }
    var activeTestament by remember {
        mutableStateOf(BibleCatalog.bookSpec(selectedBook)?.testament ?: Testament.OT)
    }

    val filteredBooks = remember(bookSearch, activeTestament) {
        if (bookSearch.isNotBlank()) {
            BibleCatalog.filterBooks(bookSearch, null)
        } else {
            BibleCatalog.filterBooks("", activeTestament)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ConcCardBg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = ConcGoldDeep) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Elegir libro para Concordancia",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ConcGold
            )

            OutlinedTextField(
                value = bookSearch,
                onValueChange = { bookSearch = it },
                placeholder = { Text("Buscar libro (ej. Hebreos, Salmos…)", color = ConcTextSecondary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = ConcGold) },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = ConcGold,
                    unfocusedBorderColor = ConcBorderSubtle,
                    focusedContainerColor = ConcNightBg,
                    unfocusedContainerColor = ConcNightBg,
                    focusedTextColor = ConcTextPrimary,
                    unfocusedTextColor = ConcTextPrimary
                ),
                modifier = Modifier.fillMaxWidth()
            )

            if (bookSearch.isBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Testament.entries.forEach { t ->
                        val isSel = t == activeTestament
                        FilterChip(
                            selected = isSel,
                            onClick = { activeTestament = t },
                            label = { Text(t.label, fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = ConcNightBg,
                                labelColor = ConcTextPrimary,
                                selectedContainerColor = ConcGold,
                                selectedLabelColor = ConcNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSel,
                                borderColor = ConcBorderSubtle,
                                selectedBorderColor = ConcGold
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(filteredBooks, key = { it.name }) { spec ->
                    val isSel = spec.name == selectedBook
                    Surface(
                        color = if (isSel) ConcGold.copy(alpha = 0.16f) else ConcNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, if (isSel) ConcGold else ConcBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onSelectBook(spec.name) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = spec.name,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSel) ConcGold else ConcTextPrimary
                            )
                            Text(
                                text = "${spec.chapterCount} cap.",
                                style = MaterialTheme.typography.labelSmall,
                                color = ConcTextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ConcordanceVersionPickerSheet(
    versions: List<BibleVersionOption>,
    selectedVersionCode: String,
    onSelectVersion: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ConcCardBg,
        dragHandle = { BottomSheetDefaults.DragHandle(color = ConcGoldDeep) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Seleccionar traducción para Concordancia",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ConcGold
            )
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(versions, key = { it.code }) { version ->
                    val isSel = version.code == selectedVersionCode
                    Surface(
                        color = if (isSel) ConcGold.copy(alpha = 0.16f) else ConcNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isSel) ConcGold else ConcBorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectVersion(version.code) }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${version.code} · ${version.name}",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSel) ConcGold else ConcTextPrimary
                                )
                                Text(
                                    text = version.description,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ConcTextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (isSel) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = "Activa",
                                    tint = ConcGold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
