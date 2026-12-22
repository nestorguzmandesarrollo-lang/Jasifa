package com.example.ui.screens

import android.net.Uri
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleCatalog
import com.example.data.BibleJsonPreview
import com.example.data.BibleVersionOption
import com.example.data.CompareViewMode
import com.example.data.ComparedVerseTranslation
import com.example.data.VerseComparisonHelper

private val CmpNightBg = Color(0xFF0A111A)
private val CmpCardBg = Color(0xFF131E2C)
private val CmpGold = Color(0xFFF3C669)
private val CmpGoldDeep = Color(0xFFD4A349)
private val CmpTextPrimary = Color(0xFFF5F2EB)
private val CmpTextSecondary = Color(0xFFA0AEC0)

private val quickCompareRefs = listOf(
    "Hebreos 4:12",
    "Salmos 23:1",
    "Juan 3:16",
    "Romanos 8:28"
)

private val tokenWordRegex = Regex("[\\p{L}\\p{N}]+")

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompararVersiculoScreen(
    referenceQuery: String,
    selectedBook: String,
    selectedChapter: Int,
    selectedVerse: Int,
    maxVerseInChapter: Int,
    availableVersions: List<BibleVersionOption>,
    selectedVersionCodes: List<String>,
    viewMode: CompareViewMode,
    highlightDifferences: Boolean,
    comparedTranslations: List<ComparedVerseTranslation>,
    strongCodes: List<String>,
    onReferenceQueryChange: (String) -> Unit,
    onSelectQuickReference: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSelectVerse: (Int) -> Unit,
    onPreviousVerse: () -> Unit,
    onNextVerse: () -> Unit,
    onToggleVersion: (String) -> Unit,
    onViewModeChange: (CompareViewMode) -> Unit,
    onHighlightDifferencesChange: (Boolean) -> Unit,
    onInspectJsonFile: (Uri, (Result<BibleJsonPreview>) -> Unit) -> Unit,
    onAddVersion: (code: String, name: String, description: String, rawJson: String?) -> Unit,
    onStudyStrongCode: (String) -> Unit,
    formatComparisonForCopy: () -> String,
    onSendToNotes: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.comparar_copied_msg)

    var showBookDialog by remember { mutableStateOf(false) }
    var showChapterDialog by remember { mutableStateOf(false) }
    var showVerseDialog by remember { mutableStateOf(false) }
    var importTargetVersion by remember { mutableStateOf<BibleVersionOption?>(null) }

    val totalChapters = remember(selectedBook) {
        BibleCatalog.bookSpec(selectedBook)?.chapterCount ?: 1
    }

    val differingWords = remember(comparedTranslations, highlightDifferences) {
        if (!highlightDifferences) {
            emptySet()
        } else {
            VerseComparisonHelper.computeDifferingNormalizedWords(
                comparedTranslations.mapNotNull { it.text }
            )
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Encabezado con título exacto "Comparar Versiculo"
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
                border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = CmpNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                contentDescription = null,
                                tint = CmpGold,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "Comparar Versiculo",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = CmpGold,
                            modifier = Modifier.testTag("comparar_header_title")
                        )
                        Text(
                            text = "Contrasta un mismo pasaje entre distintas traducciones bíblicas",
                            style = MaterialTheme.typography.labelMedium,
                            color = CmpGoldDeep
                        )
                    }
                }
            }
        }

        // 2. Selector rápido de referencia + Libro / Capítulo / Versículo + < Anterior / Siguiente >
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = referenceQuery,
                        onValueChange = onReferenceQueryChange,
                        placeholder = {
                            Text(
                                text = "Buscar referencia (ej. Hebreos 4:12, Salmos 23:1)…",
                                color = CmpTextSecondary
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = CmpGold
                            )
                        },
                        trailingIcon = {
                            if (referenceQuery.isNotEmpty()) {
                                IconButton(onClick = { onReferenceQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpiar referencia",
                                        tint = CmpTextSecondary
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CmpGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = CmpNightBg,
                            unfocusedContainerColor = CmpNightBg,
                            focusedTextColor = CmpTextPrimary,
                            unfocusedTextColor = CmpTextPrimary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comparar_ref_input")
                    )

                    // Citas rápidas sugeridas
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(quickCompareRefs, key = { it }) { quickRef ->
                            val isActive = "$selectedBook $selectedChapter:$selectedVerse" == quickRef
                            AssistChip(
                                onClick = { onSelectQuickReference(quickRef) },
                                label = {
                                    Text(
                                        text = quickRef,
                                        color = if (isActive) CmpNightBg else CmpGold,
                                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = if (isActive) CmpGold else CmpNightBg
                                ),
                                border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.55f))
                            )
                        }
                    }

                    // Selectores en cascada: Libro (66), Capítulo, Versículo
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showBookDialog = true },
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpGold
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("comparar_select_book")
                        ) {
                            Text(
                                text = selectedBook,
                                maxLines = 1,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        OutlinedButton(
                            onClick = { showChapterDialog = true },
                            border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpTextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("comparar_select_chapter")
                        ) {
                            Text(
                                text = "Cap. $selectedChapter/$totalChapters",
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = { showVerseDialog = true },
                            border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpTextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("comparar_select_verse")
                        ) {
                            Text(
                                text = "Ver. $selectedVerse/$maxVerseInChapter",
                                maxLines = 1
                            )
                        }
                    }

                    // < Anterior y Siguiente >
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousVerse,
                            enabled = selectedVerse > 1 || selectedChapter > 1,
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold),
                            modifier = Modifier.testTag("comparar_prev_verse")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Anterior")
                        }

                        Surface(
                            color = CmpNightBg,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "$selectedBook $selectedChapter:$selectedVerse",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = CmpGold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = onNextVerse,
                            enabled = selectedVerse < maxVerseInChapter || selectedChapter < totalChapters,
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.55f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold),
                            modifier = Modifier.testTag("comparar_next_verse")
                        ) {
                            Text("Siguiente")
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. Selector múltiple de versiones (2 a 5) + vista + resaltado de diferencias
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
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
                        Text(
                            text = "Traducciones activas (${selectedVersionCodes.size}/5)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = CmpGold
                        )
                        Text(
                            text = "Mín. 2 · Máx. 5",
                            style = MaterialTheme.typography.labelSmall,
                            color = CmpTextSecondary
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        availableVersions.forEach { version ->
                            val isSelected = version.code in selectedVersionCodes
                            FilterChip(
                                selected = isSelected,
                                onClick = { onToggleVersion(version.code) },
                                leadingIcon = if (isSelected) {
                                    {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = null,
                                            tint = CmpNightBg,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    }
                                } else null,
                                label = {
                                    Text(
                                        text = version.code,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = CmpNightBg,
                                    labelColor = CmpTextPrimary,
                                    selectedContainerColor = CmpGold,
                                    selectedLabelColor = CmpNightBg
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = CmpGold
                                ),
                                modifier = Modifier.testTag("comparar_version_chip_${version.code}")
                            )
                        }
                    }

                    HorizontalDivider(color = CmpGoldDeep.copy(alpha = 0.22f))

                    // Interruptor de vista: Tarjetas apiladas vs En paralelo (2 columnas)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val isStacked = viewMode == CompareViewMode.STACKED
                        FilterChip(
                            selected = isStacked,
                            onClick = { onViewModeChange(CompareViewMode.STACKED) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ViewAgenda,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(CompareViewMode.STACKED.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CmpNightBg,
                                labelColor = CmpTextPrimary,
                                selectedContainerColor = CmpGold,
                                selectedLabelColor = CmpNightBg,
                                selectedLeadingIconColor = CmpNightBg,
                                iconColor = CmpGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isStacked,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = CmpGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_mode_stacked")
                        )

                        FilterChip(
                            selected = !isStacked,
                            onClick = { onViewModeChange(CompareViewMode.PARALLEL) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.ViewColumn,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text(CompareViewMode.PARALLEL.label, maxLines = 1) },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CmpNightBg,
                                labelColor = CmpTextPrimary,
                                selectedContainerColor = CmpGold,
                                selectedLabelColor = CmpNightBg,
                                selectedLeadingIconColor = CmpNightBg,
                                iconColor = CmpGold
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = !isStacked,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = CmpGold
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_mode_parallel")
                        )
                    }

                    // Interruptor "Resaltar palabras distintas"
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Resaltar palabras distintas",
                                style = MaterialTheme.typography.titleSmall,
                                color = CmpTextPrimary
                            )
                            Text(
                                text = "Destaca en dorado suave términos que varían entre traducciones",
                                style = MaterialTheme.typography.bodySmall,
                                color = CmpTextSecondary
                            )
                        }
                        Switch(
                            checked = highlightDifferences,
                            onCheckedChange = onHighlightDifferencesChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = CmpNightBg,
                                checkedTrackColor = CmpGold,
                                uncheckedThumbColor = CmpTextSecondary,
                                uncheckedTrackColor = CmpNightBg
                            ),
                            modifier = Modifier.testTag("comparar_highlight_diff_switch")
                        )
                    }
                }
            }
        }

        // 4. Tarjetas comparativas (apiladas o en paralelo 2 columnas)
        if (viewMode == CompareViewMode.STACKED) {
            items(comparedTranslations, key = { it.version.code }) { item ->
                ComparedVersionCard(
                    item = item,
                    reference = "$selectedBook $selectedChapter:$selectedVerse",
                    differingWords = differingWords,
                    onImportMissingClick = { importTargetVersion = item.version }
                )
            }
        } else {
            val rows = comparedTranslations.chunked(2)
            items(rows, key = { row -> row.joinToString("_") { it.version.code } }) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    rowItems.forEach { item ->
                        ComparedVersionCard(
                            item = item,
                            reference = "$selectedBook $selectedChapter:$selectedVerse",
                            differingWords = differingWords,
                            onImportMissingClick = { importTargetVersion = item.version },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. Códigos Strong asociados + botones Copiar cita y Enviar a Notas
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
                border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.4f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (strongCodes.isNotEmpty()) {
                        Text(
                            text = "Raíces Strong de $selectedBook $selectedChapter:$selectedVerse",
                            style = MaterialTheme.typography.labelLarge,
                            color = CmpGold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            strongCodes.forEach { code ->
                                AssistChip(
                                    onClick = { onStudyStrongCode(code) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Rounded.Translate,
                                            contentDescription = null,
                                            tint = CmpGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = code,
                                            color = CmpGold,
                                            fontWeight = FontWeight.Bold
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = CmpNightBg
                                    ),
                                    border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("comparar_strong_$code")
                                )
                            }
                        }
                        HorizontalDivider(color = CmpGoldDeep.copy(alpha = 0.22f))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                clipboard.setText(AnnotatedString(formatComparisonForCopy()))
                                onShowMessage(copiedMsg)
                            },
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_copy_button")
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
                            onClick = onSendToNotes,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CmpGold,
                                contentColor = CmpNightBg
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_send_notes_button")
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
    }

    if (showBookDialog) {
        BookPickerDialog(
            selectedBook = selectedBook,
            onSelectBook = onSelectBook,
            onDismiss = { showBookDialog = false }
        )
    }

    if (showChapterDialog) {
        NumberGridPickerDialog(
            title = "Capítulos de $selectedBook",
            maxNumber = totalChapters,
            selectedNumber = selectedChapter,
            onSelectNumber = onSelectChapter,
            onDismiss = { showChapterDialog = false }
        )
    }

    if (showVerseDialog) {
        NumberGridPickerDialog(
            title = "Versículos de $selectedBook $selectedChapter",
            maxNumber = maxVerseInChapter,
            selectedNumber = selectedVerse,
            onSelectNumber = onSelectVerse,
            onDismiss = { showVerseDialog = false }
        )
    }

    importTargetVersion?.let { target ->
        AddBibleVersionDialog(
            initialCode = target.code,
            initialName = target.name,
            onInspectJsonFile = onInspectJsonFile,
            onDismiss = { importTargetVersion = null },
            onConfirm = { code, name, desc, rawJson ->
                onAddVersion(code, name, desc, rawJson)
                importTargetVersion = null
            }
        )
    }
}

@Composable
private fun ComparedVersionCard(
    item: ComparedVerseTranslation,
    reference: String,
    differingWords: Set<String>,
    onImportMissingClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CmpCardBg),
        border = BorderStroke(
            width = 1.dp,
            color = if (item.isMissingLocalFile) CmpGoldDeep.copy(alpha = 0.45f) else CmpGold.copy(alpha = 0.55f)
        ),
        shape = MaterialTheme.shapes.large,
        modifier = modifier
            .fillMaxWidth()
            .testTag("comparar_card_${item.version.code}")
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
                    color = CmpGold,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = item.version.code,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = CmpNightBg,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                    )
                }

                Text(
                    text = reference,
                    style = MaterialTheme.typography.labelSmall,
                    color = CmpTextSecondary
                )
            }

            Text(
                text = item.version.name,
                style = MaterialTheme.typography.labelMedium,
                color = CmpGoldDeep
            )

            val verseText = item.text
            if (verseText != null) {
                Text(
                    text = buildDiffHighlightedVerseText(verseText, differingWords),
                    style = MaterialTheme.typography.bodyLarge,
                    color = CmpTextPrimary
                )
            } else {
                Surface(
                    color = CmpNightBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Sin archivo JSON local para esta versión",
                            style = MaterialTheme.typography.bodySmall,
                            color = CmpTextSecondary
                        )
                        OutlinedButton(
                            onClick = onImportMissingClick,
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("comparar_import_${item.version.code}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Importar JSON",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NumberGridPickerDialog(
    title: String,
    maxNumber: Int,
    selectedNumber: Int,
    onSelectNumber: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val numbers = remember(maxNumber) { (1..maxNumber.coerceAtLeast(1)).toList() }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = CmpCardBg,
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = CmpGold
            )
        },
        text = {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 52.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp)
            ) {
                items(numbers, key = { it }) { num ->
                    val isSelected = num == selectedNumber
                    Surface(
                        color = if (isSelected) CmpGold else CmpNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) CmpGold else CmpGoldDeep.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                onSelectNumber(num)
                                onDismiss()
                            }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$num",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) CmpNightBg else CmpTextPrimary
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = CmpGold)
            }
        }
    )
}

private fun buildDiffHighlightedVerseText(
    text: String,
    differingWords: Set<String>
): AnnotatedString {
    if (differingWords.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        var lastIndex = 0
        tokenWordRegex.findAll(text).forEach { match ->
            val start = match.range.first
            val endExclusive = match.range.last + 1
            if (start > lastIndex) {
                append(text.substring(lastIndex, start))
            }
            val norm = VerseComparisonHelper.normalizeWord(match.value)
            if (norm in differingWords) {
                withStyle(
                    SpanStyle(
                        background = CmpGold.copy(alpha = 0.24f),
                        color = CmpGold,
                        fontWeight = FontWeight.SemiBold
                    )
                ) {
                    append(match.value)
                }
            } else {
                append(match.value)
            }
            lastIndex = endExclusive
        }
        if (lastIndex < text.length) {
            append(text.substring(lastIndex))
        }
    }
}
