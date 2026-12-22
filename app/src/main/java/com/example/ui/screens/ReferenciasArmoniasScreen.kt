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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.CrossReferenceCategory
import com.example.data.CrossReferenceHarmonyEntry
import com.example.ui.ActiveBiblePreviewState
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.rememberHighlightedText

private val RefNightBg = Color(0xFF0A111A)
private val RefCardBg = Color(0xFF131E2C)
private val RefGold = Color(0xFFF3C669)
private val RefGoldDeep = Color(0xFFD4A349)
private val RefTextPrimary = Color(0xFFF5F2EB)
private val RefTextSecondary = Color(0xFFA0AEC0)

private val RefTitleHighlightStyle = SpanStyle(
    background = RefGold,
    color = RefNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val RefBodyHighlightStyle = SpanStyle(
    background = RefGold.copy(alpha = 0.28f),
    color = RefGold,
    fontWeight = FontWeight.Bold
)

@Composable
fun ReferenciasArmoniasScreen(
    query: String,
    selectedCategory: CrossReferenceCategory?,
    entries: List<CrossReferenceHarmonyEntry>,
    biblePreviewState: ActiveBiblePreviewState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (CrossReferenceCategory?) -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: (CrossReferenceHarmonyEntry) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.referencias_copied_msg)
    val trimmedQuery = query.trim()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado con título exacto "Referencias Cruzadas armonias"
        item(contentType = "ref_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = RefCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, RefGold.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = RefNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RefGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountTree,
                                    contentDescription = null,
                                    tint = RefGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Referencias Cruzadas armonias",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = RefGold,
                                modifier = Modifier.testTag("referencias_header_title")
                            )
                            Text(
                                text = "Conexiones entre pasajes paralelos, citas del Antiguo Testamento en el Nuevo y armonía de Evangelios, Reyes y Crónicas",
                                style = MaterialTheme.typography.bodySmall,
                                color = RefGoldDeep
                            )
                        }
                    }
                }
            }
        }

        // Buscador en tiempo real + chips combinables + contador
        item(contentType = "ref_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar palabra, tema o pasaje...",
                            color = RefTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = RefGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("referencias_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = RefTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RefGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = RefCardBg,
                        unfocusedContainerColor = RefCardBg,
                        focusedTextColor = RefTextPrimary,
                        unfocusedTextColor = RefTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("referencias_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "ref_cat_chip") {
                        val selectedAll = selectedCategory == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectCategory(null) },
                            label = {
                                Text(
                                    text = "Todas",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RefNightBg,
                                labelColor = RefTextPrimary,
                                selectedContainerColor = RefGold,
                                selectedLabelColor = RefNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = RefGold
                            ),
                            modifier = Modifier.testTag("referencias_cat_all")
                        )
                    }

                    items(
                        items = CrossReferenceCategory.entries,
                        key = { it.name },
                        contentType = { "ref_cat_chip" }
                    ) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectCategory(if (isSelected) null else category)
                            },
                            label = {
                                Text(
                                    text = category.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = RefNightBg,
                                labelColor = RefTextPrimary,
                                selectedContainerColor = RefGold,
                                selectedLabelColor = RefNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = RefGold
                            ),
                            modifier = Modifier.testTag("referencias_cat_${category.name}")
                        )
                    }
                }

                val counterText = when {
                    trimmedQuery.isNotEmpty() && selectedCategory != null ->
                        "${entries.size} resultado(s) para «$trimmedQuery» en ${selectedCategory.label}"
                    trimmedQuery.isNotEmpty() ->
                        "${entries.size} resultado(s) para «$trimmedQuery»"
                    selectedCategory != null ->
                        "${entries.size} armonía(s) en ${selectedCategory.label}"
                    else ->
                        "${entries.size} conexiones y armonías bíblicas disponibles"
                }

                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelLarge,
                    color = RefGold,
                    modifier = Modifier.testTag("referencias_results_counter")
                )
            }
        }

        if (entries.isEmpty()) {
            item(contentType = "ref_empty") {
                Surface(
                    color = RefCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, RefGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("referencias_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountTree,
                            contentDescription = null,
                            tint = RefGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (trimmedQuery.isNotEmpty()) {
                                "No se encontraron referencias o armonías para «$trimmedQuery»"
                            } else {
                                "No hay armonías en esta categoría"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = RefTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con términos como espada, pacto, multiplicacion, sermon, hebreos 4:12 o salmos 110.",
                            style = MaterialTheme.typography.bodySmall,
                            color = RefTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = entries,
                key = { it.id },
                contentType = { "ref_card" }
            ) { entry ->
                val preview = remember(entry.baseRef, biblePreviewState) {
                    biblePreviewState.lookupVersePreview(entry.baseRef)
                }
                CrossReferenceHarmonyCard(
                    entry = entry,
                    highlightQuery = trimmedQuery,
                    activeVersionCode = biblePreviewState.selectedVersionCode,
                    localPreview = preview,
                    onOpenBibleReference = onOpenBibleReference,
                    onCopyEntry = {
                        val copyText = buildString {
                            appendLine("${entry.title} (${entry.category.label})")
                            appendLine("Tema: ${entry.theme}")
                            appendLine("Cita base: ${entry.baseRef}")
                            if (entry.parallelRefs.isNotEmpty()) {
                                appendLine("Pasajes paralelos: ${entry.parallelRefs.joinToString(", ")}")
                            }
                            if (preview != null) {
                                appendLine("Texto (${preview.first}): «${preview.second}»")
                            }
                            append(entry.explanation)
                        }
                        clipboard.setText(AnnotatedString(copyText))
                        onShowMessage(copiedMessage)
                    },
                    onSendToNotes = { onSendToNotes(entry) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CrossReferenceHarmonyCard(
    entry: CrossReferenceHarmonyEntry,
    highlightQuery: String,
    activeVersionCode: String,
    localPreview: Pair<String, String>?,
    onOpenBibleReference: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = RefCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("referencias_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Badge superior dorado de categoría + cita base
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = RefGold,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = RefNightBg,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = rememberHighlightedText(
                        text = entry.baseRef,
                        rawQuery = highlightQuery,
                        highlightStyle = RefBodyHighlightStyle
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = RefGoldDeep,
                    fontWeight = FontWeight.SemiBold
                )
            }

            // Título en dorado y tema
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = rememberHighlightedText(
                        text = entry.title,
                        rawQuery = highlightQuery,
                        highlightStyle = RefTitleHighlightStyle
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = RefGold
                )
                Text(
                    text = rememberHighlightedText(
                        text = entry.theme,
                        rawQuery = highlightQuery,
                        highlightStyle = RefBodyHighlightStyle
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = RefTextSecondary
                )
            }

            // Explicación breve con resaltado dorado
            Text(
                text = rememberHighlightedText(
                    text = entry.explanation,
                    rawQuery = highlightQuery,
                    highlightStyle = RefBodyHighlightStyle
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = RefTextPrimary
            )

            // Vista previa real de la versión activa / respaldo local (sin inventar texto si falta)
            Surface(
                color = RefNightBg,
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, RefGoldDeep.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("referencias_preview_${entry.id}")
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (localPreview != null) {
                        val (versionLabel, verseText) = localPreview
                        Text(
                            text = "Vista previa ($versionLabel · ${entry.baseRef})",
                            style = MaterialTheme.typography.labelSmall,
                            color = RefGoldDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "«$verseText»",
                            style = MaterialTheme.typography.bodySmall,
                            fontStyle = FontStyle.Italic,
                            color = RefTextPrimary
                        )
                    } else {
                        Text(
                            text = "Texto local de ${entry.baseRef} no disponible en $activeVersionCode",
                            style = MaterialTheme.typography.bodySmall,
                            color = RefTextSecondary
                        )
                    }
                }
            }

            // Chips interactivos de pasajes paralelos que abren en Biblia
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Pasajes paralelos (toca para abrir en Biblia)",
                    style = MaterialTheme.typography.labelMedium,
                    color = RefTextSecondary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    entry.allRefs.forEachIndexed { index, ref ->
                        key(ref) {
                            val isBase = index == 0
                            val chipText = if (isBase) "$ref (base)" else ref
                            CompactGoldPillChip(
                                label = chipText,
                                annotatedLabel = rememberHighlightedText(
                                    text = chipText,
                                    rawQuery = highlightQuery,
                                    highlightStyle = RefTitleHighlightStyle
                                ),
                                leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                fontWeight = if (isBase) FontWeight.Bold else FontWeight.Medium,
                                borderWidth = if (isBase) 1.3.dp else 1.dp,
                                onClick = { onOpenBibleReference(ref) },
                                containerColor = RefNightBg,
                                contentColor = RefGold,
                                borderColor = if (isBase) RefGold else RefGold.copy(alpha = 0.55f),
                                modifier = Modifier.testTag("referencias_chip_${entry.id}_$ref")
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = RefGoldDeep.copy(alpha = 0.22f))

            // Botones "Copiar cita" y "Enviar a Notas"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, RefGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RefGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("referencias_copy_${entry.id}")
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
                        containerColor = RefGold,
                        contentColor = RefNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("referencias_send_notes_${entry.id}")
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
