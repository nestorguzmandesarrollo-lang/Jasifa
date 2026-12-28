package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items as gridItems
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FilterAlt
import androidx.compose.material.icons.rounded.FormatListNumbered
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.example.data.BibleVerse
import com.example.ui.theme.RadiantCreamGold

private val HierNightBg = Color(0xFF0A111A)
private val HierCardBg = Color(0xFF131E2C)
private val HierGold = Color(0xFFF3C669)
private val HierGoldDeep = Color(0xFFD4A349)
private val HierTextSecondary = Color(0xFFA0AEC0)

@Composable
fun BibliaHierarchicalSelector(
    selectedBook: String,
    selectedChapter: Int,
    selectedVerseNumber: Int?,
    selectedVersionCode: String,
    loadedChaptersForBook: Set<Int>,
    verses: List<BibleVerse>,
    filterToSelectedVerse: Boolean,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerseAndScroll: (Int) -> Unit,
    onToggleFilterToSelectedVerse: () -> Unit,
    modifier: Modifier = Modifier
) {
    var booksExpanded by remember { mutableStateOf(true) }
    val activeBookSpec = remember(selectedBook) { BibleCatalog.bookSpec(selectedBook) }
    val totalChapters = activeBookSpec?.chapterCount ?: 1
    val chaptersList = remember(selectedBook, totalChapters) { (1..totalChapters).toList() }

    val fallbackVerseCount = remember(selectedBook, selectedChapter) {
        BibleCatalog.verseCount(selectedBook, selectedChapter)
    }
    val verseItems = remember(verses, selectedBook, selectedChapter, fallbackVerseCount, selectedVersionCode) {
        if (verses.isNotEmpty()) {
            verses.map { v ->
                val text = v.textForVersion(v.activeVersionKey(selectedVersionCode))
                v.verse to text
            }
        } else {
            (1..fallbackVerseCount).map { num -> num to "" }
        }
    }

    val bookGridState = rememberLazyGridState()
    val chapterListState = rememberLazyListState()
    val verseListState = rememberLazyListState()

    LaunchedEffect(selectedBook, booksExpanded) {
        if (booksExpanded) {
            val idx = BibleCatalog.allBooks.indexOfFirst { it.name == selectedBook }
            if (idx >= 0) {
                bookGridState.animateScrollToItem(idx)
            }
        }
    }

    LaunchedEffect(selectedBook, selectedChapter) {
        val chIdx = (selectedChapter - 1).coerceIn(0, (chaptersList.size - 1).coerceAtLeast(0))
        if (chaptersList.isNotEmpty()) {
            chapterListState.animateScrollToItem(chIdx)
        }
    }

    LaunchedEffect(selectedBook, selectedChapter, selectedVerseNumber, verseItems.size) {
        if (selectedVerseNumber != null && verseItems.isNotEmpty()) {
            val vIdx = verseItems.indexOfFirst { it.first == selectedVerseNumber }
            if (vIdx >= 0) {
                verseListState.animateScrollToItem(vIdx)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. BLOQUE SUPERIOR: LIBROS EN CUADRÍCULA (66 libros)
        Card(
            colors = CardDefaults.cardColors(containerColor = HierCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, HierGoldDeep.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .testTag("biblia_books_grid_card")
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = HierGold,
                            modifier = Modifier.size(19.dp)
                        )
                        Text(
                            text = "Libros",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RadiantCreamGold
                        )
                        Surface(
                            color = HierGold,
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.testTag("biblia_active_book_indicator")
                        ) {
                            Text(
                                text = selectedBook,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = HierNightBg,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                            )
                        }
                    }

                    IconButton(
                        onClick = { booksExpanded = !booksExpanded },
                        modifier = Modifier.testTag("biblia_toggle_books_grid")
                    ) {
                        Icon(
                            imageVector = if (booksExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (booksExpanded) "Contraer libros" else "Desplegar libros",
                            tint = HierGold
                        )
                    }
                }

                AnimatedVisibility(visible = booksExpanded) {
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val columnsCount = if (maxWidth >= 460.dp) 4 else 3
                        LazyVerticalGrid(
                            state = bookGridState,
                            columns = GridCells.Fixed(columnsCount),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 220.dp)
                                .testTag("biblia_books_grid")
                        ) {
                            gridItems(
                                items = BibleCatalog.allBooks,
                                key = { it.name },
                                contentType = { "bible_book_cell" }
                            ) { spec ->
                                val isSelected = spec.name == selectedBook
                                val displayLabel = remember(spec.name, columnsCount) {
                                    compactBookCellLabel(spec.name, columnsCount)
                                }
                                Surface(
                                    color = if (isSelected) HierGold else HierNightBg,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(
                                        width = if (isSelected) 1.5.dp else 1.dp,
                                        color = if (isSelected) HierGold else MaterialTheme.colorScheme.outlineVariant
                                    ),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { onSelectBook(spec.name) }
                                        .testTag("biblia_book_cell_${spec.name}")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                                    ) {
                                        Text(
                                            text = displayLabel,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                            color = if (isSelected) HierNightBg else RadiantCreamGold,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. BLOQUE INTERMEDIO: CAPÍTULOS EN LISTA VERTICAL
        Card(
            colors = CardDefaults.cardColors(containerColor = HierCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, HierGoldDeep.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .testTag("biblia_chapters_list_card")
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
                    AnimatedContent(
                        targetState = selectedBook to totalChapters,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "chapters_header_transition"
                    ) { (_, count) ->
                        Text(
                            text = "Capítulos (1-$count)",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = RadiantCreamGold,
                            modifier = Modifier.testTag("biblia_chapters_title")
                        )
                    }

                    Surface(
                        color = HierNightBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, HierGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "$selectedBook · Cap. $selectedChapter",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = HierGold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                LazyColumn(
                    state = chapterListState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 188.dp)
                        .testTag("biblia_chapters_list")
                ) {
                    items(
                        items = chaptersList,
                        key = { "${selectedBook}_ch_$it" },
                        contentType = { "bible_chapter_row" }
                    ) { ch ->
                        val isSelected = ch == selectedChapter
                        val hasLoaded = ch in loadedChaptersForBook
                        Surface(
                            color = if (isSelected) HierGold.copy(alpha = 0.16f) else HierNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) HierGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectChapter(ch) }
                                .testTag("chapter_button_$ch")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Capítulo $ch",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = when {
                                        isSelected -> HierGold
                                        hasLoaded -> RadiantCreamGold
                                        else -> HierTextSecondary
                                    }
                                )

                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.ChevronRight,
                                    contentDescription = if (isSelected) "Capítulo activo" else null,
                                    tint = if (isSelected) HierGold else HierTextSecondary.copy(alpha = 0.65f),
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. BLOQUE INFERIOR: VERSÍCULOS EN LISTA VERTICAL
        Card(
            colors = CardDefaults.cardColors(containerColor = HierCardBg),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            border = BorderStroke(1.dp, HierGoldDeep.copy(alpha = 0.55f)),
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize()
                .testTag("biblia_verses_list_card")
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
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FormatListNumbered,
                            contentDescription = null,
                            tint = HierGold,
                            modifier = Modifier.size(18.dp)
                        )
                        AnimatedContent(
                            targetState = Triple(selectedBook, selectedChapter, verseItems.size),
                            transitionSpec = { fadeIn() togetherWith fadeOut() },
                            label = "verses_header_transition"
                        ) { (_, _, count) ->
                            Text(
                                text = "Versículos (1-$count)",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = RadiantCreamGold,
                                modifier = Modifier.testTag("biblia_verses_title")
                            )
                        }
                    }

                    if (selectedVerseNumber != null) {
                        CompactGoldPillChip(
                            label = if (filterToSelectedVerse) "Solo v.$selectedVerseNumber" else "v.$selectedVerseNumber",
                            leadingIcon = Icons.Rounded.FilterAlt,
                            iconTint = if (filterToSelectedVerse) HierNightBg else HierGold,
                            onClick = onToggleFilterToSelectedVerse,
                            containerColor = if (filterToSelectedVerse) HierGold else HierNightBg,
                            contentColor = if (filterToSelectedVerse) HierNightBg else HierGold,
                            borderColor = HierGold.copy(alpha = 0.65f),
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("biblia_toggle_filter_single_verse")
                        )
                    }
                }

                LazyColumn(
                    state = verseListState,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 188.dp)
                        .testTag("biblia_verses_list")
                ) {
                    items(
                        items = verseItems,
                        key = { "${selectedBook}_${selectedChapter}_v_${it.first}" },
                        contentType = { "bible_verse_row" }
                    ) { (verseNum, previewText) ->
                        val isSelected = verseNum == selectedVerseNumber
                        Surface(
                            color = if (isSelected) HierGold else HierNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (isSelected) 1.5.dp else 1.dp,
                                color = if (isSelected) HierGold else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onSelectVerseAndScroll(verseNum) }
                                .testTag("verse_jump_$verseNum")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 11.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Text(
                                        text = "Versículo $verseNum",
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) HierNightBg else RadiantCreamGold
                                    )
                                    if (previewText.isNotBlank()) {
                                        Text(
                                            text = previewText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = if (isSelected) {
                                                HierNightBg.copy(alpha = 0.8f)
                                            } else {
                                                HierTextSecondary
                                            },
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))

                                Icon(
                                    imageVector = if (isSelected) Icons.Rounded.ArrowDownward else Icons.Rounded.ChevronRight,
                                    contentDescription = if (isSelected) "Versículo activo" else null,
                                    tint = if (isSelected) HierNightBg else HierTextSecondary.copy(alpha = 0.65f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun compactBookCellLabel(bookName: String, columnsCount: Int): String {
    if (columnsCount >= 4 && bookName.length > 10) {
        return when (bookName) {
            "Deuteronomio" -> "Deut."
            "1 Crónicas" -> "1 Crón."
            "2 Crónicas" -> "2 Crón."
            "Eclesiastés" -> "Ecles."
            "Lamentaciones" -> "Lam."
            "1 Corintios" -> "1 Cor."
            "2 Corintios" -> "2 Cor."
            "Filipenses" -> "Fil."
            "Colosenses" -> "Col."
            "1 Tesalonicenses" -> "1 Tes."
            "2 Tesalonicenses" -> "2 Tes."
            "Apocalipsis" -> "Apoc."
            else -> bookName
        }
    }
    if (bookName.length > 13) {
        return when (bookName) {
            "1 Tesalonicenses" -> "1 Tesal."
            "2 Tesalonicenses" -> "2 Tesal."
            else -> bookName
        }
    }
    return bookName
}
