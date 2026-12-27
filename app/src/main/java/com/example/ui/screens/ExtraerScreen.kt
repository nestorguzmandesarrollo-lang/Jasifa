package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPasteSearch
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.HistoryEdu
import androidx.compose.material.icons.rounded.PersonSearch
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleExtractAnalysis
import com.example.data.BibleExtractCatalog
import com.example.data.ExtractBrowserStep
import com.example.data.ExtractBrowserUiState
import com.example.data.ExtractCardId
import com.example.data.SearchTextUtils
import com.example.data.Testament
import com.example.data.VerseComparisonHelper
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.ExtractBibleBrowserCard
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.StoneAltar
import com.example.ui.theme.WarmStoneText

private val ExtraerNightBg = Color(0xFF0A111A)
private val ExtraerCardBg = Color(0xFF131E2C)
private val ExtraerGold = Color(0xFFF3C669)
private val ExtraerGoldDeep = Color(0xFFD4A349)
private val ExtraerTextPrimary = Color(0xFFF5F2EB)
private val ExtraerTextSecondary = Color(0xFFA0AEC0)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ExtraerScreen(
    query: String,
    suggestions: List<String>,
    analysis: BibleExtractAnalysis?,
    expandedCardIds: Set<ExtractCardId>,
    browserState: ExtractBrowserUiState,
    onQueryChange: (String) -> Unit,
    onConfirmSearch: () -> Unit,
    onSelectReference: (String) -> Unit,
    onClearSelectedVerse: () -> Unit,
    onToggleCard: (ExtractCardId) -> Unit,
    onToggleBrowserExpanded: () -> Unit,
    onOpenBrowserAtStep: (ExtractBrowserStep) -> Unit,
    onSelectBrowserTestament: (Testament?) -> Unit,
    onBrowserBookFilterChange: (String) -> Unit,
    onToggleBrowserVersePreviews: () -> Unit,
    onSelectBrowserBook: (String) -> Unit,
    onSelectBrowserChapter: (Int) -> Unit,
    onSelectBrowserVerse: (Int) -> Unit,
    onStudyStrongCode: (String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val focusManager = LocalFocusManager.current
    val clipboard = LocalClipboardManager.current
    val copiedMsg = stringResource(R.string.extraer_copied_msg)

    LazyColumn(
        state = listState,
        modifier = modifier
            .fillMaxSize()
            .testTag("extraer_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado y buscador
        item(key = "extraer_header", contentType = "extraer_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        color = DeepBurnishedGold,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ExtraerGold.copy(alpha = 0.6f))
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPasteSearch,
                            contentDescription = null,
                            tint = RadiantCreamGold,
                            modifier = Modifier
                                .padding(8.dp)
                                .size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Extraer",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold,
                            color = RadiantCreamGold,
                            modifier = Modifier.testTag("extraer_title")
                        )
                        Text(
                            text = "Comparación, contexto histórico, cultura, autoría, desglose y referencias de cualquier versículo.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ExtraerTextSecondary
                        )
                    }
                }

                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar por versículo (ej. Hebreos 4:12)...",
                            color = ExtraerTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ExtraerGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty() || analysis != null) {
                            IconButton(
                                onClick = {
                                    focusManager.clearFocus()
                                    onClearSelectedVerse()
                                },
                                modifier = Modifier.testTag("extraer_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = ExtraerTextSecondary
                                )
                            }
                        }
                    },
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
                        focusedBorderColor = ExtraerGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = ExtraerCardBg,
                        unfocusedContainerColor = ExtraerCardBg,
                        focusedTextColor = ExtraerTextPrimary,
                        unfocusedTextColor = ExtraerTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extraer_search_input")
                )

                // Sugerencias rápidas al escribir
                if (suggestions.isNotEmpty()) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = SlateSanctuary),
                        border = BorderStroke(1.dp, ExtraerGold.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("extraer_suggestions_dropdown")
                    ) {
                        Column(modifier = Modifier.padding(vertical = 4.dp)) {
                            suggestions.forEachIndexed { idx, suggestion ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            focusManager.clearFocus()
                                            onSelectReference(suggestion)
                                        }
                                        .padding(horizontal = 14.dp, vertical = 12.dp)
                                        .testTag("extraer_suggestion_$suggestion"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = ExtraerGold,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = suggestion,
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = ExtraerTextPrimary
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Rounded.ChevronRight,
                                        contentDescription = null,
                                        tint = ExtraerGoldDeep,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                if (idx < suggestions.lastIndex) {
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                }
                            }
                        }
                    }
                }

                // Accesos rápidos siempre disponibles
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(
                        items = BibleExtractCatalog.quickExampleReferences,
                        key = { it }
                    ) { exampleRef ->
                        val isSelected = analysis?.referenceLabel.equals(exampleRef, ignoreCase = true)
                        CompactGoldPillChip(
                            label = exampleRef,
                            onClick = {
                                focusManager.clearFocus()
                                onSelectReference(exampleRef)
                            },
                            containerColor = if (isSelected) ExtraerGold else ExtraerCardBg,
                            contentColor = if (isSelected) ExtraerNightBg else RadiantCreamGold,
                            borderColor = if (isSelected) ExtraerGold else ExtraerGoldDeep.copy(alpha = 0.45f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.testTag("extraer_quick_$exampleRef")
                        )
                    }
                }
            }
        }

        // Selector compacto y desplegable: Libro -> Capítulo -> Versículo
        item(key = "extraer_bible_browser", contentType = "extraer_bible_browser") {
            ExtractBibleBrowserCard(
                state = browserState,
                onToggleExpanded = {
                    focusManager.clearFocus()
                    onToggleBrowserExpanded()
                },
                onOpenAtStep = { step ->
                    focusManager.clearFocus()
                    onOpenBrowserAtStep(step)
                },
                onSelectTestament = onSelectBrowserTestament,
                onBookFilterChange = onBrowserBookFilterChange,
                onToggleVersePreviews = onToggleBrowserVersePreviews,
                onSelectBook = onSelectBrowserBook,
                onSelectChapter = onSelectBrowserChapter,
                onSelectVerse = { verse ->
                    focusManager.clearFocus()
                    onSelectBrowserVerse(verse)
                }
            )
        }

        if (analysis == null) {
            item(key = "extraer_empty_state", contentType = "extraer_empty_state") {
                ExtraerInitialStateCard(
                    onSelectExample = { example ->
                        focusManager.clearFocus()
                        onSelectReference(example)
                    }
                )
            }
        } else {
            // Etiqueta dorada con la cita activa y texto del versículo
            item(key = "extraer_active_verse", contentType = "extraer_active_verse") {
                Card(
                    colors = CardDefaults.cardColors(containerColor = ExtraerCardBg),
                    border = BorderStroke(1.5.dp, ExtraerGold.copy(alpha = 0.8f)),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("extraer_active_verse_card")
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
                                color = ExtraerGold,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.testTag("extraer_active_badge")
                            ) {
                                Text(
                                    text = "${analysis.referenceLabel} · ${analysis.activeVersionCode}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = ExtraerNightBg,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    clipboard.setText(
                                        AnnotatedString("«${analysis.activeVerseText}» — ${analysis.referenceLabel} (${analysis.activeVersionCode})")
                                    )
                                    onShowMessage(copiedMsg)
                                },
                                modifier = Modifier.testTag("extraer_copy_verse_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentCopy,
                                    contentDescription = "Copiar versículo",
                                    tint = ExtraerGold,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }

                        Text(
                            text = "«${analysis.activeVerseText}»",
                            style = MaterialTheme.typography.bodyLarge,
                            color = ExtraerTextPrimary,
                            modifier = Modifier.testTag("extraer_active_verse_text")
                        )
                    }
                }
            }

            // 6 tarjetas independientes desplegables
            items(
                items = ExtractCardId.entries,
                key = { "extract_card_${it.name}" },
                contentType = { "extract_card" }
            ) { cardId ->
                val isExpanded = cardId in expandedCardIds
                ExtractExpandableCard(
                    cardId = cardId,
                    icon = iconForCard(cardId),
                    subtitle = subtitleForCard(cardId, analysis),
                    isExpanded = isExpanded,
                    onToggle = { onToggleCard(cardId) },
                    onCopy = {
                        val formatted = BibleExtractCatalog.formatSectionForCopy(analysis, cardId)
                        clipboard.setText(AnnotatedString(formatted))
                        onShowMessage("${cardId.title}: $copiedMsg")
                    }
                ) {
                    when (cardId) {
                        ExtractCardId.COMPARAR -> ExtractCompareSection(analysis = analysis)
                        ExtractCardId.CONTEXTO_HISTORICO -> ExtractHistoricalSection(analysis = analysis)
                        ExtractCardId.USOS_COSTUMBRES -> ExtractCustomsSection(analysis = analysis)
                        ExtractCardId.QUIEN_LO_ESCRIBIO -> ExtractAuthorshipSection(analysis = analysis)
                        ExtractCardId.EXTRACCION_VERSICULO -> ExtractBreakdownSection(
                            analysis = analysis,
                            onStudyStrongCode = onStudyStrongCode
                        )
                        ExtractCardId.REFERENCIA_BIBLICA -> ExtractCrossReferencesSection(
                            analysis = analysis,
                            onSelectCrossReference = { ref ->
                                focusManager.clearFocus()
                                onSelectReference(ref)
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtraerInitialStateCard(
    onSelectExample: (String) -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = ExtraerCardBg),
        border = BorderStroke(1.dp, ExtraerGoldDeep.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("extraer_initial_state")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = ExtraerNightBg,
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, ExtraerGold.copy(alpha = 0.5f))
            ) {
                Icon(
                    imageVector = Icons.Rounded.ContentPasteSearch,
                    contentDescription = null,
                    tint = ExtraerGold,
                    modifier = Modifier
                        .padding(14.dp)
                        .size(34.dp)
                )
            }

            Text(
                text = "Extrae toda la riqueza de un versículo",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = RadiantCreamGold,
                textAlign = TextAlign.Center
            )

            Text(
                text = "Escribe cualquier cita bíblica arriba (como Hebreos 4:12, Salmos 23:1 o Apocalipsis 3:20) o elige un ejemplo rápido para desplegar sus 6 tarjetas de estudio.",
                style = MaterialTheme.typography.bodyMedium,
                color = ExtraerTextSecondary,
                textAlign = TextAlign.Center
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BibleExtractCatalog.quickExampleReferences.take(5).forEach { ref ->
                    CompactGoldPillChip(
                        label = ref,
                        leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                        iconTint = ExtraerGold,
                        onClick = { onSelectExample(ref) },
                        containerColor = ExtraerNightBg,
                        contentColor = RadiantCreamGold,
                        borderColor = ExtraerGold.copy(alpha = 0.55f),
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.testTag("extraer_empty_example_$ref")
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtractExpandableCard(
    cardId: ExtractCardId,
    icon: ImageVector,
    subtitle: String,
    isExpanded: Boolean,
    onToggle: () -> Unit,
    onCopy: () -> Unit,
    content: @Composable () -> Unit
) {
    val borderColor = if (isExpanded) ExtraerGold else MaterialTheme.colorScheme.outlineVariant
    val borderWidth = if (isExpanded) 1.6.dp else 1.dp

    Card(
        colors = CardDefaults.cardColors(containerColor = ExtraerCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(borderWidth, borderColor),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("extraer_card_${cardId.name}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 10.dp)
                    .testTag("extraer_card_header_${cardId.name}"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = if (isExpanded) ExtraerGold else ExtraerNightBg,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isExpanded) ExtraerGold else ExtraerGoldDeep.copy(alpha = 0.5f)
                    )
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (isExpanded) ExtraerNightBg else ExtraerGold,
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = cardId.title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (isExpanded) ExtraerGold else ExtraerTextPrimary
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = ExtraerTextSecondary,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onCopy,
                    modifier = Modifier.testTag("extraer_copy_${cardId.name}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.ContentCopy,
                        contentDescription = "Copiar ${cardId.title}",
                        tint = ExtraerTextSecondary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                IconButton(
                    onClick = onToggle,
                    modifier = Modifier.testTag("extraer_toggle_${cardId.name}")
                ) {
                    Icon(
                        imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                        contentDescription = if (isExpanded) "Contraer ${cardId.title}" else "Expandir ${cardId.title}",
                        tint = if (isExpanded) ExtraerGold else RadiantCreamGold
                    )
                }
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = ExtraerGold.copy(alpha = 0.25f))
                    content()
                }
            }
        }
    }
}

@Composable
private fun ExtractCompareSection(analysis: BibleExtractAnalysis) {
    val loadedItems = analysis.comparisons.filter { !it.text.isNullOrBlank() }
    val loadingItems = analysis.comparisons.filter { it.isLoading }

    if (analysis.differingNormalizedWords.isNotEmpty() && loadedItems.size >= 2) {
        Text(
            text = "Las palabras resaltadas en dorado reflejan variaciones de traducción entre versiones:",
            style = MaterialTheme.typography.bodySmall,
            color = ExtraerGold
        )
    }

    if (loadingItems.isNotEmpty()) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            CircularProgressIndicator(
                color = ExtraerGold,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
            )
            Text(
                text = "Sincronizando traducciones adicionales…",
                style = MaterialTheme.typography.bodySmall,
                color = ExtraerTextSecondary
            )
        }
    }

    if (loadedItems.isEmpty()) {
        Text(
            text = "No se encontraron traducciones cargadas para ${analysis.referenceLabel}.",
            style = MaterialTheme.typography.bodyMedium,
            color = ExtraerTextSecondary
        )
    } else {
        loadedItems.forEach { item ->
            val verseText = item.text.orEmpty()
            val annotatedText = remember(verseText, analysis.differingNormalizedWords) {
                buildDiffHighlightedText(verseText, analysis.differingNormalizedWords)
            }
            Surface(
                color = ExtraerNightBg,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    width = 1.dp,
                    color = if (item.version.code == analysis.activeVersionCode) {
                        ExtraerGold.copy(alpha = 0.7f)
                    } else {
                        MaterialTheme.colorScheme.outlineVariant
                    }
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            color = DeepBurnishedGold,
                            shape = RoundedCornerShape(6.dp),
                            border = BorderStroke(1.dp, ExtraerGold.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = item.version.code,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = RadiantCreamGold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = item.version.name,
                            style = MaterialTheme.typography.bodySmall,
                            color = ExtraerTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = annotatedText,
                        style = MaterialTheme.typography.bodyLarge,
                        color = ExtraerTextPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtractHistoricalSection(analysis: BibleExtractAnalysis) {
    ExtraerInfoBlock(label = "Época aproximada", body = analysis.historicalEra)
    ExtraerInfoBlock(label = "Situación política y social", body = analysis.politicalSocialSituation)
    ExtraerInfoBlock(label = "Situación espiritual de los destinatarios", body = analysis.spiritualSituation)
    ExtraerInfoBlock(label = "Qué ocurría en ese momento del libro", body = analysis.momentInBook)
}

@Composable
private fun ExtractCustomsSection(analysis: BibleExtractAnalysis) {
    ExtraerInfoBlock(label = "Panorama cultural de la época", body = analysis.periodCulturalSummary)

    analysis.customsItems.forEach { custom ->
        Surface(
            color = ExtraerNightBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ExtraerGoldDeep.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = custom.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = ExtraerGold,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        color = StoneAltar,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = custom.periodTag,
                            style = MaterialTheme.typography.labelSmall,
                            color = RadiantCreamGold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Text(
                    text = custom.summary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExtraerTextPrimary
                )
                Text(
                    text = custom.historicalDetail,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExtraerTextSecondary
                )
                Text(
                    text = "Sentido en el pasaje: ${custom.interpretiveRelevance}",
                    style = MaterialTheme.typography.bodySmall,
                    fontStyle = FontStyle.Italic,
                    color = RadiantCreamGold
                )
            }
        }
    }
}

@Composable
private fun ExtractAuthorshipSection(analysis: BibleExtractAnalysis) {
    ExtraerInfoBlock(label = "Autor tradicional del libro", body = analysis.traditionalAuthor)
    analysis.authorshipDebate?.let { debate ->
        ExtraerInfoBlock(label = "Posturas académicas relevantes", body = debate)
    }
    ExtraerInfoBlock(label = "Lugar y fecha aproximada de redacción", body = analysis.placeAndDate)
    ExtraerInfoBlock(label = "Propósito del autor", body = analysis.authorPurpose)
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ExtractBreakdownSection(
    analysis: BibleExtractAnalysis,
    onStudyStrongCode: (String) -> Unit
) {
    ExtraerInfoBlock(label = "Idea central", body = analysis.centralIdea)

    Text(
        text = "Desglose por frases clave",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = ExtraerGold
    )

    analysis.phraseBreakdowns.forEach { phrase ->
        Surface(
            color = ExtraerNightBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "«${phrase.phrase}»",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = RadiantCreamGold,
                        modifier = Modifier.weight(1f)
                    )
                    phrase.strongCode?.let { code ->
                        Spacer(modifier = Modifier.width(8.dp))
                        CompactGoldPillChip(
                            label = code,
                            leadingIcon = Icons.Rounded.Translate,
                            iconTint = ExtraerGold,
                            onClick = { onStudyStrongCode(code) },
                            containerColor = SlateSanctuary,
                            contentColor = RadiantCreamGold,
                            borderColor = ExtraerGold.copy(alpha = 0.6f)
                        )
                    }
                }
                Text(
                    text = phrase.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExtraerTextPrimary
                )
            }
        }
    }

    ExtraerInfoBlock(label = "Sentido dentro del párrafo inmediato", body = analysis.immediateParagraphSense)

    if (analysis.strongCodes.isNotEmpty()) {
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            analysis.strongCodes.forEach { code ->
                key(code) {
                    CompactGoldPillChip(
                        label = code,
                        leadingIcon = Icons.Rounded.Translate,
                        iconTint = ExtraerGold,
                        onClick = { onStudyStrongCode(code) },
                        containerColor = ExtraerNightBg,
                        contentColor = RadiantCreamGold,
                        borderColor = ExtraerGoldDeep.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ExtractCrossReferencesSection(
    analysis: BibleExtractAnalysis,
    onSelectCrossReference: (String) -> Unit
) {
    Text(
        text = "Toca cualquier referencia para cargarla directamente en el buscador de Extraer:",
        style = MaterialTheme.typography.bodySmall,
        color = ExtraerTextSecondary
    )

    analysis.crossReferences.forEach { item ->
        Surface(
            color = ExtraerNightBg,
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, ExtraerGoldDeep.copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectCrossReference(item.reference) }
                .testTag("extraer_crossref_${item.reference}")
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = DeepBurnishedGold,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, ExtraerGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = "${item.reference} · ${item.versionCode}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = RadiantCreamGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.ChevronRight,
                        contentDescription = "Cargar ${item.reference}",
                        tint = ExtraerGold,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = item.previewText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = ExtraerTextPrimary
                )

                Text(
                    text = item.themeNote,
                    style = MaterialTheme.typography.bodySmall,
                    color = ExtraerGold.copy(alpha = 0.9f)
                )
            }
        }
    }
}

@Composable
private fun ExtraerInfoBlock(
    label: String,
    body: String
) {
    Surface(
        color = ExtraerNightBg,
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = ExtraerGold
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ExtraerTextPrimary
            )
        }
    }
}

private fun iconForCard(cardId: ExtractCardId): ImageVector = when (cardId) {
    ExtractCardId.COMPARAR -> Icons.AutoMirrored.Rounded.CompareArrows
    ExtractCardId.CONTEXTO_HISTORICO -> Icons.Rounded.HistoryEdu
    ExtractCardId.USOS_COSTUMBRES -> Icons.Rounded.Public
    ExtractCardId.QUIEN_LO_ESCRIBIO -> Icons.Rounded.PersonSearch
    ExtractCardId.EXTRACCION_VERSICULO -> Icons.Rounded.AutoStories
    ExtractCardId.REFERENCIA_BIBLICA -> Icons.Rounded.AccountTree
}

private fun subtitleForCard(cardId: ExtractCardId, analysis: BibleExtractAnalysis): String = when (cardId) {
    ExtractCardId.COMPARAR -> {
        val loadedCount = analysis.comparisons.count { !it.text.isNullOrBlank() }
        "$loadedCount versión(es) disponibles con variaciones resaltadas"
    }
    ExtractCardId.CONTEXTO_HISTORICO -> analysis.historicalEra
    ExtractCardId.USOS_COSTUMBRES -> "${analysis.customsItems.size} práctica(s) culturales vinculadas"
    ExtractCardId.QUIEN_LO_ESCRIBIO -> analysis.traditionalAuthor
    ExtractCardId.EXTRACCION_VERSICULO -> "${analysis.phraseBreakdowns.size} frase(s) clave y contexto inmediato"
    ExtractCardId.REFERENCIA_BIBLICA -> "${analysis.crossReferences.size} pasaje(s) relacionados para explorar"
}

private fun buildDiffHighlightedText(
    text: String,
    differingWords: Set<String>
): AnnotatedString {
    if (differingWords.isEmpty()) return AnnotatedString(text)
    val highlightStyle = SpanStyle(
        color = ExtraerGold,
        background = ExtraerGold.copy(alpha = 0.16f),
        fontWeight = FontWeight.Bold
    )
    return buildAnnotatedString {
        var cursor = 0
        SearchTextUtils.extractWordMatches(text).forEach { match ->
            if (match.range.first > cursor) {
                append(text.substring(cursor, match.range.first))
            }
            val token = match.value
            val normalized = VerseComparisonHelper.normalizeWord(token)
            if (normalized in differingWords) {
                withStyle(highlightStyle) {
                    append(token)
                }
            } else {
                append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < text.length) {
            append(text.substring(cursor))
        }
    }
}
