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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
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
import com.example.data.HexegesisCatalog
import com.example.data.HexegesisStep

private val HexNightBg = Color(0xFF0A111A)
private val HexCardBg = Color(0xFF131E2C)
private val HexGold = Color(0xFFF3C669)
private val HexGoldDeep = Color(0xFFD4A349)
private val HexTextPrimary = Color(0xFFF5F2EB)
private val HexTextSecondary = Color(0xFFA0AEC0)

@Composable
fun HexegesisScreen(
    query: String,
    selectedStepId: String?,
    steps: List<HexegesisStep>,
    onQueryChange: (String) -> Unit,
    onSelectStep: (String?) -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onOpenStrong: (String) -> Unit,
    onSaveToNotes: (HexegesisStep) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedIds by remember { mutableStateOf(setOf("delimitacion")) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Encabezado y tarjeta introductoria
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = HexCardBg),
                border = BorderStroke(1.dp, HexGold.copy(alpha = 0.45f)),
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
                            color = HexNightBg,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, HexGold.copy(alpha = 0.55f)),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.FindInPage,
                                    contentDescription = null,
                                    tint = HexGold,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = "Hexegesis",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = HexGold,
                                modifier = Modifier.testTag("hexegesis_header_title")
                            )
                            Text(
                                text = "Del griego exēgēsis: «sacar hacia afuera» (exégesis)",
                                style = MaterialTheme.typography.labelMedium,
                                color = HexGoldDeep
                            )
                        }
                    }

                    Text(
                        text = "Es el proceso práctico de extraer el significado original de un pasaje bíblico a partir del propio texto, en contraste con la eiségesis («meter hacia adentro» ideas previas del lector).",
                        style = MaterialTheme.typography.bodyMedium,
                        color = HexTextPrimary
                    )
                }
            }
        }

        // Buscador en tiempo real + chips de los 7 pasos
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    placeholder = {
                        Text(
                            text = "Buscar paso, herramienta o cita (ej. léxico, sintaxis, Esdras 7:10)…",
                            color = HexTextSecondary
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = HexGold
                        )
                    },
                    trailingIcon = {
                        if (query.isNotEmpty()) {
                            IconButton(onClick = { onQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda",
                                    tint = HexTextSecondary
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = HexGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = HexCardBg,
                        unfocusedContainerColor = HexCardBg,
                        focusedTextColor = HexTextPrimary,
                        unfocusedTextColor = HexTextPrimary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hexegesis_search_input")
                )

                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item {
                        val selectedAll = selectedStepId == null
                        FilterChip(
                            selected = selectedAll,
                            onClick = { onSelectStep(null) },
                            label = {
                                Text(
                                    text = "Todos (7)",
                                    fontWeight = if (selectedAll) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HexNightBg,
                                labelColor = HexTextPrimary,
                                selectedContainerColor = HexGold,
                                selectedLabelColor = HexNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = selectedAll,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = HexGold
                            ),
                            modifier = Modifier.testTag("hexegesis_chip_all")
                        )
                    }

                    items(HexegesisCatalog.steps, key = { it.id }) { step ->
                        val isSelected = selectedStepId == step.id
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                onSelectStep(if (isSelected) null else step.id)
                            },
                            label = {
                                Text(
                                    text = "${step.number}. ${step.shortChipLabel}",
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = HexNightBg,
                                labelColor = HexTextPrimary,
                                selectedContainerColor = HexGold,
                                selectedLabelColor = HexNightBg
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                borderColor = MaterialTheme.colorScheme.outlineVariant,
                                selectedBorderColor = HexGold
                            ),
                            modifier = Modifier.testTag("hexegesis_chip_${step.id}")
                        )
                    }
                }
            }
        }

        if (steps.isEmpty()) {
            item {
                Surface(
                    color = HexCardBg,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, HexGoldDeep.copy(alpha = 0.45f)),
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
                            imageVector = Icons.Rounded.FindInPage,
                            contentDescription = null,
                            tint = HexGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Text(
                            text = "No se encontraron pasos exegéticos para «$query»",
                            style = MaterialTheme.typography.titleMedium,
                            color = HexTextPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "Prueba con términos como léxico, sintaxis, contexto o citas como Hebreos 4:12 y Esdras 7:10.",
                            style = MaterialTheme.typography.bodySmall,
                            color = HexTextSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(steps, key = { it.id }) { step ->
                val forceExpanded = query.isNotBlank() || selectedStepId != null
                val isExpanded = forceExpanded || (step.id in expandedIds)

                HexegesisStepCard(
                    step = step,
                    isExpanded = isExpanded,
                    onToggleExpand = {
                        expandedIds = if (step.id in expandedIds) {
                            expandedIds - step.id
                        } else {
                            expandedIds + step.id
                        }
                    },
                    onOpenBibleReference = onOpenBibleReference,
                    onOpenStrong = onOpenStrong,
                    onSaveToNotes = { onSaveToNotes(step) }
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HexegesisStepCard(
    step: HexegesisStep,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onOpenBibleReference: (String) -> Unit,
    onOpenStrong: (String) -> Unit,
    onSaveToNotes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = HexCardBg),
        border = BorderStroke(
            width = if (isExpanded) 1.4.dp else 1.dp,
            color = if (isExpanded) HexGold.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("hexegesis_card_${step.id}")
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
                        color = if (isExpanded) HexGold else HexNightBg,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, HexGold.copy(alpha = 0.7f)),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "${step.number}",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (isExpanded) HexNightBg else HexGold
                            )
                        }
                    }

                    Column {
                        Text(
                            text = step.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = HexGold
                        )
                        Text(
                            text = step.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = HexTextSecondary
                        )
                    }
                }

                Icon(
                    imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Contraer ${step.title}" else "Expandir ${step.title}",
                    tint = HexGold
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider(color = HexGoldDeep.copy(alpha = 0.25f))

                    // Resumen claro
                    Surface(
                        color = HexNightBg,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = step.summary,
                            style = MaterialTheme.typography.bodyMedium,
                            color = HexTextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Viñetas breves
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Cómo aplicarlo al texto",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = HexGoldDeep
                        )
                        step.keyPoints.forEach { point ->
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Text(
                                    text = "•",
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = HexGold
                                )
                                Text(
                                    text = point,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = HexTextPrimary,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    // Enlace directo a Strong si aplica (Análisis léxico y semántico)
                    val strongCode = step.strongLinkCode
                    val strongLabel = step.strongLinkLabel
                    if (!strongCode.isNullOrBlank() && !strongLabel.isNullOrBlank()) {
                        OutlinedButton(
                            onClick = { onOpenStrong(strongCode) },
                            border = BorderStroke(1.dp, HexGoldDeep.copy(alpha = 0.75f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = HexNightBg,
                                contentColor = HexGold
                            ),
                            modifier = Modifier.testTag("hexegesis_open_strong_${step.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Translate,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(strongLabel)
                        }
                    }

                    // Citas bíblicas interactivas
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Citas bíblicas de apoyo (toca para abrir en Biblia)",
                            style = MaterialTheme.typography.labelMedium,
                            color = HexTextSecondary
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            step.bibleRefs.forEach { ref ->
                                AssistChip(
                                    onClick = { onOpenBibleReference(ref) },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.MenuBook,
                                            contentDescription = null,
                                            tint = HexGold,
                                            modifier = Modifier.size(15.dp)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = ref,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = HexGold
                                        )
                                    },
                                    colors = AssistChipDefaults.assistChipColors(
                                        containerColor = HexNightBg,
                                        labelColor = HexGold
                                    ),
                                    border = BorderStroke(1.dp, HexGold.copy(alpha = 0.6f)),
                                    modifier = Modifier.testTag("hexegesis_ref_${step.id}_$ref")
                                )
                            }
                        }
                    }

                    // Botón Guardar en Notas (estilo dorado de tarjetas Strong)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        OutlinedButton(
                            onClick = onSaveToNotes,
                            border = BorderStroke(1.dp, HexGold.copy(alpha = 0.6f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = HexGold),
                            modifier = Modifier.testTag("hexegesis_save_notes_${step.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.BookmarkAdd,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Guardar en Notas")
                        }
                    }
                }
            }
        }
    }
}
