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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Search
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleParallelsCatalog
import com.example.data.BibleVersionOption
import com.example.data.ParallelPassageItem
import com.example.data.ParallelRelationType
import com.example.data.ParallelVerseSuggestion
import com.example.data.ParallelsLookupResult
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.SlateSanctuary

private val ParNightBg = Color(0xFF0A111A)
private val ParCardBg = Color(0xFF131E2C)
private val ParBorderSubtle = Color(0xFF1E2D3F)
private val ParGold = Color(0xFFF3C669)
private val ParGoldDeep = Color(0xFFD4A349)
private val ParTextPrimary = Color(0xFFF5F2EB)
private val ParTextSecondary = Color(0xFFA0AEC0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParalelosScreen(
    query: String,
    suggestions: List<ParallelVerseSuggestion>,
    lookupResult: ParallelsLookupResult?,
    versions: List<BibleVersionOption>,
    selectedVersionCode: String,
    onQueryChange: (String) -> Unit,
    onConfirmSearch: () -> Unit,
    onSelectReference: (String) -> Unit,
    onClearSelection: () -> Unit,
    onSelectVersion: (String) -> Unit,
    onOpenInBible: (String) -> Unit,
    onSendToNotes: (ParallelsLookupResult) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.paralelos_copied_msg)

    LaunchedEffect(lookupResult?.selectedReference) {
        if (lookupResult != null) {
            listState.animateScrollToItem(0)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("paralelos_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Encabezado del apartado "Paralelos" + selector discreto de versión + buscador
        item(key = "paralelos_header", contentType = "paralelos_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ParCardBg),
                    border = BorderStroke(1.dp, ParGoldDeep.copy(alpha = 0.45f)),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                color = DeepBurnishedGold,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ParGold.copy(alpha = 0.65f))
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountTree,
                                    contentDescription = null,
                                    tint = RadiantCreamGold,
                                    modifier = Modifier
                                        .padding(9.dp)
                                        .size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Paralelos",
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = RadiantCreamGold,
                                    modifier = Modifier.testTag("paralelos_title")
                                )
                                Text(
                                    text = "Consulta pasajes paralelos y referencias cruzadas por versículo.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParTextSecondary
                                )
                            }
                        }

                        // Selector de versión activa sincronizada con la app
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            items(
                                items = versions,
                                key = { it.code + it.customId },
                                contentType = { "paralelos_version_chip" }
                            ) { version ->
                                val isSelected = version.code == selectedVersionCode
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { onSelectVersion(version.code) },
                                    label = {
                                        Text(
                                            text = version.code,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        containerColor = ParNightBg,
                                        labelColor = ParTextSecondary,
                                        selectedContainerColor = ParGold,
                                        selectedLabelColor = ParNightBg
                                    ),
                                    border = FilterChipDefaults.filterChipBorder(
                                        enabled = true,
                                        selected = isSelected,
                                        borderColor = ParBorderSubtle,
                                        selectedBorderColor = ParGold
                                    ),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 48.dp)
                                        .testTag("paralelos_version_chip_${version.code}")
                                )
                            }
                        }
                    }
                }

                // Buscador por versículo
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar versículo (ej. Juan 3:16, Mateo 28:19)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ParTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ParGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty() || lookupResult != null) {
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onClearSelection()
                                },
                                modifier = Modifier.testTag("paralelos_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = ParTextSecondary
                                )
                            }
                        }
                    },
                    textStyle = MaterialTheme.typography.bodyMedium.copy(color = ParTextPrimary),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(
                        onSearch = {
                            focusManager.clearFocus()
                            onConfirmSearch()
                        }
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ParGold,
                        unfocusedBorderColor = ParBorderSubtle,
                        focusedContainerColor = ParCardBg,
                        unfocusedContainerColor = ParCardBg,
                        focusedTextColor = ParTextPrimary,
                        unfocusedTextColor = ParTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("paralelos_search_input")
                )

                // Lista desplegable de coincidencias mientras se escribe
                if (suggestions.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSanctuary),
                        border = BorderStroke(1.dp, ParGold.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("paralelos_suggestions_dropdown")
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            suggestions.forEachIndexed { idx, suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .defaultMinSize(minHeight = 48.dp)
                                        .clickable {
                                            focusManager.clearFocus()
                                            onSelectReference(suggestion.reference)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 10.dp)
                                        .testTag("paralelos_suggestion_${suggestion.reference}"),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                        contentDescription = null,
                                        tint = ParGold,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = suggestion.reference,
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = ParGold
                                            )
                                            Surface(
                                                color = ParNightBg,
                                                shape = RoundedCornerShape(6.dp),
                                                border = BorderStroke(1.dp, ParBorderSubtle)
                                            ) {
                                                Text(
                                                    text = suggestion.versionCode,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ParTextSecondary,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = suggestion.previewText,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ParTextPrimary.copy(alpha = 0.88f),
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = ParTextSecondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < suggestions.lastIndex) {
                                    HorizontalDivider(color = ParBorderSubtle)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2. Estado inicial, formato inválido o resultados
        when {
            lookupResult == null -> {
                item(key = "paralelos_empty_initial", contentType = "paralelos_empty") {
                    ParalelosInitialStateCard(
                        onSelectExample = { exampleRef ->
                            focusManager.clearFocus()
                            onSelectReference(exampleRef)
                        }
                    )
                }
            }

            lookupResult.hasInvalidFormat -> {
                item(key = "paralelos_invalid_format", contentType = "paralelos_error") {
                    ParalelosErrorOrEmptyCard(
                        title = "No se pudo reconocer la cita bíblica",
                        message = "Verifica el libro, capítulo y versículo (por ejemplo: «Mateo 28:19», «Hebreos 4:12» o «Salmos 23:1»).",
                        onSelectExample = { exampleRef ->
                            focusManager.clearFocus()
                            onSelectReference(exampleRef)
                        }
                    )
                }
            }

            else -> {
                // Tarjeta destacada del versículo seleccionado
                item(key = "paralelos_selected_verse", contentType = "paralelos_selected") {
                    SelectedParallelVerseCard(
                        result = lookupResult,
                        requestedVersionCode = selectedVersionCode,
                        onCopy = {
                            val summary = buildString {
                                appendLine("${lookupResult.selectedReference} (${lookupResult.selectedVersionCode})")
                                appendLine("«${lookupResult.selectedVerseText}»")
                                if (lookupResult.parallels.isNotEmpty()) {
                                    appendLine()
                                    appendLine("Paralelos:")
                                    lookupResult.parallels.forEach { p ->
                                        appendLine("• ${p.reference} [${p.relationType.label}]: «${p.verseText}»")
                                    }
                                }
                            }
                            clipboard.setText(AnnotatedString(summary))
                            onShowMessage(copiedMsg)
                        },
                        onSendToNotes = { onSendToNotes(lookupResult) },
                        onOpenInBible = { onOpenInBible(lookupResult.selectedReference) }
                    )
                }

                if (lookupResult.parallels.isEmpty()) {
                    item(key = "paralelos_none_found", contentType = "paralelos_none") {
                        ParalelosErrorOrEmptyCard(
                            title = "Sin paralelos registrados para ${lookupResult.selectedReference}",
                            message = "Aún no hay pasajes paralelos vinculados a esta cita exacta. Verifica el libro, capítulo y versículo o prueba con una de estas referencias:",
                            onSelectExample = { exampleRef ->
                                focusManager.clearFocus()
                                onSelectReference(exampleRef)
                            }
                        )
                    }
                } else {
                    item(key = "paralelos_list_header", contentType = "paralelos_section_title") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.CompareArrows,
                                    contentDescription = null,
                                    tint = ParGold,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "Pasajes paralelos (${lookupResult.parallels.size})",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = RadiantCreamGold
                                )
                            }
                            Text(
                                text = "Toca para explorar",
                                style = MaterialTheme.typography.labelSmall,
                                color = ParTextSecondary
                            )
                        }
                    }

                    items(
                        items = lookupResult.parallels,
                        key = { "${lookupResult.selectedReference}_${it.reference}" },
                        contentType = { "parallel_passage_row" }
                    ) { item ->
                        ParallelPassageRowCard(
                            item = item,
                            requestedVersionCode = selectedVersionCode,
                            onExploreParallels = {
                                focusManager.clearFocus()
                                onSelectReference(item.reference)
                            },
                            onOpenInBible = { onOpenInBible(item.reference) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParalelosInitialStateCard(
    onSelectExample: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ParCardBg),
        border = BorderStroke(1.dp, ParBorderSubtle),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("paralelos_initial_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Explora pasajes paralelos y citas cruzadas",
                style = MaterialTheme.typography.titleLarge,
                color = RadiantCreamGold
            )
            Text(
                text = "Escribe una cita bíblica o abreviatura en el buscador superior para ver el versículo completo junto con sus paralelos directos, citas del Antiguo Testamento y temas afines.",
                style = MaterialTheme.typography.bodyMedium,
                color = ParTextSecondary
            )
            Text(
                text = "Ejemplos rápidos:",
                style = MaterialTheme.typography.labelLarge,
                color = ParGold
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BibleParallelsCatalog.quickExampleReferences.forEach { ref ->
                    CompactGoldPillChip(
                        label = ref,
                        leadingIcon = Icons.Rounded.AccountTree,
                        iconTint = ParGold,
                        onClick = { onSelectExample(ref) },
                        containerColor = ParNightBg,
                        contentColor = RadiantCreamGold,
                        borderColor = ParGoldDeep.copy(alpha = 0.6f),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("paralelos_quick_chip_$ref")
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ParalelosErrorOrEmptyCard(
    title: String,
    message: String,
    onSelectExample: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ParCardBg),
        border = BorderStroke(1.dp, ParGoldDeep.copy(alpha = 0.45f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("paralelos_empty_or_error_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.ErrorOutline,
                    contentDescription = null,
                    tint = ParGold,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = RadiantCreamGold
                )
            }
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = ParTextSecondary
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BibleParallelsCatalog.quickExampleReferences.forEach { ref ->
                    CompactGoldPillChip(
                        label = ref,
                        leadingIcon = Icons.Rounded.AccountTree,
                        iconTint = ParGold,
                        onClick = { onSelectExample(ref) },
                        containerColor = ParNightBg,
                        contentColor = RadiantCreamGold,
                        borderColor = ParGoldDeep.copy(alpha = 0.6f),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("paralelos_fallback_chip_$ref")
                    )
                }
            }
        }
    }
}

@Composable
private fun SelectedParallelVerseCard(
    result: ParallelsLookupResult,
    requestedVersionCode: String,
    onCopy: () -> Unit,
    onSendToNotes: () -> Unit,
    onOpenInBible: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ParCardBg),
        border = BorderStroke(1.5.dp, ParGold.copy(alpha = 0.85f)),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("paralelos_selected_verse_card")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = ParGold,
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = result.selectedReference,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ParNightBg,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = ParNightBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ParGoldDeep.copy(alpha = 0.5f))
                    ) {
                        val badgeText = if (result.isSelectedFallback && result.selectedVersionCode != requestedVersionCode) {
                            "${result.selectedVersionCode} (respaldo)"
                        } else {
                            result.selectedVersionCode
                        }
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = ParGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onCopy,
                        modifier = Modifier.testTag("paralelos_copy_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copiar versículo y paralelos",
                            tint = ParGold,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                    IconButton(
                        onClick = onSendToNotes,
                        modifier = Modifier.testTag("paralelos_notes_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = "Guardar en Notas",
                            tint = ParGold,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }

            Text(
                text = result.selectedVerseText,
                style = MaterialTheme.typography.bodyLarge,
                color = ParTextPrimary,
                modifier = Modifier.testTag("paralelos_selected_verse_text")
            )

            OutlinedButton(
                onClick = onOpenInBible,
                border = BorderStroke(1.dp, ParGold.copy(alpha = 0.65f)),
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("paralelos_open_selected_in_bible")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                    contentDescription = null,
                    tint = ParGold,
                    modifier = Modifier.size(17.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Abrir en Biblia",
                    style = MaterialTheme.typography.labelLarge,
                    color = RadiantCreamGold
                )
            }
        }
    }
}

@Composable
private fun ParallelPassageRowCard(
    item: ParallelPassageItem,
    requestedVersionCode: String,
    onExploreParallels: () -> Unit,
    onOpenInBible: () -> Unit
) {
    val relationBorderColor = when (item.relationType) {
        ParallelRelationType.DIRECT_PARALLEL -> ParGold.copy(alpha = 0.7f)
        ParallelRelationType.QUOTATION -> ParGoldDeep.copy(alpha = 0.55f)
        ParallelRelationType.RELATED_THEME -> ParBorderSubtle
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ParCardBg),
        border = BorderStroke(1.dp, ParBorderSubtle),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onExploreParallels)
            .testTag("parallel_item_${item.reference}")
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = item.reference,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = ParGold
                    )
                    Surface(
                        color = ParNightBg,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, relationBorderColor)
                    ) {
                        Text(
                            text = item.relationType.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Medium,
                            color = RadiantCreamGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    color = ParNightBg,
                    shape = RoundedCornerShape(6.dp),
                    border = BorderStroke(1.dp, ParBorderSubtle)
                ) {
                    val vLabel = if (item.isFallbackTranslation && item.versionCode != requestedVersionCode) {
                        "${item.versionCode}*"
                    } else {
                        item.versionCode
                    }
                    Text(
                        text = vLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = ParTextSecondary,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }

            Text(
                text = item.verseText,
                style = MaterialTheme.typography.bodyLarge,
                color = ParTextPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                CompactGoldPillChip(
                    label = "Ver sus paralelos",
                    leadingIcon = Icons.Rounded.AccountTree,
                    iconTint = ParNightBg,
                    onClick = onExploreParallels,
                    containerColor = ParGold,
                    contentColor = ParNightBg,
                    borderColor = ParGold,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("parallel_explore_${item.reference}")
                )

                CompactGoldPillChip(
                    label = "Abrir en Biblia",
                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                    iconTint = ParGold,
                    onClick = onOpenInBible,
                    containerColor = ParNightBg,
                    contentColor = RadiantCreamGold,
                    borderColor = ParGoldDeep.copy(alpha = 0.55f),
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier.testTag("parallel_open_bible_${item.reference}")
                )
            }
        }
    }
}
