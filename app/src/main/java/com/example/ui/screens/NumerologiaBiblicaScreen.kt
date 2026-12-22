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
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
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
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleNumerologyCatalog
import com.example.data.BibleNumerologyEntry
import com.example.ui.ActiveBiblePreviewState
import com.example.ui.components.CompactGoldPillChip

private val NumNightBg = Color(0xFF0A111A)
private val NumCardBg = Color(0xFF131E2C)
private val NumGold = Color(0xFFF3C669)
private val NumGoldDeep = Color(0xFFD4A349)
private val NumTextPrimary = Color(0xFFF5F2EB)
private val NumTextSecondary = Color(0xFFA0AEC0)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NumerologiaBiblicaScreen(
    query: String,
    entries: List<BibleNumerologyEntry>,
    biblePreviewState: ActiveBiblePreviewState,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: (BibleNumerologyEntry) -> Unit,
    onOpenTiposAntitipos: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val copiedMessage = stringResource(R.string.numerologia_copied_msg)
    val trimmedQuery = query.trim()

    var isCompactGrid by rememberSaveable { mutableStateOf(false) }
    var selectedGridEntry by remember { mutableStateOf<BibleNumerologyEntry?>(null) }

    val gridRows = remember(entries, isCompactGrid) {
        if (isCompactGrid) entries.chunked(2) else emptyList()
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Acceso rápido entre Tipos y Antitipos y Numerología Bíblica
        item(contentType = "num_study_switcher") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = NumCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NumGoldDeep.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenTiposAntitipos)
                        .testTag("num_switch_to_tipos")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = NumGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tipos y Antitipos",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = NumGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = NumGold,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NumGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("num_switch_active")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = null,
                            tint = NumNightBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Numerología Bíblica",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = NumNightBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Encabezado del apartado
        item(contentType = "num_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = NumCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, NumGold.copy(alpha = 0.5f)),
                shape = MaterialTheme.shapes.large
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = NumNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NumGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Pin,
                                contentDescription = null,
                                tint = NumGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Numerología Bíblica",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = NumGold,
                            modifier = Modifier.testTag("numerologia_header_title")
                        )
                        Text(
                            text = "Concentrado de simbolismo numérico literario y teológico en el Antiguo y Nuevo Testamento",
                            style = MaterialTheme.typography.bodySmall,
                            color = NumTextSecondary
                        )
                    }
                }
            }
        }

        // Buscador numérico, chips de acceso rápido y nota informativa
        item(contentType = "num_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar por número (ej. 3, 7, 12, 40)...",
                            color = NumTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = NumGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = onClearQuery,
                                modifier = Modifier.testTag("numerologia_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = NumTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Search
                    ),
                    keyboardActions = KeyboardActions(
                        onSearch = { focusManager.clearFocus() }
                    ),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NumGold,
                        unfocusedBorderColor = NumGoldDeep.copy(alpha = 0.45f),
                        focusedContainerColor = NumCardBg,
                        unfocusedContainerColor = NumCardBg,
                        focusedTextColor = NumTextPrimary,
                        unfocusedTextColor = NumTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numerologia_search_input")
                )

                // Fila horizontal de chips de acceso rápido
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(
                        items = BibleNumerologyCatalog.quickAccessNumbers,
                        key = { it },
                        contentType = { "num_quick_chip" }
                    ) { num ->
                        val numText = num.toString()
                        val isSelected = trimmedQuery == numText
                        Surface(
                            color = if (isSelected) NumGold else NumCardBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) NumGold else NumGoldDeep.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .defaultMinSize(minWidth = 48.dp, minHeight = 36.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    if (isSelected) onClearQuery() else onQueryChange(numText)
                                }
                                .testTag("numerologia_quick_chip_$numText")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                            ) {
                                Text(
                                    text = numText,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) NumNightBg else NumTextPrimary
                                )
                            }
                        }
                    }
                }

                // Nota informativa aclarando simbolismo literario/teológico (no adivinación/esoterismo)
                Surface(
                    color = NumCardBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, NumGoldDeep.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numerologia_disclaimer_card")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Info,
                            contentDescription = null,
                            tint = NumGold,
                            modifier = Modifier
                                .padding(top = 2.dp)
                                .size(18.dp)
                        )
                        Text(
                            text = BibleNumerologyCatalog.disclaimerText,
                            style = MaterialTheme.typography.bodySmall,
                            color = NumTextSecondary
                        )
                    }
                }

                // Contador + selector de vista apilada vs cuadrícula compacta
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val countText = if (trimmedQuery.isNotEmpty()) {
                        "${entries.size} resultado(s) para «$trimmedQuery»"
                    } else {
                        "${entries.size} números bíblicos simbólicos"
                    }
                    Text(
                        text = countText,
                        style = MaterialTheme.typography.labelLarge,
                        color = NumGold,
                        modifier = Modifier.testTag("numerologia_results_counter")
                    )

                    Surface(
                        color = if (isCompactGrid) NumGold else NumCardBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isCompactGrid) NumGold else NumGoldDeep.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { isCompactGrid = !isCompactGrid }
                            .testTag("numerologia_toggle_grid_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isCompactGrid) Icons.Rounded.ViewAgenda else Icons.Rounded.Apps,
                                contentDescription = null,
                                tint = if (isCompactGrid) NumNightBg else NumGold,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = if (isCompactGrid) "Tarjetas" else "Cuadrícula",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isCompactGrid) NumNightBg else NumGold
                            )
                        }
                    }
                }
            }
        }

        // Listado, cuadrícula o estado vacío
        if (entries.isEmpty()) {
            item(contentType = "num_empty") {
                Surface(
                    color = NumCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, NumGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("numerologia_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = null,
                            tint = NumGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "No hay registro para el número «$trimmedQuery»",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = NumTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Este concentrado reúne los números simbólicos principales de la Biblia (1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 12, 14, 24, 30, 40, 50, 70, 144, 666 y 1000).",
                            style = MaterialTheme.typography.bodySmall,
                            color = NumTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onClearQuery,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = NumGold,
                                contentColor = NumNightBg
                            ),
                            modifier = Modifier.testTag("numerologia_empty_clear_filter")
                        ) {
                            Text(
                                text = "Limpiar filtro",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else if (isCompactGrid) {
            items(
                items = gridRows,
                key = { row -> row.joinToString("_") { it.numberText } },
                contentType = { "num_grid_row" }
            ) { rowEntries ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    rowEntries.forEach { entry ->
                        NumerologyCompactGridTile(
                            entry = entry,
                            isExactMatch = trimmedQuery == entry.numberText,
                            onClick = { selectedGridEntry = entry },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowEntries.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(
                items = entries,
                key = { it.number },
                contentType = { "num_card" }
            ) { entry ->
                NumerologyStudyCard(
                    entry = entry,
                    isExactMatch = trimmedQuery == entry.numberText,
                    biblePreviewState = biblePreviewState,
                    onOpenBibleReference = onOpenBibleReference,
                    onCopyEntry = {
                        val text = formatNumerologyForCopy(entry, biblePreviewState)
                        clipboard.setText(AnnotatedString(text))
                        onShowMessage(copiedMessage)
                    },
                    onSendToNotes = { onSendToNotes(entry) }
                )
            }
        }
    }

    selectedGridEntry?.let { entry ->
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedGridEntry = null },
            sheetState = sheetState,
            containerColor = NumCardBg,
            contentColor = NumTextPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = NumGoldDeep) },
            modifier = Modifier.testTag("numerologia_detail_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Ficha de estudio · Número ${entry.numberText}",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = NumGold
                    )
                    IconButton(onClick = { selectedGridEntry = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar ficha",
                            tint = NumGold
                        )
                    }
                }
                NumerologyStudyCard(
                    entry = entry,
                    isExactMatch = trimmedQuery == entry.numberText,
                    biblePreviewState = biblePreviewState,
                    onOpenBibleReference = { ref ->
                        selectedGridEntry = null
                        onOpenBibleReference(ref)
                    },
                    onCopyEntry = {
                        val text = formatNumerologyForCopy(entry, biblePreviewState)
                        clipboard.setText(AnnotatedString(text))
                        onShowMessage(copiedMessage)
                    },
                    onSendToNotes = {
                        selectedGridEntry = null
                        onSendToNotes(entry)
                    }
                )
            }
        }
    }
}

