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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.data.ResolvedBibleCommentary
import com.example.data.SearchTextUtils
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.components.rememberHighlightedText

private val ComNightBg = Color(0xFF0A111A)
private val ComCardBg = Color(0xFF131E2C)
private val ComInactiveBorder = Color(0xFF1E2D3F)
private val ComGold = Color(0xFFF3C669)
private val ComGoldDeep = Color(0xFFD4A349)
private val ComTextPrimary = Color(0xFFF5F2EB)
private val ComTextSecondary = Color(0xFFA0AEC0)

private val ComVerseHighlightStyle = SpanStyle(
    background = ComGold,
    color = ComNightBg,
    fontWeight = FontWeight.ExtraBold
)

private val ComBodyHighlightStyle = SpanStyle(
    background = ComGold.copy(alpha = 0.28f),
    color = ComGold,
    fontWeight = FontWeight.Bold
)

@Composable
fun ComentariosBiblicosScreen(
    query: String,
    keywordChips: List<String>,
    entries: List<ResolvedBibleCommentary>,
    onQueryChange: (String) -> Unit,
    onClearQuery: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onSendToNotes: (ResolvedBibleCommentary) -> Unit,
    onOpenHermeneutica: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    @Suppress("DEPRECATION")
    val clipboard = LocalClipboardManager.current
    val copiedMessage = stringResource(R.string.comentarios_copied_msg)
    val trimmedQuery = query.trim()
    val normQuery = remember(trimmedQuery) { SearchTextUtils.normalizeForSearch(trimmedQuery) }

    var activeCardId by rememberSaveable { mutableStateOf("hebreos_4_12") }
    val resolvedActiveId = remember(entries, activeCardId) {
        if (entries.any { it.entry.id == activeCardId }) {
            activeCardId
        } else {
            entries.firstOrNull()?.entry?.id
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Selector de flujo vinculado con Hermenéutica
        item(contentType = "com_study_switcher") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = ComCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ComInactiveBorder),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenHermeneutica)
                        .testTag("comentarios_switch_to_hermeneutica")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                            contentDescription = null,
                            tint = ComTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hermenéutica",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = ComTextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = ComGold,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ComGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("comentarios_switch_active")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = ComNightBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Comentarios Bíblicos",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ComNightBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Encabezado del apartado
        item(contentType = "com_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = ComCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, ComGold.copy(alpha = 0.55f)),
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
                        color = ComNightBg,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, ComGold.copy(alpha = 0.55f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Forum,
                                contentDescription = null,
                                tint = ComGold,
                                modifier = Modifier.size(23.dp)
                            )
                        }
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "Comentarios Bíblicos",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = ComGold,
                            modifier = Modifier.testTag("comentarios_header_title")
                        )
                        Text(
                            text = "Análisis exegético, gramatical, literario e histórico vinculado al texto de tu traducción activa",
                            style = MaterialTheme.typography.bodySmall,
                            color = ComTextSecondary
                        )
                    }
                }
            }
        }

        // Buscador de palabras + chips de palabras clave extraídas del texto activo
        item(contentType = "com_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar palabra en el texto o comentario...",
                            color = ComTextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = ComGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(
                                onClick = onClearQuery,
                                modifier = Modifier.testTag("comentarios_clear_search")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = ComTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = ComGold,
                        unfocusedBorderColor = ComInactiveBorder,
                        focusedContainerColor = ComCardBg,
                        unfocusedContainerColor = ComCardBg,
                        focusedTextColor = ComTextPrimary,
                        unfocusedTextColor = ComTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comentarios_search_input")
                )

                if (keywordChips.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(
                            items = keywordChips,
                            key = { it },
                            contentType = { "com_keyword_chip" }
                        ) { keyword ->
                            val isSelected = normQuery == SearchTextUtils.normalizeForSearch(keyword)
                            CompactGoldPillChip(
                                label = keyword,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                onClick = {
                                    if (isSelected) onClearQuery() else onQueryChange(keyword)
                                },
                                containerColor = if (isSelected) ComGold else ComNightBg,
                                contentColor = if (isSelected) ComNightBg else ComGold,
                                borderColor = if (isSelected) ComGold else ComGoldDeep.copy(alpha = 0.55f),
                                modifier = Modifier.testTag("comentarios_keyword_chip_$keyword")
                            )
                        }
                    }
                }

                val countLabel = if (trimmedQuery.isNotEmpty()) {
                    "${entries.size} comentario(s) para «$trimmedQuery»"
                } else {
                    "${entries.size} comentarios exegéticos disponibles"
                }
                Text(
                    text = countLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ComGold,
                    modifier = Modifier.testTag("comentarios_results_counter")
                )
            }
        }

        // Estado vacío o tarjetas apiladas
        if (entries.isEmpty()) {
            item(contentType = "com_empty") {
                Surface(
                    color = ComCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, ComInactiveBorder),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("comentarios_empty_state")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = ComGold,
                            modifier = Modifier.size(38.dp)
                        )
                        Text(
                            text = "No se encontraron comentarios para «$trimmedQuery»",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = ComTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con palabras clave del texto bíblico como palabra, viva, eficaz, espada, alma, espíritu o corazón.",
                            style = MaterialTheme.typography.bodySmall,
                            color = ComTextSecondary,
                            textAlign = TextAlign.Center
                        )
                        Button(
                            onClick = onClearQuery,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ComGold,
                                contentColor = ComNightBg
                            ),
                            modifier = Modifier.testTag("comentarios_empty_clear_search")
                        ) {
                            Text(
                                text = "Limpiar búsqueda",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        } else {
            items(
                items = entries,
                key = { it.entry.id },
                contentType = { "com_card" }
            ) { item ->
                val isActive = item.entry.id == resolvedActiveId
                CommentaryStudyCard(
                    item = item,
                    highlightQuery = trimmedQuery,
                    isActive = isActive,
                    onActivate = { activeCardId = item.entry.id },
                    onOpenBibleReference = { onOpenBibleReference(item.entry.reference) },
                    onOpenStrongCode = onOpenStrongCode,
                    onCopyEntry = {
                        activeCardId = item.entry.id
                        val text = formatCommentaryForCopy(item)
                        clipboard.setText(AnnotatedString(text))
                        onShowMessage(copiedMessage)
                    },
                    onSendToNotes = {
                        activeCardId = item.entry.id
                        onSendToNotes(item)
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CommentaryStudyCard(
    item: ResolvedBibleCommentary,
    highlightQuery: String,
    isActive: Boolean,
    onActivate: () -> Unit,
    onOpenBibleReference: () -> Unit,
    onOpenStrongCode: (String) -> Unit,
    onCopyEntry: () -> Unit,
    onSendToNotes: () -> Unit
) {
    val entry = item.entry
    val cardBorder = if (isActive) {
        BorderStroke(1.5.dp, ComGold.copy(alpha = 0.85f))
    } else {
        BorderStroke(1.dp, ComInactiveBorder)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = ComCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = cardBorder,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .clickable(onClick = onActivate)
            .testTag("comentarios_card_${entry.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Insignia superior dorada con la cita bíblica y la traducción activa
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = ComGold,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.testTag("comentarios_badge_${entry.id}")
                ) {
                    Text(
                        text = "${entry.reference} · ${item.versionCode}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = ComNightBg,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }

                CompactGoldPillChip(
                    label = "Leer pasaje",
                    leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                    onClick = onOpenBibleReference,
                    containerColor = ComNightBg,
                    contentColor = ComGold,
                    borderColor = if (isActive) ComGold.copy(alpha = 0.65f) else ComInactiveBorder,
                    modifier = Modifier.testTag("comentarios_read_${entry.id}")
                )
            }

            // Título temático del comentario
            Text(
                text = rememberHighlightedText(
                    text = entry.sectionTitle,
                    rawQuery = highlightQuery,
                    highlightStyle = ComVerseHighlightStyle
                ),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = ComGold
            )

            // Texto bíblico del pasaje en la traducción activa con palabras buscadas resaltadas
            Surface(
                color = ComNightBg,
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(
                    1.dp,
                    if (isActive) ComGold.copy(alpha = 0.5f) else ComInactiveBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = rememberHighlightedText(
                        text = "«${item.verseText}»",
                        rawQuery = highlightQuery,
                        highlightStyle = ComVerseHighlightStyle
                    ),
                    style = MaterialTheme.typography.bodyLarge,
                    fontStyle = FontStyle.Italic,
                    color = ComTextPrimary,
                    modifier = Modifier.padding(13.dp)
                )
            }

            // Bloque de comentario exegético y contextual organizado por palabra o frase
            Surface(
                color = ComNightBg.copy(alpha = 0.78f),
                shape = MaterialTheme.shapes.medium,
                border = BorderStroke(1.dp, ComInactiveBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(13.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = ComGoldDeep,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Comentario exegético y contextual",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = ComGoldDeep
                        )
                    }

                    Text(
                        text = rememberHighlightedText(
                            text = entry.contextualSummary,
                            rawQuery = highlightQuery,
                            highlightStyle = ComBodyHighlightStyle
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = ComTextSecondary
                    )

                    entry.phraseNotes.forEachIndexed { index, phraseNote ->
                        Surface(
                            color = ComCardBg,
                            shape = MaterialTheme.shapes.small,
                            border = BorderStroke(1.dp, ComInactiveBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(11.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = rememberHighlightedText(
                                            text = "«${phraseNote.phrase}»",
                                            rawQuery = highlightQuery,
                                            highlightStyle = ComVerseHighlightStyle
                                        ),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ComGold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    phraseNote.strongCode?.let { strongCode ->
                                        Spacer(modifier = Modifier.width(8.dp))
                                        CompactGoldPillChip(
                                            label = strongCode,
                                            leadingIcon = Icons.Rounded.Translate,
                                            fontWeight = FontWeight.Bold,
                                            onClick = { onOpenStrongCode(strongCode) },
                                            containerColor = ComNightBg,
                                            contentColor = ComGold,
                                            borderColor = ComGold.copy(alpha = 0.55f),
                                            modifier = Modifier.testTag("comentarios_phrase_strong_${entry.id}_${index}_$strongCode")
                                        )
                                    }
                                }

                                Text(
                                    text = rememberHighlightedText(
                                        text = phraseNote.grammaticalAndLiterarySense,
                                        rawQuery = highlightQuery,
                                        highlightStyle = ComBodyHighlightStyle
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ComTextPrimary.copy(alpha = 0.92f)
                                )
                            }
                        }
                    }
                }
            }

            // Chips tocables de códigos Strong relacionados
            if (entry.strongCodes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Términos Strong en este pasaje",
                        style = MaterialTheme.typography.labelSmall,
                        color = ComTextSecondary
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
                                    containerColor = ComNightBg,
                                    contentColor = ComGold,
                                    borderColor = ComGold.copy(alpha = 0.55f),
                                    modifier = Modifier.testTag("comentarios_strong_${entry.id}_$code")
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = ComInactiveBorder)

            // Botones de acción inferiores: "Copiar cita" y "Enviar a Notas"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onCopyEntry,
                    border = BorderStroke(1.dp, ComGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = ComGold),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("comentarios_copy_${entry.id}")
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
                        containerColor = ComGold,
                        contentColor = ComNightBg
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 48.dp)
                        .testTag("comentarios_send_notes_${entry.id}")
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

private fun formatCommentaryForCopy(item: ResolvedBibleCommentary): String {
    val entry = item.entry
    return buildString {
        appendLine("${entry.reference} · ${item.versionCode}")
        appendLine("«${item.verseText}»")
        appendLine()
        appendLine("Comentario: ${entry.sectionTitle}")
        appendLine(entry.contextualSummary)
        appendLine()
        entry.phraseNotes.forEach { note ->
            val strongTag = note.strongCode?.let { " [$it]" }.orEmpty()
            appendLine("- «${note.phrase}»$strongTag: ${note.grammaticalAndLiterarySense}")
        }
        if (entry.strongCodes.isNotEmpty()) {
            appendLine()
            append("Strong: ${entry.strongCodes.joinToString(", ")}")
        }
    }
}
