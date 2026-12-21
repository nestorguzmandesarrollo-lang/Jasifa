package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleCatalog
import com.example.data.BibleVerse
import com.example.data.BibleVersionOption
import com.example.ui.components.HeroArtworkBanner
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.StoneAltar
import com.example.ui.theme.StoneElevated

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun BibliaScreen(
    versions: List<BibleVersionOption>,
    selectedVersionCode: String,
    selectedBook: String,
    selectedChapter: Int,
    searchQuery: String,
    verses: List<BibleVerse>,
    onSelectVersion: (String) -> Unit,
    onSelectBook: (String) -> Unit,
    onSelectChapter: (Int) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddVersion: (code: String, name: String, description: String) -> Unit,
    onDeleteCustomVersion: (customId: String, code: String) -> Unit,
    onStudyStrongCode: (String) -> Unit,
    onCreateNoteFromVerse: (BibleVerse, String) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var showAddVersionDialog by remember { mutableStateOf(false) }
    val clipboard = LocalClipboardManager.current
    val activeVersionOption = versions.firstOrNull { it.code == selectedVersionCode } ?: versions.first()
    val copiedMsg = stringResource(R.string.biblia_copied_msg)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            HeroArtworkBanner()
        }

        // Versiones de la Biblia + Botón Agregar versión
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSanctuary),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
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
                            Icon(
                                imageVector = Icons.Rounded.MenuBook,
                                contentDescription = null,
                                tint = RevelationGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Versiones de la Biblia",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantCreamGold
                            )
                        }

                        OutlinedButton(
                            onClick = { showAddVersionDialog = true },
                            border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RevelationGold),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("add_bible_version_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.biblia_add_version),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(versions, key = { it.code + it.customId }) { version ->
                            val isSelected = version.code == selectedVersionCode
                            FilterChip(
                                selected = isSelected,
                                onClick = { onSelectVersion(version.code) },
                                label = {
                                    Text(
                                        text = version.code,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                trailingIcon = if (version.isCustom) {
                                    {
                                        IconButton(
                                            onClick = { onDeleteCustomVersion(version.customId, version.code) }
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = "Eliminar versión ${version.code}",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                } else null,
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = StoneAltar,
                                    labelColor = MaterialTheme.colorScheme.onSurface,
                                    selectedContainerColor = DeepBurnishedGold,
                                    selectedLabelColor = RadiantCreamGold
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = isSelected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = RevelationGold
                                ),
                                modifier = Modifier.testTag("version_chip_${version.code}")
                            )
                        }
                    }

                    Surface(
                        color = StoneAltar,
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = "${activeVersionOption.name} (${activeVersionOption.code})",
                                style = MaterialTheme.typography.labelLarge,
                                color = RevelationGold
                            )
                            Text(
                                text = activeVersionOption.description,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Búsqueda y selector de libros/capítulos
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text(stringResource(R.string.biblia_search_hint)) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = RevelationGold
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar búsqueda"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = MaterialTheme.shapes.medium,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = RevelationGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = SlateSanctuary,
                        unfocusedContainerColor = SlateSanctuary
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("biblia_search_input")
                )

                if (searchQuery.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BibleCatalog.books.forEach { book ->
                            val selected = book == selectedBook
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectBook(book) },
                                label = { Text(book) },
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = SlateSanctuary,
                                    selectedContainerColor = RevelationGold,
                                    selectedLabelColor = ObsidianNight
                                )
                            )
                        }
                    }

                    val chapters = BibleCatalog.chaptersForBook(selectedBook)
                    if (chapters.size > 1) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Capítulos:",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            chapters.forEach { ch ->
                                FilterChip(
                                    selected = ch == selectedChapter,
                                    onClick = { onSelectChapter(ch) },
                                    label = { Text("$ch") }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Lista de versículos
        if (verses.isEmpty()) {
            item {
                Surface(
                    color = SlateSanctuary,
                    shape = MaterialTheme.shapes.large,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoStories,
                            contentDescription = null,
                            tint = RevelationGold,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Sin resultados para «$searchQuery»",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        } else {
            items(verses, key = { "${it.book}_${it.chapter}_${it.verse}" }) { verse ->
                val text = verse.textForVersion(selectedVersionCode)
                Card(
                    colors = CardDefaults.cardColors(containerColor = StoneAltar),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    shape = MaterialTheme.shapes.large,
                    modifier = Modifier.fillMaxWidth()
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
                                color = DeepBurnishedGold,
                                shape = MaterialTheme.shapes.small,
                                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = "${verse.reference} · $selectedVersionCode",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = RadiantCreamGold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }

                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = {
                                        clipboard.setText(
                                            AnnotatedString("«$text» — ${verse.reference} ($selectedVersionCode)")
                                        )
                                        onShowMessage(copiedMsg)
                                    }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.ContentCopy,
                                        contentDescription = stringResource(R.string.biblia_action_copy),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onCreateNoteFromVerse(verse, selectedVersionCode) }
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.EditNote,
                                        contentDescription = stringResource(R.string.biblia_action_note),
                                        tint = RevelationGold,
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }

                        Text(
                            text = text,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )

                        if (verse.strongCodes.isNotEmpty()) {
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                verse.strongCodes.forEach { code ->
                                    AssistChip(
                                        onClick = { onStudyStrongCode(code) },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Rounded.Translate,
                                                contentDescription = null,
                                                modifier = Modifier.size(14.dp),
                                                tint = RevelationGold
                                            )
                                        },
                                        label = { Text(code) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = StoneElevated,
                                            labelColor = RadiantCreamGold
                                        ),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddVersionDialog) {
        AddBibleVersionDialog(
            onDismiss = { showAddVersionDialog = false },
            onConfirm = { code, name, desc ->
                onAddVersion(code, name, desc)
                showAddVersionDialog = false
            }
        )
    }
}

@Composable
private fun AddBibleVersionDialog(
    onDismiss: () -> Unit,
    onConfirm: (code: String, name: String, description: String) -> Unit
) {
    var code by remember { mutableStateOf("") }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SlateSanctuary,
        title = {
            Text(
                text = stringResource(R.string.biblia_add_version_title),
                style = MaterialTheme.typography.titleLarge,
                color = RadiantCreamGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.take(20) },
                    label = { Text(stringResource(R.string.biblia_version_code_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(120) },
                    label = { Text(stringResource(R.string.biblia_version_name_label)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text(stringResource(R.string.biblia_version_desc_label)) },
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(code, name, description) },
                enabled = code.trim().length >= 2 && name.trim().length >= 2,
                colors = ButtonDefaults.buttonColors(
                    containerColor = RevelationGold,
                    contentColor = ObsidianNight
                )
            ) {
                Text("Agregar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
