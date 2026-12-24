package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleCustomEntry
import com.example.data.CustomsCategory
import com.example.ui.ActiveBiblePreviewState
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.rememberHighlightedText

private val CustNightBg = Color(0xFF0A111A)
private val CustCardBg = Color(0xFF131E2C)
private val CustGold = Color(0xFFF3C669)
private val CustGoldDeep = Color(0xFFD4A349)
private val CustTextPrimary = Color(0xFFF5F2EB)
private val CustTextSecondary = Color(0xFFA0AEC0)

private val CustTitleHighlightStyle = SpanStyle(
    background = CustGold,
    color = CustNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val CustBodyHighlightStyle = SpanStyle(
    background = CustGold.copy(alpha = 0.28f),
    color = CustGold,
    fontWeight = FontWeight.Bold
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsosCostumbresScreen(
    query: String,
    selectedCategory: CustomsCategory?,
    entries: List<BibleCustomEntry>,
    biblePreviewState: ActiveBiblePreviewState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (CustomsCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendReferenceToCompare: (String) -> Unit = {},
    onSendToNotes: (BibleCustomEntry) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val copiedMsg = stringResource(R.string.costumbres_copied_msg)
    val trimmedQuery = query.trim()

    var selectedCitationForAction by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Encabezado principal
        item(contentType = "costumbres_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = CustCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, CustGold.copy(alpha = 0.5f)),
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
                        color = CustNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, CustGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Public,
                                contentDescription = null,
                                tint = CustGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Usos y Costumbres",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold,
                            color = CustGold,
                            modifier = Modifier.testTag("costumbres_header_title")
                        )
                        Text(
                            text = "Contexto histórico, social y religioso del mundo bíblico para interpretar fielmente las Escrituras",
                            style = MaterialTheme.typography.bodySmall,
                            color = CustGoldDeep
                        )
                    }
                }
            }
        }

        // 2. Buscador interno y filtros de las 6 categorías temáticas
        item(contentType = "costumbres_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar costumbre, fiesta, moneda, dote o cita (ej. Pascua, Juan 2:6)…",
                            color = CustTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = CustGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("costumbres_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = CustTextSecondary
                                )
                            }
                        }
                    },
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = CustGold,
                        unfocusedBorderColor = CustGoldDeep.copy(alpha = 0.45f),
                        focusedContainerColor = CustCardBg,
                        unfocusedContainerColor = CustCardBg,
                        focusedTextColor = CustTextPrimary,
                        unfocusedTextColor = CustTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("costumbres_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "costumbres_cat_chip") {
                        val selectedAll = selectedCategory == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectCategory(null) },
                            label = {
                                Text(
                                    text = "Todas (6)",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CustNightBg,
                                labelColor = CustTextPrimary,
                                selectedContainerColor = CustGold,
                                selectedLabelColor = CustNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = CustGoldDeep.copy(alpha = 0.4f),
                                selectedBorderColor = CustGold
                            ),
                            modifier = Modifier.testTag("costumbres_cat_all")
                        )
                    }

                    items(
                        items = CustomsCategory.entries,
                        key = { it.name },
                        contentType = { "costumbres_cat_chip" }
                    ) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(if (isSelected) null else category) },
                            label = {
                                Text(
                                    text = "${category.number}. ${category.label}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = CustNightBg,
                                labelColor = CustTextPrimary,
                                selectedContainerColor = CustGold,
                                selectedLabelColor = CustNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = CustGoldDeep.copy(alpha = 0.4f),
                                selectedBorderColor = CustGold
                            ),
                            modifier = Modifier.testTag("costumbres_cat_${category.name}")
                        )
                    }
                }

                val counterText = when {
                    trimmedQuery.isNotEmpty() && selectedCategory != null ->
                        "${entries.size} costumbre(s) para «$trimmedQuery» en ${selectedCategory.label}"
                    trimmedQuery.isNotEmpty() ->
                        "${entries.size} costumbre(s) para «$trimmedQuery»"
                    selectedCategory != null ->
                        "${entries.size} costumbre(s) en ${selectedCategory.label}"
                    else ->
                        "${entries.size} usos y costumbres del mundo bíblico"
                }
                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelLarge,
                    color = CustGold,
                    modifier = Modifier.testTag("costumbres_results_counter")
                )
            }
        }

        // 3. Estado vacío o listado de tarjetas
        if (entries.isEmpty()) {
            item(contentType = "costumbres_empty") {
                Surface(
                    color = CustCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, CustGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("costumbres_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = CustGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = if (trimmedQuery.isNotEmpty()) {
                                "No se encontraron costumbres para «$trimmedQuery»"
                            } else {
                                "No hay entradas en esta categoría"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = CustTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba buscando términos como desposorio, tzitzit, denario, sinagoga, Pascua, espigueo o citas como Lucas 10:34.",
                            style = MaterialTheme.typography.bodySmall,
                            color = CustTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onClearFilters,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = CustGold,
                                contentColor = CustNightBg
                            ),
                            modifier = Modifier.testTag("costumbres_empty_clear_filter")
                        ) {
                            Text(
                                text = "Limpiar filtros",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = entries,
                key = { it.id },
                contentType = { "costumbres_card" }
            ) { entry ->
                CustomStudyCard(
                    entry = entry,
                    highlightQuery = trimmedQuery,
                    onOpenBibleReference = { ref -> selectedCitationForAction = ref },
                    onCopyEntry = {
                        clipboard.setText(AnnotatedString(formatCustomForCopy(entry, biblePreviewState)))
                        onShowMessage(copiedMsg)
                    },
                    onSendToNotes = { onSendToNotes(entry) }
                )
            }
        }
    }

    selectedCitationForAction?.let { ref ->
        val preview = biblePreviewState.lookupVersePreview(ref)
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { selectedCitationForAction = null },
            sheetState = sheetState,
            containerColor = CustCardBg,
            contentColor = CustTextPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = CustGoldDeep) },
            modifier = Modifier.testTag("costumbres_citation_action_sheet")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ref,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = CustGold
                        )
                        Text(
                            text = "Elige dónde abrir o comparar este pasaje",
                            style = MaterialTheme.typography.bodySmall,
                            color = CustTextSecondary
                        )
                    }
                    IconButton(onClick = { selectedCitationForAction = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar opciones de pasaje",
                            tint = CustGold
                        )
                    }
                }

                Surface(
                    color = CustNightBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, CustGoldDeep.copy(alpha = 0.4f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (preview != null) {
                            Text(
                                text = "${preview.first} · $ref",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = CustGoldDeep
                            )
                            Text(
                                text = "«${preview.second}»",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = CustTextPrimary
                            )
                        } else {
                            Text(
                                text = "Texto no precargado todavía en la versión activa para $ref.",
                                style = MaterialTheme.typography.bodySmall,
                                color = CustTextSecondary
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            selectedCitationForAction = null
                            onOpenBibleReference(ref)
                        },
                        border = BorderStroke(1.dp, CustGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = CustGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("costumbres_sheet_open_biblia")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Abrir en Biblia",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Button(
                        onClick = {
                            selectedCitationForAction = null
                            onSendReferenceToCompare(ref)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = CustGold,
                            contentColor = CustNightBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("costumbres_sheet_open_compare")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Comparar Versículo",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CustomStudyCard(
    entry: BibleCustomEntry,
    highlightQuery: String,
    onOpenBibleReference: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = CustCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, CustGoldDeep.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("costumbres_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = CustGold,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = CustNightBg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = CustNightBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, CustGoldDeep.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = entry.periodTag,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = CustGold,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = rememberHighlightedText(
                    text = entry.title,
                    rawQuery = highlightQuery,
                    highlightStyle = CustTitleHighlightStyle
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = CustGold
            )

            Text(
                text = rememberHighlightedText(
                    text = entry.summary,
                    rawQuery = highlightQuery,
                    highlightStyle = CustBodyHighlightStyle
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = CustTextPrimary
            )

            // Contexto histórico-cultural
            Surface(
                color = CustNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, CustGoldDeep.copy(alpha = 0.42f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.HistoryEdu,
                            contentDescription = null,
                            tint = CustGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Contexto histórico-cultural",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CustGold
                        )
                    }
                    Text(
                        text = rememberHighlightedText(
                            text = entry.historicalCulturalContext,
                            rawQuery = highlightQuery,
                            highlightStyle = CustBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = CustTextPrimary.copy(alpha = 0.92f)
                    )
                }
            }

            // Relevancia para interpretar el pasaje
            Surface(
                color = CustNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, CustGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = CustGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Relevancia para interpretar el pasaje",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = CustGold
                        )
                    }
                    Text(
                        text = rememberHighlightedText(
                            text = entry.interpretiveRelevance,
                            rawQuery = highlightQuery,
                            highlightStyle = CustBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = CustTextPrimary
                    )
                }
            }

            // Citas bíblicas clicables
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Citas bíblicas relacionadas (toca para abrir en Biblia)",
                    style = MaterialTheme.typography.labelSmall,
                    color = CustTextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    entry.bibleRefs.forEach { ref ->
                        key(ref) {
                            CompactGoldPillChip(
                                label = ref,
                                annotatedLabel = rememberHighlightedText(
                                    text = ref,
                                    rawQuery = highlightQuery,
                                    highlightStyle = CustTitleHighlightStyle
                                ),
                                leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                onClick = { onOpenBibleReference(ref) },
                                containerColor = CustNightBg,
                                contentColor = CustGold,
                                borderColor = CustGold.copy(alpha = 0.65f),
                                modifier = Modifier.testTag("costumbres_ref_${entry.id}_$ref")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = CustGoldDeep.copy(alpha = 0.22f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, CustGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = CustGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("costumbres_copy_${entry.id}")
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
                        containerColor = CustGold,
                        contentColor = CustNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("costumbres_send_notes_${entry.id}")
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

private fun formatCustomForCopy(
    entry: BibleCustomEntry,
    previewState: ActiveBiblePreviewState
): String {
    val firstVerse = entry.bibleRefs.firstOrNull()?.let { ref ->
        previewState.lookupVersePreview(ref)?.let { (ver, txt) -> "$ref ($ver): «$txt»" }
    }
    return buildString {
        appendLine("Usos y Costumbres · ${entry.title}")
        appendLine("Categoría: ${entry.category.label} · ${entry.periodTag}")
        appendLine()
        appendLine(entry.summary)
        appendLine()
        appendLine("Contexto histórico-cultural: ${entry.historicalCulturalContext}")
        appendLine()
        appendLine("Relevancia interpretativa: ${entry.interpretiveRelevance}")
        appendLine()
        appendLine("Citas bíblicas: ${entry.bibleRefs.joinToString(", ")}")
        if (firstVerse != null) {
            append(firstVerse)
        }
    }.trimEnd()
}
