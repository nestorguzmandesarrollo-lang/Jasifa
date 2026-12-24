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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewColumn
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleBookSpec
import com.example.data.BibleCatalog
import com.example.data.BibleJsonPreview
import com.example.data.BibleVersionOption
import com.example.data.CompareViewMode
import com.example.data.ComparedVerseTranslation
import com.example.data.SearchTextUtils
import com.example.data.Testament
import com.example.data.VerseComparisonHelper
import com.example.ui.components.CompactGoldPillChip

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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CompararVersiculoScreen(
    referenceQuery: String,
    referenceSuggestions: List<String> = emptyList(),
    selectedBook: String,
    selectedChapter: Int,
    selectedVerse: Int,
    maxVerseInChapter: Int,
    canGoPreviousVerse: Boolean,
    canGoNextVerse: Boolean,
    availableVersions: List<BibleVersionOption>,
    selectedVersionCodes: List<String>,
    loadedVerseCountsByVersion: Map<String, Int>,
    viewMode: CompareViewMode,
    highlightDifferences: Boolean,
    comparedTranslations: List<ComparedVerseTranslation>,
    strongCodes: List<String>,
    onReferenceQueryChange: (String) -> Unit,
    onConfirmReferenceQuery: () -> Unit = {},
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
    onDeleteCustomVersion: (customId: String, code: String) -> Unit,
    onStudyStrongCode: (String) -> Unit,
    formatSingleTranslationForCopy: (ComparedVerseTranslation) -> String,
    onSendSingleTranslationToNotes: (ComparedVerseTranslation) -> Unit,
    formatComparisonForCopy: () -> String,
    onSendToNotes: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val copiedMsg = stringResource(R.string.comparar_copied_msg)

    var showBookSheet by remember { mutableStateOf(false) }
    var showChapterSheet by remember { mutableStateOf(false) }
    var showVerseSheet by remember { mutableStateOf(false) }
    var showManageVersionsSheet by remember { mutableStateOf(false) }
    var showImportJsonDialog by remember { mutableStateOf(false) }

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

    val parallelRows = remember(comparedTranslations) {
        comparedTranslations.chunked(2)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Encabezado con título exacto "Comparar Versiculo"
        item(contentType = "comparar_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                            text = "Navegación completa por los 66 libros y comparación instantánea",
                            style = MaterialTheme.typography.labelMedium,
                            color = CmpGoldDeep
                        )
                    }
                }
            }
        }

        // 2. Buscador de referencia + Accesos rápidos + Selectores BottomSheet (Libro, Cap. X/Y, Ver. X/Y) + Anterior/Siguiente
        item(contentType = "comparar_nav") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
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
                    OutlinedTextField(
                        value = referenceQuery,
                        onValueChange = onReferenceQueryChange,
                        placeholder = {
                            Text(
                                text = "Buscar cita (ej. Hebreos 4:12, 1 Cor 13:4-7, Sal 23)…",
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
                                IconButton(
                                    onClick = { onReferenceQueryChange("") },
                                    modifier = Modifier.testTag("comparar_clear_ref")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpiar referencia",
                                        tint = CmpTextSecondary
                                    )
                                }
                            }
                        },
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                focusManager.clearFocus()
                                onConfirmReferenceQuery()
                            }
                        ),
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

                    if (referenceSuggestions.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Sugerencias de cita:",
                                style = MaterialTheme.typography.labelMedium,
                                color = CmpGold
                            )
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(
                                    items = referenceSuggestions,
                                    key = { it },
                                    contentType = { "compare_ref_suggestion" }
                                ) { suggestion ->
                                    CompactGoldPillChip(
                                        label = suggestion,
                                        leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                        onClick = {
                                            focusManager.clearFocus()
                                            onSelectQuickReference(suggestion)
                                        },
                                        containerColor = CmpNightBg,
                                        contentColor = CmpGold,
                                        borderColor = CmpGold.copy(alpha = 0.7f),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("comparar_suggestion_$suggestion")
                                    )
                                }
                            }
                        }
                    }

                    // Accesos rápidos opcionales
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(
                            items = quickCompareRefs,
                            key = { it },
                            contentType = { "quick_ref" }
                        ) { quickRef ->
                            val isActive = "$selectedBook $selectedChapter:$selectedVerse" == quickRef
                            CompactGoldPillChip(
                                label = quickRef,
                                onClick = { onSelectQuickReference(quickRef) },
                                containerColor = if (isActive) CmpGold else CmpNightBg,
                                contentColor = if (isActive) CmpNightBg else CmpGold,
                                borderColor = CmpGold.copy(alpha = 0.55f),
                                fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }

                    // Selectores modales (BottomSheet): Libro, Cap. X/Y, Ver. X/Y
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { showBookSheet = true },
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpGold
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("comparar_select_book")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Libro: $selectedBook",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Icon(
                                imageVector = Icons.Rounded.KeyboardArrowDown,
                                contentDescription = "Elegir libro",
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        OutlinedButton(
                            onClick = { showChapterSheet = true },
                            border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpTextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("comparar_select_chapter")
                        ) {
                            Text(
                                text = "Cap. $selectedChapter/$totalChapters",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedButton(
                            onClick = { showVerseSheet = true },
                            border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = CmpNightBg,
                                contentColor = CmpTextPrimary
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 10.dp),
                            modifier = Modifier
                                .weight(0.85f)
                                .testTag("comparar_select_verse")
                        ) {
                            Text(
                                text = "Ver. $selectedVerse/$maxVerseInChapter",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    // < Anterior y Siguiente > (navegación continua por toda la Biblia)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onPreviousVerse,
                            enabled = canGoPreviousVerse,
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
                                modifier = Modifier
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("comparar_active_ref_badge")
                            )
                        }

                        OutlinedButton(
                            onClick = onNextVerse,
                            enabled = canGoNextVerse,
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

        // 3. Selector múltiple de traducciones (2 a 5) + modos de vista + resaltado
        item(contentType = "comparar_versions") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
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

                    OutlinedButton(
                        onClick = { showManageVersionsSheet = true },
                        border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = CmpNightBg,
                            contentColor = CmpGold
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("comparar_manage_versions_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.FolderOpen,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Gestionar / importar traducciones JSON",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    HorizontalDivider(color = CmpGoldDeep.copy(alpha = 0.22f))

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

        // 4. Tarjetas comparativas (apiladas o en paralelo 2 columnas), con acciones rápidas por tarjeta
        val currentReference = "$selectedBook $selectedChapter:$selectedVerse"
        if (viewMode == CompareViewMode.STACKED) {
            items(
                items = comparedTranslations,
                key = { it.version.code },
                contentType = { "comparar_stacked_card" }
            ) { item ->
                ComparedVersionCard(
                    item = item,
                    reference = currentReference,
                    differingWords = differingWords,
                    onCopySingleClick = {
                        clipboard.setText(AnnotatedString(formatSingleTranslationForCopy(item)))
                        onShowMessage("Cita ${item.version.code} copiada al portapapeles")
                    },
                    onSendSingleToNotesClick = { onSendSingleTranslationToNotes(item) },
                    onOpenManageVersions = { showManageVersionsSheet = true }
                )
            }
        } else {
            items(
                items = parallelRows,
                key = { row -> row.joinToString("_") { it.version.code } },
                contentType = { "comparar_parallel_row" }
            ) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    rowItems.forEach { item ->
                        ComparedVersionCard(
                            item = item,
                            reference = currentReference,
                            differingWords = differingWords,
                            onCopySingleClick = {
                                clipboard.setText(AnnotatedString(formatSingleTranslationForCopy(item)))
                                onShowMessage("Cita ${item.version.code} copiada al portapapeles")
                            },
                            onSendSingleToNotesClick = { onSendSingleTranslationToNotes(item) },
                            onOpenManageVersions = { showManageVersionsSheet = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (rowItems.size == 1) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }

        // 5. Códigos Strong asociados + acciones globales de comparativa
        item(contentType = "comparar_actions") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CmpCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
                            text = "Raíces Strong de $currentReference",
                            style = MaterialTheme.typography.labelLarge,
                            color = CmpGold
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            strongCodes.forEach { code ->
                                key(code) {
                                    CompactGoldPillChip(
                                        label = code,
                                        leadingIcon = Icons.Rounded.Translate,
                                        iconTint = CmpGold,
                                        fontWeight = FontWeight.Bold,
                                        onClick = { onStudyStrongCode(code) },
                                        containerColor = CmpNightBg,
                                        contentColor = CmpGold,
                                        borderColor = CmpGold.copy(alpha = 0.6f),
                                        modifier = Modifier.testTag("comparar_strong_$code")
                                    )
                                }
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
                            Text("Copiar comparativa")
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
                                text = "Guardar comparativa",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showBookSheet) {
        BookPickerBottomSheet(
            selectedBook = selectedBook,
            onSelectBook = onSelectBook,
            onDismiss = { showBookSheet = false }
        )
    }

    if (showChapterSheet) {
        NumberGridPickerBottomSheet(
            title = "Capítulos de $selectedBook ($totalChapters)",
            subtitle = "Al cambiar de capítulo se reiniciará al versículo 1",
            maxNumber = totalChapters,
            selectedNumber = selectedChapter,
            onSelectNumber = onSelectChapter,
            onDismiss = { showChapterSheet = false },
            testTagPrefix = "comparar_chapter_cell"
        )
    }

    if (showVerseSheet) {
        NumberGridPickerBottomSheet(
            title = "Versículos de $selectedBook $selectedChapter ($maxVerseInChapter)",
            subtitle = "Selecciona cualquier versículo para comparar al instante",
            maxNumber = maxVerseInChapter,
            selectedNumber = selectedVerse,
            onSelectNumber = onSelectVerse,
            onDismiss = { showVerseSheet = false },
            testTagPrefix = "comparar_verse_cell"
        )
    }

    if (showManageVersionsSheet) {
        ManageCompareTranslationsBottomSheet(
            availableVersions = availableVersions,
            selectedVersionCodes = selectedVersionCodes,
            loadedVerseCountsByVersion = loadedVerseCountsByVersion,
            onToggleVersion = onToggleVersion,
            onDeleteCustomVersion = onDeleteCustomVersion,
            onOpenImportJson = {
                showManageVersionsSheet = false
                showImportJsonDialog = true
            },
            onDismiss = { showManageVersionsSheet = false }
        )
    }

    if (showImportJsonDialog) {
        AddBibleVersionDialog(
            onInspectJsonFile = onInspectJsonFile,
            onDismiss = { showImportJsonDialog = false },
            onConfirm = { code, name, desc, rawJson ->
                onAddVersion(code, name, desc, rawJson)
                showImportJsonDialog = false
            }
        )
    }
}

@Composable
private fun ComparedVersionCard(
    item: ComparedVerseTranslation,
    reference: String,
    differingWords: Set<String>,
    onCopySingleClick: () -> Unit,
    onSendSingleToNotesClick: () -> Unit,
    onOpenManageVersions: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CmpCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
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
            when {
                verseText != null -> {
                    val highlightedVerse = remember(verseText, differingWords) {
                        buildDiffHighlightedVerseText(verseText, differingWords)
                    }
                    Text(
                        text = highlightedVerse,
                        style = MaterialTheme.typography.bodyLarge,
                        color = CmpTextPrimary
                    )

                    HorizontalDivider(color = CmpGoldDeep.copy(alpha = 0.2f))

                    // Acciones rápidas por tarjeta: copiar cita con versión y enviar a Notas
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedButton(
                            onClick = onCopySingleClick,
                            border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_copy_single_${item.version.code}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ContentCopy,
                                contentDescription = "Copiar ${item.version.code}",
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Copiar",
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1
                            )
                        }

                        Button(
                            onClick = onSendSingleToNotesClick,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CmpGold,
                                contentColor = CmpNightBg
                            ),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("comparar_notes_single_${item.version.code}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EditNote,
                                contentDescription = "Enviar ${item.version.code} a Notas",
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Notas",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }

                item.isLoading -> {
                    Surface(
                        color = CmpNightBg,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, CmpGold.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = CmpGold,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Sincronizando $reference en ${item.version.code}…",
                                style = MaterialTheme.typography.bodySmall,
                                color = CmpTextSecondary
                            )
                        }
                    }
                }

                else -> {
                    val missingLinkText = remember(item.version.code, reference, onOpenManageVersions) {
                        buildAnnotatedString {
                            append("No disponible en ${item.version.code} para $reference. Puedes importar su JSON completo desde ")
                            withLink(
                                LinkAnnotation.Clickable(
                                    tag = "manage_json",
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = CmpGold,
                                            fontWeight = FontWeight.Bold,
                                            textDecoration = TextDecoration.Underline
                                        )
                                    ),
                                    linkInteractionListener = { onOpenManageVersions() }
                                )
                            ) {
                                append("«Gestionar / importar traducciones JSON»")
                            }
                            append(".")
                        }
                    }
                    Surface(
                        color = CmpNightBg,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable(
                                role = Role.Button,
                                onClickLabel = "Abrir Gestionar / importar traducciones JSON",
                                onClick = onOpenManageVersions
                            )
                            .testTag("comparar_missing_manage_${item.version.code}")
                    ) {
                        Text(
                            text = missingLinkText,
                            style = MaterialTheme.typography.bodySmall,
                            color = CmpTextSecondary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ManageCompareTranslationsBottomSheet(
    availableVersions: List<BibleVersionOption>,
    selectedVersionCodes: List<String>,
    loadedVerseCountsByVersion: Map<String, Int>,
    onToggleVersion: (String) -> Unit,
    onDeleteCustomVersion: (customId: String, code: String) -> Unit,
    onOpenImportJson: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CmpCardBg,
        contentColor = CmpTextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CmpGoldDeep) },
        modifier = Modifier.testTag("comparar_manage_versions_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Traducciones y datos locales",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CmpGold
                    )
                    Text(
                        text = "Base SQLite unificada compartida con la pestaña Biblia",
                        style = MaterialTheme.typography.bodySmall,
                        color = CmpTextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar gestor de traducciones",
                        tint = CmpGold
                    )
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(
                    items = availableVersions,
                    key = { it.code },
                    contentType = { "manage_version_row" }
                ) { version ->
                    val isSelected = version.code in selectedVersionCodes
                    val verseCount = loadedVerseCountsByVersion[version.code] ?: 0
                    val countLabel = when {
                        verseCount >= 30_000 -> "Completa offline · $verseCount versículos"
                        verseCount > 0 -> "$verseCount versículos en caché SQLite"
                        else -> "Sin datos locales completos"
                    }

                    Surface(
                        color = if (isSelected) CmpGold.copy(alpha = 0.14f) else CmpNightBg,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (isSelected) CmpGold else CmpGoldDeep.copy(alpha = 0.4f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onToggleVersion(version.code) }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = version.code,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = CmpGold
                                    )
                                    if (isSelected) {
                                        Surface(
                                            color = CmpGold,
                                            shape = RoundedCornerShape(6.dp)
                                        ) {
                                            Text(
                                                text = "Activa",
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = CmpNightBg,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = version.name,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = CmpTextPrimary
                                )
                                Text(
                                    text = countLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CmpTextSecondary
                                )
                            }

                            if (version.isCustom && version.customId != null) {
                                IconButton(
                                    onClick = { onDeleteCustomVersion(version.customId, version.code) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.DeleteOutline,
                                        contentDescription = "Eliminar ${version.code}",
                                        tint = CmpGoldDeep
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Button(
                onClick = onOpenImportJson,
                colors = ButtonDefaults.buttonColors(
                    containerColor = CmpGold,
                    contentColor = CmpNightBg
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comparar_open_import_json_dialog")
            ) {
                Icon(
                    imageVector = Icons.Rounded.FolderOpen,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Importar archivo JSON completo",
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BookPickerBottomSheet(
    selectedBook: String,
    onSelectBook: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initialTestament = remember(selectedBook) {
        BibleCatalog.bookSpec(selectedBook)?.testament ?: Testament.OT
    }
    var activeTestament by remember { mutableStateOf(initialTestament) }
    var searchQuery by remember { mutableStateOf("") }

    val matchingOtBooks = remember(searchQuery) {
        filterBooksForTestament(Testament.OT, searchQuery)
    }
    val matchingNtBooks = remember(searchQuery) {
        filterBooksForTestament(Testament.NT, searchQuery)
    }
    val visibleBooks = if (activeTestament == Testament.OT) matchingOtBooks else matchingNtBooks

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CmpCardBg,
        contentColor = CmpTextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CmpGoldDeep) },
        modifier = Modifier.testTag("comparar_book_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Seleccionar Libro",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CmpGold
                    )
                    Text(
                        text = "66 libros canónicos · Antiguo y Nuevo Testamento",
                        style = MaterialTheme.typography.bodySmall,
                        color = CmpTextSecondary
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Cerrar selector de libros",
                        tint = CmpGold
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = {
                    Text(
                        text = "Buscar libro por nombre (ej. Génesis, Mateo)…",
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
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Limpiar búsqueda",
                                tint = CmpTextSecondary
                            )
                        }
                    }
                },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = CmpGold,
                    unfocusedBorderColor = CmpGoldDeep.copy(alpha = 0.5f),
                    focusedContainerColor = CmpNightBg,
                    unfocusedContainerColor = CmpNightBg,
                    focusedTextColor = CmpTextPrimary,
                    unfocusedTextColor = CmpTextPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("comparar_book_sheet_search")
            )

            val selectedTabIndex = if (activeTestament == Testament.OT) 0 else 1
            SecondaryTabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = CmpNightBg,
                contentColor = CmpGold,
                indicator = {
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedTabIndex),
                        color = CmpGold
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Tab(
                    selected = activeTestament == Testament.OT,
                    onClick = { activeTestament = Testament.OT },
                    text = {
                        Text(
                            text = "Antiguo Testamento (${matchingOtBooks.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (activeTestament == Testament.OT) FontWeight.Bold else FontWeight.Medium,
                            color = if (activeTestament == Testament.OT) CmpGold else CmpTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("comparar_tab_ot")
                )
                Tab(
                    selected = activeTestament == Testament.NT,
                    onClick = { activeTestament = Testament.NT },
                    text = {
                        Text(
                            text = "Nuevo Testamento (${matchingNtBooks.size})",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = if (activeTestament == Testament.NT) FontWeight.Bold else FontWeight.Medium,
                            color = if (activeTestament == Testament.NT) CmpGold else CmpTextSecondary
                        )
                    },
                    modifier = Modifier.testTag("comparar_tab_nt")
                )
            }

            if (visibleBooks.isEmpty()) {
                val otherTestament = if (activeTestament == Testament.OT) Testament.NT else Testament.OT
                val otherCount = if (activeTestament == Testament.OT) matchingNtBooks.size else matchingOtBooks.size
                Surface(
                    color = CmpNightBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No hay libros que coincidan en ${activeTestament.label}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = CmpTextSecondary
                        )
                        if (otherCount > 0) {
                            OutlinedButton(
                                onClick = { activeTestament = otherTestament },
                                border = BorderStroke(1.dp, CmpGold),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = CmpGold)
                            ) {
                                Text("Ver $otherCount coincidencia(s) en ${otherTestament.label}")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(
                        items = visibleBooks,
                        key = { it.name },
                        contentType = { "book_row" }
                    ) { spec ->
                        val isSelected = spec.name == selectedBook
                        Surface(
                            color = if (isSelected) CmpGold.copy(alpha = 0.16f) else CmpNightBg,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(
                                width = 1.dp,
                                color = if (isSelected) CmpGold else CmpGoldDeep.copy(alpha = 0.35f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    onSelectBook(spec.name)
                                    onDismiss()
                                }
                                .testTag("comparar_book_item_${spec.name}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = spec.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) CmpGold else CmpTextPrimary
                                    )
                                    Text(
                                        text = spec.testament.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = CmpTextSecondary
                                    )
                                }
                                Surface(
                                    color = if (isSelected) CmpGold else CmpCardBg,
                                    shape = MaterialTheme.shapes.small,
                                    border = BorderStroke(1.dp, CmpGoldDeep.copy(alpha = 0.4f))
                                ) {
                                    Text(
                                        text = "${spec.chapterCount} cap.",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) CmpNightBg else CmpGoldDeep,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun filterBooksForTestament(testament: Testament, rawQuery: String): List<BibleBookSpec> {
    return BibleCatalog.filterBooks(rawQuery, testament)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NumberGridPickerBottomSheet(
    title: String,
    subtitle: String,
    maxNumber: Int,
    selectedNumber: Int,
    onSelectNumber: (Int) -> Unit,
    onDismiss: () -> Unit,
    testTagPrefix: String
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val numbers = remember(maxNumber) { (1..maxNumber.coerceAtLeast(1)).toList() }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = CmpCardBg,
        contentColor = CmpTextPrimary,
        dragHandle = { BottomSheetDefaults.DragHandle(color = CmpGoldDeep) },
        modifier = Modifier.testTag("${testTagPrefix}_bottom_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = CmpGold
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = CmpTextSecondary
                    )
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = CmpGold)
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 54.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp)
            ) {
                items(numbers, key = { it }) { num ->
                    val isSelected = num == selectedNumber
                    Surface(
                        color = if (isSelected) CmpGold else CmpNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) CmpGold else CmpGoldDeep.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .clickable {
                                onSelectNumber(num)
                                onDismiss()
                            }
                            .testTag("${testTagPrefix}_$num")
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
        }
    }
}

private fun buildDiffHighlightedVerseText(
    text: String,
    differingWords: Set<String>
): AnnotatedString {
    if (differingWords.isEmpty()) return AnnotatedString(text)

    return buildAnnotatedString {
        var lastIndex = 0
        SearchTextUtils.extractWordMatches(text).forEach { match ->
            val start = match.range.first
            val endExclusive = match.range.last + 1
            if (start > lastIndex) {
                append(text.substring(lastIndex, start))
            }
            val norm = SearchTextUtils.normalizeSingleWord(match.value)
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
