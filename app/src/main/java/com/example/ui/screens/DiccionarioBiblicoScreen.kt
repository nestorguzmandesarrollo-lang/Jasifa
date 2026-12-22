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
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleDictionaryEntry
import com.example.data.DictionaryCategory
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.rememberHighlightedText

private val DictNightBg = Color(0xFF0A111A)
private val DictCardBg = Color(0xFF131E2C)
private val DictGold = Color(0xFFF3C669)
private val DictGoldDeep = Color(0xFFD4A349)
private val DictTextPrimary = Color(0xFFF5F2EB)
private val DictTextSecondary = Color(0xFFA0AEC0)

private val DictTitleHighlightStyle = SpanStyle(
    background = DictGold,
    color = DictNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val DictBodyHighlightStyle = SpanStyle(
    background = DictGold.copy(alpha = 0.28f),
    color = DictGold,
    fontWeight = FontWeight.Bold
)

private val AlphabetLetters = ('A'..'Z').toList()

@Composable
fun DiccionarioBiblicoScreen(
    query: String,
    selectedCategory: DictionaryCategory?,
    selectedLetter: Char?,
    availableLetters: Set<Char>,
    entries: List<BibleDictionaryEntry>,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (DictionaryCategory?) -> Unit,
    onSelectLetter: (Char?) -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onSendToNotes: (BibleDictionaryEntry) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.diccionario_copied_msg)
    val trimmedQuery = query.trim()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado con título exacto "Diccionario Biblico"
        item(contentType = "dict_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = DictCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, DictGold.copy(alpha = 0.45f)),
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
                            color = DictNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, DictGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                    contentDescription = null,
                                    tint = DictGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Diccionario Biblico",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = DictGold,
                                modifier = Modifier.testTag("diccionario_header_title")
                            )
                            Text(
                                text = "Conceptos, personajes, lugares, costumbres y objetos de la Escritura",
                                style = MaterialTheme.typography.labelMedium,
                                color = DictGoldDeep
                            )
                        }
                    }
                }
            }
        }

        // Buscador en tiempo real + contador + filtros de categoría + fila A–Z
        item(contentType = "dict_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar palabra en el diccionario...",
                            color = DictTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = DictGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("diccionario_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = DictTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = DictGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = DictCardBg,
                        unfocusedContainerColor = DictCardBg,
                        focusedTextColor = DictTextPrimary,
                        unfocusedTextColor = DictTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diccionario_search_input")
                )

                // Chips por categoría
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "dict_cat_chip") {
                        val selectedAll = selectedCategory == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectCategory(null) },
                            label = {
                                Text(
                                    text = "Todos",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = DictNightBg,
                                labelColor = DictTextPrimary,
                                selectedContainerColor = DictGold,
                                selectedLabelColor = DictNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = DictGold
                            ),
                            modifier = Modifier.testTag("diccionario_cat_all")
                        )
                    }

                    items(
                        items = DictionaryCategory.entries,
                        key = { it.name },
                        contentType = { "dict_cat_chip" }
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
                                containerColor = DictNightBg,
                                labelColor = DictTextPrimary,
                                selectedContainerColor = DictGold,
                                selectedLabelColor = DictNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = DictGold
                            ),
                            modifier = Modifier.testTag("diccionario_cat_${category.name}")
                        )
                    }
                }

                // Fila horizontal alfabética (A–Z) cuando el buscador esté vacío
                if (trimmedQuery.isEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diccionario_alphabet_row")
                    ) {
                        item(contentType = "dict_letter_chip") {
                            val allLettersSelected = selectedLetter == null
                            FilterChip(
                                selected = allLettersSelected,
                                onClick = { onSelectLetter(null) },
                                label = {
                                    Text(
                                        text = "A–Z",
                                        fontWeight = if (allLettersSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DictCardBg,
                                    labelColor = DictTextPrimary,
                                    selectedContainerColor = DictGoldDeep,
                                    selectedLabelColor = DictNightBg
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = allLettersSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = DictGold
                                ),
                                modifier = Modifier.testTag("diccionario_letter_all")
                            )
                        }

                        items(
                            items = AlphabetLetters,
                            key = { it.code },
                            contentType = { "dict_letter_chip" }
                        ) { letter ->
                            val isSelected = selectedLetter == letter
                            val hasEntries = letter in availableLetters
                            FilterChip(
                                selected = isSelected,
                                enabled = hasEntries,
                                onClick = {
                                    onSelectLetter(if (isSelected) null else letter)
                                },
                                label = {
                                    Text(
                                        text = letter.toString(),
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = DictNightBg,
                                    labelColor = DictTextPrimary,
                                    selectedContainerColor = DictGold,
                                    selectedLabelColor = DictNightBg,
                                    disabledContainerColor = DictNightBg.copy(alpha = 0.45f),
                                    disabledLabelColor = DictTextSecondary.copy(alpha = 0.4f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = hasEntries,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = DictGold
                                ),
                                modifier = Modifier.testTag("diccionario_letter_$letter")
                            )
                        }
                    }
                }

                // Contador de resultados
                val counterText = when {
                    trimmedQuery.isNotEmpty() -> "${entries.size} resultado(s) para «$trimmedQuery»"
                    selectedLetter != null -> "${entries.size} entrada(s) con la letra «$selectedLetter»"
                    selectedCategory != null -> "${entries.size} entrada(s) en ${selectedCategory.label}"
                    else -> "${entries.size} entradas bíblicas disponibles"
                }
                Text(
                    text = counterText,
                    style = MaterialTheme.typography.labelLarge,
                    color = DictGold,
                    modifier = Modifier.testTag("diccionario_results_counter")
                )
            }
        }

        if (entries.isEmpty()) {
            item(contentType = "dict_empty") {
                Surface(
                    color = DictCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, DictGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("diccionario_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                            contentDescription = null,
                            tint = DictGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = if (trimmedQuery.isNotEmpty()) {
                                "No se encontraron entradas para «$trimmedQuery»"
                            } else {
                                "No hay entradas en esta combinación de filtros"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = DictTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con términos como expiacion, pacto, david, jerusalen o limpia los filtros activos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = DictTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = entries,
                key = { it.id },
                contentType = { "dict_card" }
            ) { entry ->
                DictionaryEntryCard(
                    entry = entry,
                    highlightQuery = trimmedQuery,
                    onOpenBibleReference = onOpenBibleReference,
                    onOpenStrongCode = onOpenStrongCode,
                    onCopyEntry = {
                        val copyText = buildString {
                            append("${entry.term} (${entry.category.label})")
                            if (entry.etymology.isNotBlank()) {
                                append(" — ${entry.etymology}")
                            }
                            append("\n${entry.definition}")
                            if (entry.bibleRefs.isNotEmpty()) {
                                append("\nCitas: ${entry.bibleRefs.joinToString(", ")}")
                            }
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
private fun DictionaryEntryCard(
    entry: BibleDictionaryEntry,
    highlightQuery: String,
    onOpenBibleReference: (String) -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DictCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("diccionario_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Término en dorado + categoría
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = rememberHighlightedText(
                        text = entry.term,
                        rawQuery = highlightQuery,
                        highlightStyle = DictTitleHighlightStyle
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = DictGold,
                    modifier = Modifier.weight(1f)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    color = DictNightBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, DictGoldDeep.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = DictGoldDeep,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }

            // Etimología breve + chip Strong si existe
            if (entry.etymology.isNotBlank() || !entry.strongCode.isNullOrBlank()) {
                Surface(
                    color = DictNightBg,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (entry.etymology.isNotBlank()) {
                            Text(
                                text = entry.etymology,
                                style = MaterialTheme.typography.bodySmall,
                                color = DictTextSecondary
                            )
                        }

                        val strongCode = entry.strongCode
                        if (!strongCode.isNullOrBlank()) {
                            CompactGoldPillChip(
                                label = "Strong $strongCode",
                                leadingIcon = Icons.Rounded.Translate,
                                fontWeight = FontWeight.Bold,
                                onClick = { onOpenStrongCode(strongCode) },
                                containerColor = DictCardBg,
                                contentColor = DictGold,
                                borderColor = DictGold.copy(alpha = 0.6f),
                                modifier = Modifier.testTag("diccionario_strong_${entry.id}_$strongCode")
                            )
                        }
                    }
                }
            }

            // Definición con resaltado dorado
            Text(
                text = rememberHighlightedText(
                    text = entry.definition,
                    rawQuery = highlightQuery,
                    highlightStyle = DictBodyHighlightStyle
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = DictTextPrimary
            )

            // Citas bíblicas interactivas
            if (entry.bibleRefs.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Citas bíblicas (toca para abrir en Biblia)",
                        style = MaterialTheme.typography.labelMedium,
                        color = DictTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.bibleRefs.forEach { ref ->
                            key(ref) {
                                CompactGoldPillChip(
                                    label = ref,
                                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                    onClick = { onOpenBibleReference(ref) },
                                    containerColor = DictNightBg,
                                    contentColor = DictGold,
                                    borderColor = DictGold.copy(alpha = 0.6f),
                                    modifier = Modifier.testTag("diccionario_ref_${entry.id}_$ref")
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = DictGoldDeep.copy(alpha = 0.22f))

            // Botones "Copiar cita" y "Enviar a Notas"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, DictGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = DictGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("diccionario_copy_${entry.id}")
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
                        containerColor = DictGold,
                        contentColor = DictNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("diccionario_send_notes_${entry.id}")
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
