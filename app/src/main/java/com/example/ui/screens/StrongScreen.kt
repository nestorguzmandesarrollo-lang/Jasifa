package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkAdd
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.StrongEntry
import com.example.data.StrongLanguage
import com.example.ui.components.CompactGoldPillChip
import com.example.ui.theme.AmberContainer
import com.example.ui.theme.CelestialMistDark
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.StoneAltar
import com.example.ui.theme.StoneElevated

private val quickStrongCodes = listOf(
    "G3056" to "G3056 · Logos",
    "G3162" to "G3162 · Machaira",
    "H1697" to "H1697 · Dabar",
    "H7307" to "H7307 · Ruaj",
    "H7225" to "H7225 · Bereshit",
    "G26" to "G26 · Ágape",
    "H2617" to "H2617 · Jesed"
)

@Composable
fun StrongScreen(
    query: String,
    selectedLanguage: StrongLanguage?,
    entries: List<StrongEntry>,
    onQueryChange: (String) -> Unit,
    onLanguageChange: (StrongLanguage?) -> Unit,
    onSaveEntryToNote: (StrongEntry) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(contentType = "strong_header") {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSanctuary),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.35f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = RevelationGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Column {
                            Text(
                                text = "Diccionario Strong",
                                style = MaterialTheme.typography.titleLarge,
                                color = RadiantCreamGold
                            )
                            Text(
                                text = "Raíces hebreas (H) y griegas (G) · búsqueda por código o significado",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    OutlinedTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        placeholder = { Text(stringResource(R.string.strong_search_hint)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null,
                                tint = RevelationGold
                            )
                        },
                        trailingIcon = {
                            if (query.isNotEmpty()) {
                                IconButton(onClick = { onQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = "Limpiar búsqueda Strong"
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = RevelationGold,
                            unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                            focusedContainerColor = StoneAltar,
                            unfocusedContainerColor = StoneAltar
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("strong_search_input")
                    )

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FilterChip(
                            selected = selectedLanguage == null,
                            onClick = { onLanguageChange(null) },
                            label = { Text(stringResource(R.string.strong_filter_all)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = RevelationGold,
                                selectedLabelColor = ObsidianNight
                            )
                        )
                        FilterChip(
                            selected = selectedLanguage == StrongLanguage.HEBREW,
                            onClick = { onLanguageChange(StrongLanguage.HEBREW) },
                            label = { Text(stringResource(R.string.strong_filter_hebrew)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = AmberContainer,
                                selectedLabelColor = RadiantCreamGold
                            )
                        )
                        FilterChip(
                            selected = selectedLanguage == StrongLanguage.GREEK,
                            onClick = { onLanguageChange(StrongLanguage.GREEK) },
                            label = { Text(stringResource(R.string.strong_filter_greek)) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = CelestialMistDark,
                                selectedLabelColor = RadiantCreamGold
                            )
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        quickStrongCodes.forEach { (code, label) ->
                            key(code) {
                                CompactGoldPillChip(
                                    label = label,
                                    onClick = {
                                        onLanguageChange(null)
                                        onQueryChange(code)
                                    },
                                    containerColor = StoneAltar,
                                    contentColor = MaterialTheme.colorScheme.onSurface,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        if (entries.isEmpty()) {
            item(contentType = "strong_empty") {
                Surface(
                    color = SlateSanctuary,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.strong_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(24.dp)
                    )
                }
            }
        } else {
            items(
                items = entries,
                key = { it.code },
                contentType = { "strong_card" }
            ) { entry ->
                StrongEntryCard(
                    entry = entry,
                    onSaveToNote = { onSaveEntryToNote(entry) }
                )
            }
        }
    }
}

@Composable
private fun StrongEntryCard(
    entry: StrongEntry,
    onSaveToNote: () -> Unit
) {
    val badgeBg = if (entry.language == StrongLanguage.HEBREW) AmberContainer else CelestialMistDark
    Card(
        colors = CardDefaults.cardColors(containerColor = StoneAltar),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("strong_card_${entry.code}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = DeepBurnishedGold,
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = entry.code,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = RadiantCreamGold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = badgeBg,
                        shape = MaterialTheme.shapes.small
                    ) {
                        Text(
                            text = entry.language.label,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Text(
                    text = entry.originalWord,
                    style = MaterialTheme.typography.headlineSmall,
                    color = RadiantCreamGold,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Transliteración: ${entry.transliteration}",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.secondary
                )
                Text(
                    text = "• [${entry.pronunciation}]",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = entry.definition,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Surface(
                color = StoneElevated,
                shape = MaterialTheme.shapes.small,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "Raíz etimológica",
                        style = MaterialTheme.typography.labelMedium,
                        color = RevelationGold
                    )
                    Text(
                        text = entry.rootInfo,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "Uso bíblico (${entry.keyVerseRef})",
                        style = MaterialTheme.typography.labelMedium,
                        color = RevelationGold
                    )
                    Text(
                        text = entry.usageExample,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                OutlinedButton(
                    onClick = onSaveToNote,
                    border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.6f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = RevelationGold)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.BookmarkAdd,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.strong_save_note))
                }
            }
        }
    }
}
