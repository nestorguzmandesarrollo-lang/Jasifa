package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BibleCatalog
import com.example.data.BibleExtractCatalog
import com.example.data.ExtractBrowserStep
import com.example.data.ExtractBrowserUiState
import com.example.data.Testament
import com.example.ui.theme.RadiantCreamGold

private val BrowserNightBg = Color(0xFF0A111A)
private val BrowserCardBg = Color(0xFF131E2C)
private val BrowserGold = Color(0xFFF3C669)
private val BrowserGoldDeep = Color(0xFFD4A349)
private val BrowserTextPrimary = Color(0xFFF5F2EB)
private val BrowserTextSecondary = Color(0xFFA0AEC0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtractBibleBrowserCard(
    state: ExtractBrowserUiState,
    onToggleExpanded: () -> Unit,
    onOpenAtStep: (ExtractBrowserStep) -> Unit,
    onSelectTestament: (Testament?) -> Unit,
    onBookFilterChange: (String) -> Unit,
    onToggleVersePreviews: () -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isHighlighted = state.isExpanded || state.selectedVerse != null
    val borderColor = if (isHighlighted) {
        BrowserGold.copy(alpha = 0.72f)
    } else {
        MaterialTheme.colorScheme.outlineVariant
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = BrowserCardBg),
        border = BorderStroke(1.dp, borderColor),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .testTag("extraer_bible_browser_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cabecera compacta con ruta navegable Libro > Capítulo > Versículo
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggleExpanded() }
                    .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = BrowserNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, BrowserGoldDeep.copy(alpha = 0.55f))
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = BrowserGold,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(18.dp)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Explorar Biblia (66 libros)",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = BrowserTextSecondary
                        )

                        if (state.selectedBook == null) {
                            Text(
                                text = "Libro › Capítulo › Versículo",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = RadiantCreamGold,
                                modifier = Modifier.testTag("extraer_browser_breadcrumb_empty")
                            )
                        } else {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                itemVerticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.testTag("extraer_browser_breadcrumb")
                            ) {
                                BreadcrumbSegmentChip(
                                    label = state.selectedBook,
                                    isActive = state.isExpanded && state.step == ExtractBrowserStep.BOOKS,
                                    isAccentFilled = false,
                                    onClick = { onOpenAtStep(ExtractBrowserStep.BOOKS) },
                                    testTag = "extraer_crumb_book"
                                )

                                if (state.selectedChapter != null) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = BrowserGoldDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    BreadcrumbSegmentChip(
                                        label = "Capítulo ${state.selectedChapter}",
                                        isActive = state.isExpanded && state.step == ExtractBrowserStep.CHAPTERS,
                                        isAccentFilled = false,
                                        onClick = { onOpenAtStep(ExtractBrowserStep.CHAPTERS) },
                                        testTag = "extraer_crumb_chapter"
                                    )
                                }

                                if (state.selectedVerse != null) {
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = BrowserGoldDeep,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    BreadcrumbSegmentChip(
                                        label = "Versículo ${state.selectedVerse}",
                                        isActive = state.isExpanded && state.step == ExtractBrowserStep.VERSES,
                                        isAccentFilled = true,
                                        onClick = { onOpenAtStep(ExtractBrowserStep.VERSES) },
                                        testTag = "extraer_crumb_verse"
                                    )
                                }
                            }
                        }
                    }
                }

                IconButton(
                    onClick = onToggleExpanded,
                    modifier = Modifier.testTag("extraer_browser_toggle")
                ) {
                    Icon(
                        imageVector = if (state.isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (state.isExpanded) "Contraer selector de Biblia" else "Desplegar selector de Biblia",
                        tint = BrowserGold
                    )
                }
            }

            AnimatedVisibility(visible = state.isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    // Indicador de pasos: 1. Libros | 2. Capítulos | 3. Versículos
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExtractBrowserStep.entries.forEachIndexed { idx, step ->
                            val enabled = when (step) {
                                ExtractBrowserStep.BOOKS -> true
                                ExtractBrowserStep.CHAPTERS -> state.selectedBook != null
                                ExtractBrowserStep.VERSES -> state.selectedBook != null && state.selectedChapter != null
                            }
                            val selected = state.step == step
                            Surface(
                                color = when {
                                    selected -> BrowserGold
                                    enabled -> BrowserNightBg
                                    else -> BrowserNightBg.copy(alpha = 0.45f)
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    width = 1.dp,
                                    color = when {
                                        selected -> BrowserGold
                                        enabled -> BrowserGoldDeep.copy(alpha = 0.45f)
                                        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = enabled) { onOpenAtStep(step) }
                                    .testTag("extraer_step_${step.name.lowercase()}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${idx + 1}. ${step.label}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = when {
                                            selected -> BrowserNightBg
                                            enabled -> RadiantCreamGold
                                            else -> BrowserTextSecondary.copy(alpha = 0.45f)
                                        },
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    when (state.step) {
                        ExtractBrowserStep.BOOKS -> BrowserBooksStep(
                            state = state,
                            onSelectTestament = onSelectTestament,
                            onBookFilterChange = onBookFilterChange,
                            onSelectBook = onSelectBook
                        )

                        ExtractBrowserStep.CHAPTERS -> BrowserChaptersStep(
                            state = state,
                            onBackToBooks = { onOpenAtStep(ExtractBrowserStep.BOOKS) },
                            onSelectChapter = onSelectChapter
                        )

                        ExtractBrowserStep.VERSES -> BrowserVersesStep(
                            state = state,
                            onBackToChapters = { onOpenAtStep(ExtractBrowserStep.CHAPTERS) },
                            onTogglePreviews = onToggleVersePreviews,
                            onSelectVerse = onSelectVerse
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BreadcrumbSegmentChip(
    label: String,
    isActive: Boolean,
    isAccentFilled: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val bgColor = when {
        isAccentFilled || isActive -> BrowserGold
        else -> BrowserNightBg
    }
    val textColor = when {
        isAccentFilled || isActive -> BrowserNightBg
        else -> RadiantCreamGold
    }
    Surface(
        color = bgColor,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, BrowserGold.copy(alpha = if (isActive || isAccentFilled) 1f else 0.5f)),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BrowserBooksStep(
    state: ExtractBrowserUiState,
    onSelectTestament: (Testament?) -> Unit,
    onBookFilterChange: (String) -> Unit,
    onSelectBook: (String) -> Unit
) {
    val filteredBooks = remember(state.testamentFilter, state.bookFilterQuery) {
        BibleExtractCatalog.filterBooks(state.testamentFilter, state.bookFilterQuery)
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            val filters = listOf(
                null to "Todos (66)",
                Testament.OT to "Antiguo T. (39)",
                Testament.NT to "Nuevo T. (27)"
            )
            filters.forEach { (testament, label) ->
                val isSelected = state.testamentFilter == testament
                CompactGoldPillChip(
                    label = label,
                    onClick = { onSelectTestament(testament) },
                    containerColor = if (isSelected) BrowserGold else BrowserNightBg,
                    contentColor = if (isSelected) BrowserNightBg else RadiantCreamGold,
                    borderColor = if (isSelected) BrowserGold else BrowserGoldDeep.copy(alpha = 0.45f),
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    modifier = Modifier.testTag("extraer_testament_${testament?.name ?: "ALL"}")
                )
            }
        }

        OutlinedTextField(
            value = state.bookFilterQuery,
            onValueChange = onBookFilterChange,
            placeholder = {
                Text(
                    text = "Filtrar libro (ej. Salmos, Hebreos)...",
                    color = BrowserTextSecondary
                )
            },
            leadingIcon = {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = BrowserGold,
                    modifier = Modifier.size(18.dp)
                )
            },
            trailingIcon = {
                if (state.bookFilterQuery.isNotEmpty()) {
                    IconButton(onClick = { onBookFilterChange("") }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Limpiar filtro de libro",
                            tint = BrowserTextSecondary
                        )
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = BrowserGold,
                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                focusedContainerColor = BrowserNightBg,
                unfocusedContainerColor = BrowserNightBg,
                focusedTextColor = BrowserTextPrimary,
                unfocusedTextColor = BrowserTextPrimary
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("extraer_book_filter_input")
        )

        if (filteredBooks.isEmpty()) {
            Text(
                text = "No hay libros que coincidan con «${state.bookFilterQuery}».",
                style = MaterialTheme.typography.bodySmall,
                color = BrowserTextSecondary,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        } else {
            val rows = remember(filteredBooks) { filteredBooks.chunked(3) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    rows.forEach { rowSpecs ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowSpecs.forEach { spec ->
                                val isSelected = spec.name == state.selectedBook
                                Surface(
                                    color = if (isSelected) BrowserGold else BrowserNightBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) BrowserGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectBook(spec.name) }
                                        .testTag("extraer_book_${spec.name}")
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = spec.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) BrowserNightBg else RadiantCreamGold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${spec.chapterCount} cap.",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = if (isSelected) BrowserNightBg.copy(alpha = 0.8f) else BrowserTextSecondary
                                        )
                                    }
                                }
                            }
                            repeat(3 - rowSpecs.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserChaptersStep(
    state: ExtractBrowserUiState,
    onBackToBooks: () -> Unit,
    onSelectChapter: (Int) -> Unit
) {
    val bookName = state.selectedBook ?: return
    val spec = remember(bookName) { BibleCatalog.bookSpec(bookName) }
    val chapterCount = spec?.chapterCount ?: 1
    val chapterRows = remember(bookName, chapterCount) { (1..chapterCount).toList().chunked(5) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "$bookName · Elige capítulo",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RadiantCreamGold
                )
                spec?.let {
                    Text(
                        text = "${it.testament.label} · $chapterCount capítulos",
                        style = MaterialTheme.typography.labelSmall,
                        color = BrowserTextSecondary
                    )
                }
            }
            CompactGoldPillChip(
                label = "Libros",
                onClick = onBackToBooks,
                leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                iconTint = BrowserGold,
                containerColor = BrowserNightBg,
                contentColor = BrowserGold,
                borderColor = BrowserGoldDeep.copy(alpha = 0.55f),
                modifier = Modifier.testTag("extraer_back_to_books")
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 240.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chapterRows.forEach { rowChapters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rowChapters.forEach { ch ->
                            val isSelected = ch == state.selectedChapter
                            Surface(
                                color = if (isSelected) BrowserGold else BrowserNightBg,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(
                                    1.dp,
                                    if (isSelected) BrowserGold else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onSelectChapter(ch) }
                                    .testTag("extraer_chapter_$ch")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(vertical = 10.dp)
                                ) {
                                    Text(
                                        text = ch.toString(),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) BrowserNightBg else RadiantCreamGold,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                        repeat(5 - rowChapters.size) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BrowserVersesStep(
    state: ExtractBrowserUiState,
    onBackToChapters: () -> Unit,
    onTogglePreviews: () -> Unit,
    onSelectVerse: (Int) -> Unit
) {
    val bookName = state.selectedBook ?: return
    val chapter = state.selectedChapter ?: return

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$bookName $chapter · Elige versículo",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = RadiantCreamGold
                )
                Text(
                    text = "${state.chapterVerses.size} versículos",
                    style = MaterialTheme.typography.labelSmall,
                    color = BrowserTextSecondary
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactGoldPillChip(
                    label = "Vista",
                    onClick = onTogglePreviews,
                    leadingIcon = Icons.Rounded.Visibility,
                    iconTint = if (state.showVersePreviews) BrowserNightBg else BrowserGold,
                    containerColor = if (state.showVersePreviews) BrowserGold else BrowserNightBg,
                    contentColor = if (state.showVersePreviews) BrowserNightBg else BrowserGold,
                    borderColor = BrowserGoldDeep.copy(alpha = 0.6f),
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("extraer_toggle_verse_preview")
                )

                CompactGoldPillChip(
                    label = "Cap.",
                    onClick = onBackToChapters,
                    leadingIcon = Icons.AutoMirrored.Rounded.ArrowBack,
                    iconTint = BrowserGold,
                    containerColor = BrowserNightBg,
                    contentColor = BrowserGold,
                    borderColor = BrowserGoldDeep.copy(alpha = 0.55f),
                    modifier = Modifier.testTag("extraer_back_to_chapters")
                )
            }
        }

        if (state.showVersePreviews) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    state.chapterVerses.forEach { item ->
                        val isSelected = item.verseNumber == state.selectedVerse
                        Surface(
                            color = if (isSelected) BrowserGold.copy(alpha = 0.14f) else BrowserNightBg,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isSelected) BrowserGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onSelectVerse(item.verseNumber) }
                                .testTag("extraer_verse_${item.verseNumber}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    color = if (isSelected) BrowserGold else BrowserCardBg,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) BrowserGold else BrowserGoldDeep.copy(alpha = 0.5f)
                                    )
                                ) {
                                    Text(
                                        text = item.verseNumber.toString(),
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) BrowserNightBg else BrowserGold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = item.previewText ?: "Tocar para extraer $bookName $chapter:${item.verseNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = if (isSelected) BrowserTextPrimary else BrowserTextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            val verseRows = remember(state.chapterVerses) { state.chapterVerses.chunked(5) }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 260.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    verseRows.forEach { rowItems ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            rowItems.forEach { item ->
                                val isSelected = item.verseNumber == state.selectedVerse
                                Surface(
                                    color = if (isSelected) BrowserGold else BrowserNightBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isSelected) BrowserGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .minimumInteractiveComponentSize()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectVerse(item.verseNumber) }
                                        .testTag("extraer_verse_${item.verseNumber}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 10.dp)
                                    ) {
                                        Text(
                                            text = item.verseNumber.toString(),
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isSelected) BrowserNightBg else RadiantCreamGold,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                            repeat(5 - rowItems.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}
