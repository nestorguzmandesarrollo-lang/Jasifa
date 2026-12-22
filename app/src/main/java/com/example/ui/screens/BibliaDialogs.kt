package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.BibleBookSpec
import com.example.data.BibleCatalog
import com.example.data.BibleJsonPreview
import com.example.data.Testament

internal val BibliaNightBg = Color(0xFF0A111A)
internal val BibliaCardBg = Color(0xFF131E2C)
internal val BibliaGold = Color(0xFFF3C669)
internal val BibliaGoldDeep = Color(0xFFD4A349)

@Composable
internal fun BookPickerDialog(
    selectedBook: String,
    onSelectBook: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var filterQuery by remember { mutableStateOf("") }
    var selectedTestament by remember { mutableStateOf<Testament?>(null) }

    val filteredBooks = remember(filterQuery, selectedTestament) {
        val normQuery = BibleCatalog.normalizeText(filterQuery)
        BibleCatalog.allBooks.filter { spec ->
            val matchesTestament = selectedTestament == null || spec.testament == selectedTestament
            val matchesQuery = normQuery.isEmpty() ||
                BibleCatalog.normalizeText(spec.name).contains(normQuery) ||
                spec.abbreviations.any { BibleCatalog.normalizeText(it).contains(normQuery) }
            matchesTestament && matchesQuery
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BibliaCardBg,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Los 66 Libros de la Biblia",
                    style = MaterialTheme.typography.titleLarge,
                    color = BibliaGold
                )
                Text(
                    text = "Antiguo Testamento (39) y Nuevo Testamento (27)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = filterQuery,
                    onValueChange = { filterQuery = it },
                    placeholder = { Text("Filtrar libro (ej. Salmos, Romanos…)") },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = BibliaGold
                        )
                    },
                    trailingIcon = {
                        if (filterQuery.isNotEmpty()) {
                            IconButton(onClick = { filterQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Limpiar filtro"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BibliaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                        focusedContainerColor = BibliaNightBg,
                        unfocusedContainerColor = BibliaNightBg
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("book_picker_search")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    TestamentChip(
                        label = "Todos (66)",
                        selected = selectedTestament == null,
                        onClick = { selectedTestament = null },
                        modifier = Modifier.weight(1f)
                    )
                    TestamentChip(
                        label = "A.T. (39)",
                        selected = selectedTestament == Testament.OT,
                        onClick = { selectedTestament = Testament.OT },
                        modifier = Modifier.weight(1f)
                    )
                    TestamentChip(
                        label = "N.T. (27)",
                        selected = selectedTestament == Testament.NT,
                        onClick = { selectedTestament = Testament.NT },
                        modifier = Modifier.weight(1f)
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filteredBooks, key = { it.name }) { spec ->
                        BookPickerRow(
                            spec = spec,
                            isSelected = spec.name == selectedBook,
                            onClick = {
                                onSelectBook(spec.name)
                                onDismiss()
                            }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = BibliaGold)
            }
        }
    )
}

@Composable
private fun TestamentChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                maxLines = 1
            )
        },
        colors = FilterChipDefaults.filterChipColors(
            containerColor = BibliaNightBg,
            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
            selectedContainerColor = BibliaGold,
            selectedLabelColor = BibliaNightBg
        ),
        border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = selected,
            borderColor = MaterialTheme.colorScheme.outlineVariant,
            selectedBorderColor = BibliaGold
        ),
        modifier = modifier
    )
}

@Composable
private fun BookPickerRow(
    spec: BibleBookSpec,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        color = if (isSelected) BibliaGold.copy(alpha = 0.16f) else BibliaNightBg,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = 1.dp,
            color = if (isSelected) BibliaGold else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("book_option_${spec.name}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = spec.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = if (isSelected) BibliaGold else MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = spec.testament.label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = if (isSelected) BibliaGold else BibliaCardBg,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text = "${spec.chapterCount} cap.",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) BibliaNightBg else BibliaGoldDeep,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}

@Composable
internal fun AddBibleVersionDialog(
    onInspectJsonFile: (Uri, (Result<BibleJsonPreview>) -> Unit) -> Unit,
    onDismiss: () -> Unit,
    onConfirm: (code: String, name: String, description: String, rawJson: String?) -> Unit,
    initialCode: String = "",
    initialName: String = ""
) {
    var code by remember(initialCode) { mutableStateOf(initialCode) }
    var name by remember(initialName) { mutableStateOf(initialName) }
    var description by remember { mutableStateOf("") }
    var loadedPreview by remember { mutableStateOf<BibleJsonPreview?>(null) }
    var fileError by remember { mutableStateOf<String?>(null) }
    var isParsingFile by remember { mutableStateOf(false) }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        isParsingFile = true
        fileError = null
        onInspectJsonFile(uri) { result ->
            isParsingFile = false
            result.fold(
                onSuccess = { preview ->
                    loadedPreview = preview
                    fileError = null
                    if (code.isBlank() && preview.suggestedCode.isNotBlank()) {
                        code = preview.suggestedCode.take(20)
                    }
                    if (name.isBlank() && preview.suggestedName.isNotBlank()) {
                        name = preview.suggestedName.take(120)
                    }
                    if (description.isBlank() && preview.suggestedDescription.isNotBlank()) {
                        description = preview.suggestedDescription.take(300)
                    }
                },
                onFailure = { error ->
                    loadedPreview = null
                    fileError = error.message ?: "No se pudo leer el archivo JSON seleccionado."
                }
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = BibliaCardBg,
        title = {
            Text(
                text = stringResource(R.string.biblia_add_version_title),
                style = MaterialTheme.typography.titleLarge,
                color = BibliaGold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = code,
                    onValueChange = { code = it.take(20) },
                    label = { Text(stringResource(R.string.biblia_version_code_label)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BibliaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it.take(120) },
                    label = { Text(stringResource(R.string.biblia_version_name_label)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BibliaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it.take(300) },
                    label = { Text(stringResource(R.string.biblia_version_desc_label)) },
                    maxLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = BibliaGold,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedButton(
                    onClick = {
                        jsonPickerLauncher.launch(arrayOf("application/json"))
                    },
                    border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.7f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BibliaGold),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pick_bible_json_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isParsingFile) {
                            "Leyendo archivo JSON…"
                        } else {
                            "Importar JSON desde dispositivo (.json)"
                        }
                    )
                }

                loadedPreview?.let { preview ->
                    Surface(
                        color = BibliaGold.copy(alpha = 0.14f),
                        shape = MaterialTheme.shapes.small,
                        border = BorderStroke(1.dp, BibliaGold.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircle,
                                contentDescription = null,
                                tint = BibliaGold,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = "JSON listo: ${preview.bookCount} libros · ${preview.verseCount} versículos (se guardará en el dispositivo).",
                                style = MaterialTheme.typography.bodySmall,
                                color = BibliaGold
                            )
                        }
                    }
                }

                fileError?.let { err ->
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(code, name, description, loadedPreview?.rawJson) },
                enabled = code.trim().length >= 2 && name.trim().length >= 2 && !isParsingFile,
                colors = ButtonDefaults.buttonColors(
                    containerColor = BibliaGold,
                    contentColor = BibliaNightBg
                )
            ) {
                Text("Guardar versión")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.common_cancel))
            }
        }
    )
}
