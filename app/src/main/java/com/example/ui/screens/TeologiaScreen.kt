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
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Layers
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.SystematicTheologyCatalog
import com.example.data.TheologyDivision
import com.example.ui.components.CompactGoldPillChip

private val TeologiaNightBg = Color(0xFF0A111A)
private val TeologiaCardBg = Color(0xFF131E2C)
private val TeologiaGold = Color(0xFFF3C669)
private val TeologiaGoldDeep = Color(0xFFD4A349)
private val TeologiaTextPrimary = Color(0xFFF5F2EB)
private val TeologiaTextSecondary = Color(0xFFA0AEC0)

@Composable
fun TeologiaScreen(
    query: String,
    selectedDivisionId: String?,
    divisions: List<TheologyDivision>,
    onQueryChange: (String) -> Unit,
    onSelectDivision: (String?) -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: (TheologyDivision) -> Unit,
    onOpenTiposAntitipos: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var expandedIds by remember { mutableStateOf(setOf("bibliologia")) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado y tarjeta introductoria
        item(contentType = "teologia_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = TeologiaCardBg),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, TeologiaGold.copy(alpha = 0.45f)),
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
                            color = TeologiaNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, TeologiaGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountBalance,
                                    contentDescription = null,
                                    tint = TeologiaGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Teología Sistemática",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = TeologiaGold,
                                modifier = Modifier.testTag("teologia_header_title")
                            )
                            Text(
                                text = "Las 10 divisiones doctrinales de la Escritura",
                                style = MaterialTheme.typography.labelMedium,
                                color = TeologiaGoldDeep
                            )
                        }
                    }

                    Text(
                        text = "Es el estudio ordenado y temático de lo que toda la Escritura enseña acerca de cada doctrina fundamental de la fe cristiana, integrando pasajes del Antiguo y del Nuevo Testamento con claridad pastoral y devocional.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = TeologiaTextPrimary
                    )

                    OutlinedButton(
                        onClick = onOpenTiposAntitipos,
                        border = BorderStroke(1.dp, TeologiaGold.copy(alpha = 0.65f)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = TeologiaNightBg,
                            contentColor = TeologiaGold
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teologia_open_tipos_antitipos")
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
                }
            }
        }

        // Buscador en tiempo real + chips de las 10 divisiones
        item(contentType = "teologia_controls") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar doctrina, concepto o cita (ej. Trinidad, gracia, Hebreos 4:12)…",
                            color = TeologiaTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = TeologiaGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = TeologiaTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = TeologiaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = TeologiaCardBg,
                        unfocusedContainerColor = TeologiaCardBg,
                        focusedTextColor = TeologiaTextPrimary,
                        unfocusedTextColor = TeologiaTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("teologia_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item(contentType = "teologia_filter_chip") {
                        val selectedAll = selectedDivisionId == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectDivision(null) },
                            label = {
                                Text(
                                    text = "Todas (10)",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = TeologiaNightBg,
                                labelColor = TeologiaTextPrimary,
                                selectedContainerColor = TeologiaGold,
                                selectedLabelColor = TeologiaNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = TeologiaGold
                            ),
                            modifier = Modifier.testTag("teologia_chip_all")
                        )
                    }

                    items(
                        items = SystematicTheologyCatalog.divisions,
                        key = { it.id },
                        contentType = { "teologia_filter_chip" }
                    ) { div ->
                        val isSelected = selectedDivisionId == div.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectDivision(if (isSelected) null else div.id)
                            },
                            label = {
                                Text(
                                    text = "${div.number}. ${div.title}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = TeologiaNightBg,
                                labelColor = TeologiaTextPrimary,
                                selectedContainerColor = TeologiaGold,
                                selectedLabelColor = TeologiaNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = TeologiaGold
                            ),
                            modifier = Modifier.testTag("teologia_chip_${div.id}")
                        )
                    }
                }
            }
        }

        if (divisions.isEmpty()) {
            item(contentType = "teologia_empty") {
                Surface(
                    color = TeologiaCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, TeologiaGoldDeep.copy(alpha = 0.45f)),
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
                            imageVector = Icons.Rounded.AccountBalance,
                            contentDescription = null,
                            tint = TeologiaGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No se encontraron doctrinas para «$query»",
                            style = MaterialTheme.typography.titleMedium,
                            color = TeologiaTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Intenta con términos como Trinidad, justificación, pacto, gracia o citas como Hebreos 4:12.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TeologiaTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(
                items = divisions,
                key = { it.id },
                contentType = { "teologia_card" }
            ) { division ->
                val forceExpanded = query.isNotBlank() || selectedDivisionId != null
                val isExpanded = forceExpanded || (division.id in expandedIds)

                TheologyDivisionCard(
                    division = division,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedIds = if (division.id in expandedIds) {
                            expandedIds - division.id
                        } else {
                            expandedIds + division.id
                        }
                    },
                    onOpenBibleReference = onOpenBibleReference,
                    onSendToNotes = { onSendToNotes(division) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TheologyDivisionCard(
    division: TheologyDivision,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onSendToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = TeologiaCardBg),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(
            width = if (isExpanded) 1.4.dp else 1.dp,
            color = if (isExpanded) TeologiaGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("teologia_card_${division.id}")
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
                        color = if (isExpanded) TeologiaGold else TeologiaNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, TeologiaGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${division.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isExpanded) TeologiaNightBg else TeologiaGold
                            )
                        }
                    }

                    Column {
                        Text(
                            text = division.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TeologiaGold
                        )
                        Text(
                            text = division.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = TeologiaTextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer ${division.title}" else "Expandir ${division.title}",
                    tint = TeologiaGold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = TeologiaGoldDeep.copy(alpha = 0.25f))

                    // Definición resumida
                    Surface(
                        color = TeologiaNightBg,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = division.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = TeologiaTextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Puntos clave en viñetas
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Puntos clave",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = TeologiaGoldDeep
                        )
                        division.keyPoints.forEach { point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = TeologiaGold
                                )
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TeologiaTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Citas bíblicas interactivas
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Citas bíblicas de apoyo (toca para abrir en Biblia)",
                            style = MaterialTheme.typography.labelMedium,
                            color = TeologiaTextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            division.bibleRefs.forEach { ref ->
                                key(ref) {
                                    CompactGoldPillChip(
                                        label = ref,
                                        leadingIcon = Icons.AutoMirrored.Rounded.MenuBook,
                                        onClick = { onOpenBibleReference(ref) },
                                        containerColor = TeologiaNightBg,
                                        contentColor = TeologiaGold,
                                        borderColor = TeologiaGold.copy(alpha = 0.6f),
                                        modifier = Modifier.testTag("teologia_ref_${division.id}_$ref")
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
                            containerColor = TeologiaGold,
                            contentColor = TeologiaNightBg
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("teologia_send_notes_${division.id}")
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
