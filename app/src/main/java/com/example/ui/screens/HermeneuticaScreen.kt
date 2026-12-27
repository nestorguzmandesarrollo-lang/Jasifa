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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPasteSearch
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Public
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.HermeneuticsCatalog
import com.example.data.HermeneuticsSection
import com.example.ui.components.CompactGoldPillChip

private val HermNightBg = Color(0xFF0A111A)
private val HermCardBg = Color(0xFF131E2C)
private val HermGold = Color(0xFFF3C669)
private val HermGoldDeep = Color(0xFFD4A349)
private val HermTextPrimary = Color(0xFFF5F2EB)
private val HermTextSecondary = Color(0xFFA0AEC0)

@Composable
fun HermeneuticaScreen(
    query: String,
    selectedSectionId: String?,
    sections: List<HermeneuticsSection>,
    onQueryChange: (String) -> Unit,
    onSelectSection: (String?) -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: (HermeneuticsSection) -> Unit,
    onOpenTiposAntitipos: () -> Unit = {},
    onOpenComentarios: () -> Unit = {},
    onOpenUsosCostumbres: () -> Unit = {},
    onOpenExtraer: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var expandedIds by remember { mutableStateOf(setOf("principios_fundamentales")) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(contentType = "hermeneutica_study_switcher") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    color = HermGold,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HermGold),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .testTag("hermeneutica_switch_active")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                            contentDescription = null,
                            tint = HermNightBg,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Hermenéutica",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = HermNightBg,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    color = HermCardBg,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, HermGoldDeep.copy(alpha = 0.5f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onOpenComentarios)
                        .testTag("hermeneutica_switch_to_comentarios")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Forum,
                            contentDescription = null,
                            tint = HermGold,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Comentarios Bíblicos",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = HermGold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Encabezado y tarjeta introductoria
        item(contentType = "hermeneutica_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = HermCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, HermGold.copy(alpha = 0.45f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            color = HermNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HermGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                                    contentDescription = null,
                                    tint = HermGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Hermenéutica",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = HermGold,
                                modifier = Modifier.testTag("hermeneutica_header_title")
                            )
                            Text(
                                text = "Del griego hermēneuō: explicar, traducir o interpretar",
                                style = MaterialTheme.typography.labelMedium,
                                color = HermGoldDeep
                            )
                        }
                    }

                    Text(
                        text = "Es el arte y la ciencia de interpretar correctamente un texto bíblico para descubrir el sentido que el autor quiso comunicar a sus lectores originales antes de aplicarlo hoy.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HermTextPrimary
                    )

                    OutlinedButton(
                        onClick = onOpenTiposAntitipos,
                        border = BorderStroke(1.dp, HermGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HermNightBg,
                            contentColor = HermGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hermeneutica_open_tipos_antitipos")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Layers,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Explorar: Tipos y Antitipos de la Biblia",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenUsosCostumbres,
                        border = BorderStroke(1.dp, HermGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HermNightBg,
                            contentColor = HermGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hermeneutica_open_usos_costumbres")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Public,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Explorar: Usos y Costumbres",
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenExtraer,
                        border = BorderStroke(1.dp, HermGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = HermNightBg,
                            contentColor = HermGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hermeneutica_open_extraer")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentPasteSearch,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Explorar: Extraer versículo",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Buscador en tiempo real + chips de los 5 bloques
        item(contentType = "hermeneutica_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar principio, género, figura o cita (ej. contexto, parábola, Nehemías 8:8)…",
                            color = HermTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HermGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = HermTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HermGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = HermCardBg,
                        unfocusedContainerColor = HermCardBg,
                        focusedTextColor = HermTextPrimary,
                        unfocusedTextColor = HermTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hermeneutica_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "hermeneutica_filter_chip") {
                        val selectedAll = selectedSectionId == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectSection(null) },
                            label = {
                                Text(
                                    text = "Todas (5)",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HermNightBg,
                                labelColor = HermTextPrimary,
                                selectedContainerColor = HermGold,
                                selectedLabelColor = HermNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = HermGold
                            ),
                            modifier = Modifier.testTag("hermeneutica_chip_all")
                        )
                    }

                    items(
                        items = HermeneuticsCatalog.sections,
                        key = { it.id },
                        contentType = { "hermeneutica_filter_chip" }
                    ) { sec ->
                        val isSelected = selectedSectionId == sec.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectSection(if (isSelected) null else sec.id)
                            },
                            label = {
                                Text(
                                    text = "${sec.number}. ${sec.shortChipLabel}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HermNightBg,
                                labelColor = HermTextPrimary,
                                selectedContainerColor = HermGold,
                                selectedLabelColor = HermNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = HermGold
                            ),
                            modifier = Modifier.testTag("hermeneutica_chip_${sec.id}")
                        )
                    }
                }
            }
        }

        if (sections.isEmpty()) {
            item(contentType = "hermeneutica_empty") {
                Surface(
                    color = HermCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, HermGoldDeep.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ManageSearch,
                            contentDescription = null,
                            tint = HermGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No se encontraron guías para «$query»",
                            style = MaterialTheme.typography.titleMedium,
                            color = HermTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con términos como contexto, parábola, metáfora, eiségesis o citas como Nehemías 8:8.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HermTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = sections,
                key = { it.id },
                contentType = { "hermeneutica_card" }
            ) { section ->
                val forceExpanded = query.isNotBlank() || selectedSectionId != null
                val isExpanded = forceExpanded || (section.id in expandedIds)

                HermeneuticsSectionCard(
                    section = section,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedIds = if (section.id in expandedIds) {
                            expandedIds - section.id
                        } else {
                            expandedIds + section.id
                        }
                    },
                    onOpenBibleReference = onOpenBibleReference,
                    onSendToNotes = { onSendToNotes(section) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HermeneuticsSectionCard(
    section: HermeneuticsSection,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HermCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = if (isExpanded) 1.4.dp else 1.dp,
            color = if (isExpanded) HermGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hermeneutica_card_${section.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cabecera desplegable
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (isExpanded) HermGold else HermNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HermGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${section.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isExpanded) HermNightBg else HermGold
                            )
                        }
                    }

                    Column {
                        Text(
                            text = section.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HermGold
                        )
                        Text(
                            text = section.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = HermTextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer ${section.title}" else "Expandir ${section.title}",
                    tint = HermGold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = HermGoldDeep.copy(alpha = 0.25f))

                    // Resumen claro
                    Surface(
                        color = HermNightBg,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = section.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HermTextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Viñetas breves
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Claves prácticas",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = HermGoldDeep
                        )
                        section.keyPoints.forEach { point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HermGold
                                )
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HermTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Citas bíblicas interactivas
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Citas bíblicas clave (toca para abrir en Biblia)",
                            style = MaterialTheme.typography.labelMedium,
                            color = HermTextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            section.bibleRefs.forEach { ref ->
                                key(ref) {
                                    CompactGoldPillChip(
                                        label = ref,
                                        leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                        onClick = { onOpenBibleReference(ref) },
                                        containerColor = HermNightBg,
                                        contentColor = HermGold,
                                        borderColor = HermGold.copy(alpha = 0.6f),
                                        modifier = Modifier.testTag("hermeneutica_ref_${section.id}_$ref")
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Botón Enviar a Notas
                    Button(
                        onClick = onSendToNotes,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = HermGold,
                            contentColor = HermNightBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("hermeneutica_send_notes_${section.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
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