@Composable
private fun NumerologyCompactGridTile(
    entry: BibleNumerologyEntry,
    isExactMatch: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = NumCardBg,
        shape = MaterialTheme.shapes.large,
        border = BorderStroke(
            width = if (isExactMatch) 1.5.dp else 1.dp,
            color = if (isExactMatch) NumGold else NumGoldDeep.copy(alpha = 0.45f)
        ),
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onClick)
            .testTag("numerologia_grid_tile_${entry.numberText}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NumGold,
                    shape = RoundedCornerShape(10.dp)
                ) {
                    Text(
                        text = entry.numberText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = NumNightBg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
                Text(
                    text = "${entry.keyRefs.size} citas",
                    style = MaterialTheme.typography.labelSmall,
                    color = NumGoldDeep
                )
            }
            Text(
                text = entry.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = NumTextPrimary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = entry.keyRefs.firstOrNull().orEmpty(),
                style = MaterialTheme.typography.labelSmall,
                color = NumGold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun NumerologyStudyCard(
    entry: BibleNumerologyEntry,
    isExactMatch: Boolean,
    biblePreviewState: ActiveBiblePreviewState,
    onOpenBibleReference: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    val primaryRef = entry.keyRefs.firstOrNull()
    val primaryPreview = remember(primaryRef, biblePreviewState) {
        primaryRef?.let { biblePreviewState.lookupVersePreview(it) }
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = NumCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = if (isExactMatch) 1.5.dp else 1.dp,
            color = if (isExactMatch) NumGold else NumGoldDeep.copy(alpha = 0.45f)
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("numerologia_card_${entry.numberText}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Insignia dorada destacada + título simbólico
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = NumGold,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.defaultMinSize(minWidth = 54.dp, minHeight = 54.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = entry.numberText,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = NumNightBg
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isExactMatch) {
                        Surface(
                            color = NumGold.copy(alpha = 0.16f),
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, NumGold.copy(alpha = 0.65f))
                        ) {
                            Text(
                                text = "Coincidencia exacta",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = NumGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = NumGold
                    )
                }
            }

            // Significado simbólico tradicional
            Text(
                text = entry.symbolicMeaning,
                style = MaterialTheme.typography.bodyMedium,
                color = NumTextPrimary
            )

            // Uso en el Antiguo Testamento
            Surface(
                color = NumNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, NumGoldDeep.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = NumGold.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, NumGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "Antiguo Testamento",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NumGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = entry.oldTestamentUsage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NumTextPrimary.copy(alpha = 0.92f)
                    )
                }
            }

            // Uso en el Nuevo Testamento
            Surface(
                color = NumNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, NumGold.copy(alpha = 0.55f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = NumGold,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Nuevo Testamento",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NumNightBg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = entry.newTestamentUsage,
                        style = MaterialTheme.typography.bodySmall,
                        color = NumTextPrimary
                    )
                }
            }

            // Vista previa del pasaje clave en la traducción activa
            if (primaryRef != null && primaryPreview != null) {
                Surface(
                    color = NumNightBg.copy(alpha = 0.85f),
                    shape = MaterialTheme.shapes.small,
                    border = BorderStroke(1.dp, NumGoldDeep.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.small)
                        .clickable { onOpenBibleReference(primaryRef) }
                ) {
                    Column(
                        modifier = Modifier.padding(11.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "${primaryPreview.first} · $primaryRef",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = NumGoldDeep
                        )
                        Text(
                            text = "«${primaryPreview.second}»",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = NumTextPrimary.copy(alpha = 0.92f)
                        )
                    }
                }
            }

            // Citas bíblicas clave interactivas (abren el pasaje en Biblia)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Citas bíblicas clave (${biblePreviewState.selectedVersionCode}) · toca para leer",
                    style = MaterialTheme.typography.labelSmall,
                    color = NumTextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    entry.keyRefs.forEach { ref ->
                        key(ref) {
                            CompactGoldPillChip(
                                label = ref,
                                leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                onClick = { onOpenBibleReference(ref) },
                                containerColor = NumNightBg,
                                contentColor = NumGold,
                                borderColor = NumGold.copy(alpha = 0.6f),
                                modifier = Modifier.testTag("numerologia_ref_${entry.numberText}_$ref")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = NumGoldDeep.copy(alpha = 0.22f))

            // Botones rápidos: Copiar ficha o Guardar en Notas
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, NumGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NumGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numerologia_copy_${entry.numberText}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Copiar ficha")
                }

                Button(
                    onClick = onSendToNotes,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NumGold,
                        contentColor = NumNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("numerologia_send_notes_${entry.numberText}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.EditNote,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Enviar a Notas",
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

private fun formatNumerologyForCopy(
    entry: BibleNumerologyEntry,
    previewState: ActiveBiblePreviewState
): String {
    val firstRef = entry.keyRefs.firstOrNull()
    val firstPreview = firstRef?.let { previewState.lookupVersePreview(it) }
    return buildString {
        appendLine("Numerología Bíblica · Número ${entry.numberText}: ${entry.title}")
        appendLine()
        appendLine("Significado simbólico: ${entry.symbolicMeaning}")
        appendLine()
        appendLine("Antiguo Testamento: ${entry.oldTestamentUsage}")
        appendLine("Nuevo Testamento: ${entry.newTestamentUsage}")
        appendLine()
        appendLine("Citas bíblicas clave: ${entry.keyRefs.joinToString(", ")}")
        if (firstRef != null && firstPreview != null) {
            appendLine("$firstRef (${firstPreview.first}): «${firstPreview.second}»")
        }
        appendLine()
        append(BibleNumerologyCatalog.disclaimerText)
    }
}
