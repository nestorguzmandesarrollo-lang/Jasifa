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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.ContentPasteSearch
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleTypologyEntry
import com.example.data.TypologyBasisKind
import com.example.data.TypologyCategory
import com.example.ui.ActiveBiblePreviewState
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.rememberHighlightedText
import androidx.compose.foundation.clickable

private val TypoNightBg = Color(0xFF0A111A)
private val TypoCardBg = Color(0xFF131E2C)
private val TypoGold = Color(0xFFF3C669)
private val TypoGoldDeep = Color(0xFFD4A349)
private val TypoTextPrimary = Color(0xFFF5F2EB)
private val TypoTextSecondary = Color(0xFFA0AEC0)

private val TypoTitleHighlightStyle = SpanStyle(
    background = TypoGold,
    color = TypoNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val TypoBodyHighlightStyle = SpanStyle(
    background = TypoGold.copy(alpha = 0.28f),
    color = TypoGold,
    fontWeight = FontWeight.Bold
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TiposAntitiposScreen(
    query: String,
    selectedCategory: TypologyCategory?,
    entries: List<BibleTypologyEntry>,
    biblePreviewState: ActiveBiblePreviewState,
    onQueryChange: (String) -> Unit,
    onSelectCategory: (TypologyCategory?) -> Unit,
    onClearFilters: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendReferenceToCompare: (String) -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onSendToNotes: (BibleTypologyEntry) -> Unit,
    onOpenNumerologia: () -> Unit = {},
    onOpenComentarios: () -> Unit = {},
    onOpenUsosCostumbres: () -> Unit = {},
    onOpenConcordancia: () -> Unit = {},
    onOpenExtraer: () -> Unit = {},
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.tipos_copied_msg)
    val trimmedQuery = query.trim()

    var selectedCitationForAction by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(contentType = "tipos_study_switcher") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = TypoGold,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("tipos_switch_active")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = TypoNightBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Tipos y Antitipos",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TypoNightBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = TypoCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenNumerologia)
                        .testTag("tipos_switch_to_numerologia")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Pin,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Numerología Bíblica",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TypoGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item(contentType = "tipos_comentarios_link") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = TypoCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenComentarios)
                        .testTag("tipos_switch_to_comentarios")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Comentarios",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TypoGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = TypoCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenUsosCostumbres)
                        .testTag("tipos_switch_to_costumbres")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Usos y Costumbres",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TypoGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        item(contentType = "tipos_concordancia_link") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = TypoCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenConcordancia)
                        .testTag("tipos_switch_to_concordancia")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Concordancia",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TypoGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = TypoCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenExtraer)
                        .testTag("tipos_switch_to_extraer")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPasteSearch,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Extraer",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = TypoGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // 1. Encabezado principal
        item(contentType = "tipos_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = TypoCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, TypoGold.copy(alpha = 0.5f)),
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
                        color = TypoNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, TypoGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Layers,
                                contentDescription = null,
                                tint = TypoGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "TIPOS Y ANTITIPOS DE LA BIBLIA",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = TypoGold,
                            modifier = Modifier.testTag("tipos_header_title")
                        )
                        Text(
                            text = "Correspondencias bíblicas entre sombras del Antiguo Testamento y su cumplimiento en el Nuevo Testamento",
                            style = MaterialTheme.typography.bodySmall,
                            color = TypoGoldDeep
                        )
                    }
                }
            }
        }

        // 2. Buscador en tiempo real + chips de filtro por categoría + contador
        item(contentType = "tipos_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar cordero, pascua, maná, Melquisedec, Éxodo 12, Hebreos…",
                            color = TypoTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TypoGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("tipos_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = TypoTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TypoGold,
                        unfocusedBorderColor = TypoGoldDeep.copy(alpha = 0.45f),
                        focusedContainerColor = TypoCardBg,
                        unfocusedContainerColor = TypoCardBg,
                        focusedTextColor = TypoTextPrimary,
                        unfocusedTextColor = TypoTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tipos_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "tipos_cat_chip") {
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
                                containerColor = TypoNightBg,
                                labelColor = TypoTextPrimary,
                                selectedContainerColor = TypoGold,
                                selectedLabelColor = TypoNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = TypoGoldDeep.copy(alpha = 0.4f),
                                selectedBorderColor = TypoGold
                            ),
                            modifier = Modifier.testTag("tipos_cat_all")
                        )
                    }

                    items(
                        items = TypologyCategory.entries,
                        key = { it.name },
                        contentType = { "tipos_cat_chip" }
                    ) { category ->
                        val isSelected = selectedCategory == category
                        FilterChip(
                            selected = isSelected,
                            onClick = { onSelectCategory(if (isSelected) null else category) },
                            label = {
                                Text(
                                    text = category.label,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = TypoNightBg,
                                labelColor = TypoTextPrimary,
                                selectedContainerColor = TypoGold,
                                selectedLabelColor = TypoNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = TypoGoldDeep.copy(alpha = 0.4f),
                                selectedBorderColor = TypoGold
                            ),
                            modifier = Modifier.testTag("tipos_cat_${category.name}")
                        )
                    }
                }

                val counterLabel = when {
                    trimmedQuery.isNotEmpty() && selectedCategory != null ->
                        "${entries.size} correspondencia(s) para «$trimmedQuery» en ${selectedCategory.label}"
                    trimmedQuery.isNotEmpty() ->
                        "${entries.size} correspondencia(s) para «$trimmedQuery»"
                    selectedCategory != null ->
                        "${entries.size} correspondencia(s) en ${selectedCategory.label}"
                    else ->
                        "${entries.size} correspondencias bíblicas (AT → NT)"
                }
                Text(
                    text = counterLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = TypoGold,
                    modifier = Modifier.testTag("tipos_results_counter")
                )
            }
        }

        // 3. Estado vacío o listado de tarjetas de estudio tipológico
        if (entries.isEmpty()) {
            item(contentType = "tipos_empty") {
                Surface(
                    color = TypoCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("tipos_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            tint = TypoGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = if (trimmedQuery.isNotEmpty()) {
                                "No se encontraron correspondencias para «$trimmedQuery»"
                            } else {
                                "No hay correspondencias en esta categoría"
                            },
                            style = MaterialTheme.typography.titleMedium,
                            color = TypoTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con términos como cordero, pascua, maná, serpiente, Melquisedec, Adán, arca o citas como Éxodo 12 y Hebreos.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TypoTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onClearFilters,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = TypoGold,
                                contentColor = TypoNightBg
                            ),
                            modifier = Modifier.testTag("tipos_empty_clear_filter")
                        ) {
                            Text(
                                text = "Limpiar filtro",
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
                contentType = { "tipos_card" }
            ) { entry ->
                TypologyStudyCard(
                    entry = entry,
                    highlightQuery = trimmedQuery,
                    onClickReference = { ref -> selectedCitationForAction = ref },
                    onOpenStrongCode = onOpenStrongCode,
                    onCopyEntry = {
                        val copyText = formatTypologyForCopy(entry, biblePreviewState)
                        clipboard.setText(AnnotatedString(copyText))
                        onShowMessage(copiedMessage)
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
            containerColor = TypoCardBg,
            contentColor = TypoTextPrimary,
            dragHandle = { BottomSheetDefaults.DragHandle(color = TypoGoldDeep) },
            modifier = Modifier.testTag("tipos_citation_action_sheet")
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
                            color = TypoGold
                        )
                        Text(
                            text = "Elige cómo estudiar este pasaje bíblico",
                            style = MaterialTheme.typography.bodySmall,
                            color = TypoTextSecondary
                        )
                    }
                    IconButton(onClick = { selectedCitationForAction = null }) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cerrar opciones de pasaje",
                            tint = TypoGold
                        )
                    }
                }

                Surface(
                    color = TypoNightBg,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.4f)),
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
                                color = TypoGoldDeep
                            )
                            Text(
                                text = "«${preview.second}»",
                                style = MaterialTheme.typography.bodyMedium,
                                fontStyle = FontStyle.Italic,
                                color = TypoTextPrimary
                            )
                        } else {
                            Text(
                                text = "Texto no precargado todavía en la versión activa para $ref.",
                                style = MaterialTheme.typography.bodySmall,
                                color = TypoTextSecondary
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
                        border = BorderStroke(1.dp, TypoGold),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = TypoGold),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tipos_sheet_open_biblia")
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
                            containerColor = TypoGold,
                            contentColor = TypoNightBg
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("tipos_sheet_open_compare")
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
private fun TypologyStudyCard(
    entry: BibleTypologyEntry,
    highlightQuery: String,
    onClickReference: (String) -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    val isExplicit = entry.basisKind == TypologyBasisKind.EXPLICIT_TYPOLOGY

    Card(
        colors = CardDefaults.cardColors(containerColor = TypoCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("tipos_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Cabecera de tarjeta: categoría + título
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = TypoGold,
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = TypoNightBg,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }

                Surface(
                    color = TypoNightBg,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(
                        1.dp,
                        if (isExplicit) TypoGold else TypoGoldDeep.copy(alpha = 0.55f)
                    )
                ) {
                    Text(
                        text = entry.basisKind.label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isExplicit) TypoGold else TypoGoldDeep,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = rememberHighlightedText(
                    text = entry.title,
                    rawQuery = highlightQuery,
                    highlightStyle = TypoTitleHighlightStyle
                ),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = TypoGold
            )

            // Bloque 1: Tipo (Antiguo Testamento)
            Surface(
                color = TypoNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = TypoGold.copy(alpha = 0.16f),
                        shape = RoundedCornerShape(6.dp),
                        border = BorderStroke(1.dp, TypoGold.copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "Tipo (Antiguo Testamento)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TypoGold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = rememberHighlightedText(
                            text = entry.typeTitle,
                            rawQuery = highlightQuery,
                            highlightStyle = TypoBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TypoTextPrimary
                    )

                    Text(
                        text = rememberHighlightedText(
                            text = entry.typeDescription,
                            rawQuery = highlightQuery,
                            highlightStyle = TypoBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TypoTextPrimary.copy(alpha = 0.9f)
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.typeRefs.forEach { ref ->
                            key(ref) {
                                CompactGoldPillChip(
                                    label = ref,
                                    annotatedLabel = rememberHighlightedText(
                                        text = ref,
                                        rawQuery = highlightQuery,
                                        highlightStyle = TypoTitleHighlightStyle
                                    ),
                                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                    onClick = { onClickReference(ref) },
                                    containerColor = TypoCardBg,
                                    contentColor = TypoGold,
                                    borderColor = TypoGold.copy(alpha = 0.6f),
                                    modifier = Modifier.testTag("tipos_ref_ot_${entry.id}_$ref")
                                )
                            }
                        }
                    }
                }
            }

            // Bloque 2: Antitipo (Nuevo Testamento)
            Surface(
                color = TypoNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, TypoGold.copy(alpha = 0.65f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = TypoGold,
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = "Antitipo (Nuevo Testamento)",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = TypoNightBg,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Text(
                        text = rememberHighlightedText(
                            text = entry.antitypeTitle,
                            rawQuery = highlightQuery,
                            highlightStyle = TypoTitleHighlightStyle
                        ),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = TypoGold
                    )

                    Text(
                        text = rememberHighlightedText(
                            text = entry.antitypeDescription,
                            rawQuery = highlightQuery,
                            highlightStyle = TypoBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TypoTextPrimary
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.antitypeRefs.forEach { ref ->
                            key(ref) {
                                CompactGoldPillChip(
                                    label = ref,
                                    annotatedLabel = rememberHighlightedText(
                                        text = ref,
                                        rawQuery = highlightQuery,
                                        highlightStyle = TypoTitleHighlightStyle
                                    ),
                                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                    onClick = { onClickReference(ref) },
                                    containerColor = TypoCardBg,
                                    contentColor = TypoGold,
                                    borderColor = TypoGold.copy(alpha = 0.7f),
                                    modifier = Modifier.testTag("tipos_ref_nt_${entry.id}_$ref")
                                )
                            }
                        }
                    }
                }
            }

            // Bloque 3: Base bíblica y alcance
            Surface(
                color = TypoNightBg.copy(alpha = 0.75f),
                shape = MaterialTheme.shapes.small,
                border = BorderStroke(1.dp, TypoGoldDeep.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(11.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = TypoGoldDeep,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Base bíblica y alcance · ${entry.basisKind.label}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = TypoGoldDeep
                        )
                    }
                    Text(
                        text = rememberHighlightedText(
                            text = entry.basisExplanation,
                            rawQuery = highlightQuery,
                            highlightStyle = TypoBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = TypoTextSecondary
                    )
                }
            }

            // Chips opcionales de términos Strong relacionados
            if (entry.strongCodes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Términos Strong relacionados",
                        style = MaterialTheme.typography.labelSmall,
                        color = TypoTextSecondary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        entry.strongCodes.forEach { code ->
                            key(code) {
                                CompactGoldPillChip(
                                    label = code,
                                    leadingIcon = Icons.Rounded.Translate,
                                    fontWeight = FontWeight.Bold,
                                    onClick = { onOpenStrongCode(code) },
                                    containerColor = TypoNightBg,
                                    contentColor = TypoGold,
                                    borderColor = TypoGold.copy(alpha = 0.55f),
                                    modifier = Modifier.testTag("tipos_strong_${entry.id}_$code")
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = TypoGoldDeep.copy(alpha = 0.22f))

            // Botones inferiores: "Copiar cita" y "Enviar a Notas"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, TypoGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = TypoGold),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tipos_copy_${entry.id}")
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
                        containerColor = TypoGold,
                        contentColor = TypoNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("tipos_send_notes_${entry.id}")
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

private fun formatTypologyForCopy(
    entry: BibleTypologyEntry,
    previewState: ActiveBiblePreviewState
): String {
    val firstOt = entry.typeRefs.firstOrNull()?.let { ref ->
        previewState.lookupVersePreview(ref)?.let { (ver, txt) -> "$ref ($ver): «$txt»" }
    }
    val firstNt = entry.antitypeRefs.firstOrNull()?.let { ref ->
        previewState.lookupVersePreview(ref)?.let { (ver, txt) -> "$ref ($ver): «$txt»" }
    }
    return buildString {
        appendLine("${entry.title} [${entry.category.label}]")
        appendLine("Base: ${entry.basisKind.label}")
        appendLine()
        appendLine("Tipo (AT) — ${entry.typeTitle}")
        appendLine(entry.typeDescription)
        appendLine("Citas AT: ${entry.typeRefs.joinToString(", ")}")
        if (firstOt != null) appendLine(firstOt)
        appendLine()
        appendLine("Antitipo (NT) — ${entry.antitypeTitle}")
        appendLine(entry.antitypeDescription)
        appendLine("Citas NT: ${entry.antitypeRefs.joinToString(", ")}")
        if (firstNt != null) appendLine(firstNt)
        appendLine()
        append("Base bíblica y alcance: ${entry.basisExplanation}")
    }
}
