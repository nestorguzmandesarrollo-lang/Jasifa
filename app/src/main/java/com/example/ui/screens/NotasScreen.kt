package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.IosShare
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.StudyNote
import com.example.data.UiState
import com.example.ui.NoteDraft
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.StoneAltar
import com.example.ui.theme.StoneElevated
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun NotasScreen(
    notesState: UiState<List<StudyNote>>,
    draft: NoteDraft,
    selectedNoteId: String?,
    isEditorOpen: Boolean,
    isSaving: Boolean,
    onNewNote: () -> Unit,
    onSaveNote: () -> Unit,
    onEditNote: (StudyNote) -> Unit,
    onSelectNote: (StudyNote) -> Unit,
    onCloseEditor: () -> Unit,
    onTitleChange: (String) -> Unit,
    onVerseRefChange: (String) -> Unit,
    onVersionChange: (String) -> Unit,
    onContentChange: (String) -> Unit,
    onDeleteNote: (String) -> Unit,
    formatSingleNote: () -> String,
    formatAllNotes: () -> String,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showExportDialog by remember { mutableStateOf(false) }
    var pendingExportText by remember { mutableStateOf("") }
    var notePendingDelete by remember { mutableStateOf<StudyNote?>(null) }

    val createDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { stream ->
                    stream.write(pendingExportText.toByteArray(Charsets.UTF_8))
                }
                onShowMessage("Notas exportadas correctamente.")
            } catch (e: Exception) {
                onShowMessage("No se pudo guardar el archivo: ${e.localizedMessage ?: "error"}")
            }
        }
    }

    val notesList = (notesState as? UiState.Success)?.data.orEmpty()
    val selectedNote = notesList.firstOrNull { it.id == selectedNoteId } ?: notesList.firstOrNull()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Barra principal con los 4 botones solicitados: Nuevo, Guardar, Editar, Exportar
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = SlateSanctuary),
                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.4f)),
                shape = MaterialTheme.shapes.large
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EditNote,
                            contentDescription = null,
                            tint = RevelationGold,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = "Notas de Estudio",
                            style = MaterialTheme.typography.titleLarge,
                            color = RadiantCreamGold
                        )
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        // 1. Botón Nuevo
                        FilledTonalButton(
                            onClick = onNewNote,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = DeepBurnishedGold,
                                contentColor = RadiantCreamGold
                            ),
                            modifier = Modifier.testTag("notas_new_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Add,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.notas_btn_new))
                        }

                        // 2. Botón Guardar
                        Button(
                            onClick = onSaveNote,
                            enabled = !isSaving && (isEditorOpen || draft.title.isNotBlank() || draft.content.isNotBlank()),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = RevelationGold,
                                contentColor = ObsidianNight
                            ),
                            modifier = Modifier.testTag("notas_save_button")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = ObsidianNight,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.Save,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.notas_btn_save))
                        }

                        // 3. Botón Editar
                        OutlinedButton(
                            onClick = {
                                if (selectedNote != null) {
                                    onEditNote(selectedNote)
                                } else {
                                    onShowMessage("Selecciona o guarda una nota para editarla.")
                                }
                            },
                            enabled = selectedNote != null,
                            border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.65f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = RevelationGold),
                            modifier = Modifier.testTag("notas_edit_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.notas_btn_edit))
                        }

                        // 4. Botón Exportar
                        OutlinedButton(
                            onClick = { showExportDialog = true },
                            enabled = notesList.isNotEmpty() || draft.content.isNotBlank(),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.secondary
                            ),
                            modifier = Modifier.testTag("notas_export_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.IosShare,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.notas_btn_export))
                        }
                    }
                }
            }
        }

        // Editor de nota
        item {
            AnimatedVisibility(visible = isEditorOpen) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = StoneAltar),
                    border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.45f)),
                    shape = MaterialTheme.shapes.large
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
                            Text(
                                text = if (draft.editingNoteId == null) "Nueva nota" else "Editando nota",
                                style = MaterialTheme.typography.titleMedium,
                                color = RadiantCreamGold
                            )
                            IconButton(onClick = onCloseEditor) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Contraer editor"
                                )
                            }
                        }

                        OutlinedTextField(
                            value = draft.title,
                            onValueChange = { onTitleChange(it.take(160)) },
                            label = { Text(stringResource(R.string.notas_title_hint)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RevelationGold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = SlateSanctuary,
                                unfocusedContainerColor = SlateSanctuary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notas_title_input")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = draft.verseRef,
                                onValueChange = { onVerseRefChange(it.take(100)) },
                                label = { Text(stringResource(R.string.notas_ref_hint)) },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RevelationGold,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedContainerColor = SlateSanctuary,
                                    unfocusedContainerColor = SlateSanctuary
                                ),
                                modifier = Modifier.weight(1.7f)
                            )
                            OutlinedTextField(
                                value = draft.bibleVersion,
                                onValueChange = { onVersionChange(it.take(30)) },
                                label = { Text("Versión") },
                                singleLine = true,
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = RevelationGold,
                                    unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                    focusedContainerColor = SlateSanctuary,
                                    unfocusedContainerColor = SlateSanctuary
                                ),
                                modifier = Modifier.weight(1f)
                            )
                        }

                        OutlinedTextField(
                            value = draft.content,
                            onValueChange = { onContentChange(it.take(20000)) },
                            label = { Text(stringResource(R.string.notas_content_hint)) },
                            minLines = 5,
                            maxLines = 12,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = RevelationGold,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                                focusedContainerColor = SlateSanctuary,
                                unfocusedContainerColor = SlateSanctuary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("notas_content_input")
                        )
                    }
                }
            }
        }

        // Lista de notas guardadas
        when (notesState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(color = RevelationGold)
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = notesState.message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                if (notesState.data.isEmpty()) {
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
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.EditNote,
                                    contentDescription = null,
                                    tint = RevelationGold,
                                    modifier = Modifier.size(36.dp)
                                )
                                Text(
                                    text = stringResource(R.string.notas_empty_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = RadiantCreamGold
                                )
                                Text(
                                    text = stringResource(R.string.notas_empty_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    items(notesState.data, key = { it.id }) { note ->
                        val isSelected = note.id == (selectedNoteId ?: notesState.data.firstOrNull()?.id)
                        SavedNoteCard(
                            note = note,
                            isSelected = isSelected,
                            onSelect = { onSelectNote(note) },
                            onEdit = { onEditNote(note) },
                            onExport = {
                                onSelectNote(note)
                                showExportDialog = true
                            },
                            onDelete = { notePendingDelete = note }
                        )
                    }
                }
            }
        }
    }

    if (showExportDialog) {
        AlertDialog(
            onDismissRequest = { showExportDialog = false },
            containerColor = SlateSanctuary,
            title = {
                Text(
                    text = stringResource(R.string.notas_export_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = RadiantCreamGold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            pendingExportText = formatSingleNote()
                            showExportDialog = false
                            createDocumentLauncher.launch("nota_revelacion.txt")
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RevelationGold,
                            contentColor = ObsidianNight
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.notas_export_file_single))
                    }

                    if (notesList.isNotEmpty()) {
                        FilledTonalButton(
                            onClick = {
                                pendingExportText = formatAllNotes()
                                showExportDialog = false
                                createDocumentLauncher.launch("cuaderno_revelacion.txt")
                            },
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = DeepBurnishedGold,
                                contentColor = RadiantCreamGold
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.notas_export_file_all))
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    OutlinedButton(
                        onClick = {
                            val text = formatSingleNote()
                            showExportDialog = false
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Nota de estudio · Revelación")
                                putExtra(Intent.EXTRA_TEXT, text)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Exportar nota"))
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(stringResource(R.string.notas_export_share_single))
                    }

                    if (notesList.isNotEmpty()) {
                        OutlinedButton(
                            onClick = {
                                val text = formatAllNotes()
                                showExportDialog = false
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Cuaderno de estudio · Revelación")
                                    putExtra(Intent.EXTRA_TEXT, text)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Exportar todas las notas"))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(stringResource(R.string.notas_export_share_all))
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showExportDialog = false }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }

    notePendingDelete?.let { note ->
        AlertDialog(
            onDismissRequest = { notePendingDelete = null },
            containerColor = SlateSanctuary,
            title = { Text("¿Eliminar nota?", color = RadiantCreamGold) },
            text = { Text("Se eliminará «${note.title}» de forma permanente.") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteNote(note.id)
                        notePendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.notas_btn_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { notePendingDelete = null }) {
                    Text(stringResource(R.string.common_cancel))
                }
            }
        )
    }
}

@Composable
private fun SavedNoteCard(
    note: StudyNote,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    val dateLabel = remember(note.updatedAt, note.createdAt) {
        val ts = note.updatedAt ?: note.createdAt
        if (ts != null) {
            SimpleDateFormat("dd MMM yyyy · HH:mm", Locale.getDefault()).format(ts.toDate())
        } else {
            "Reciente"
        }
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) StoneElevated else StoneAltar
        ),
        border = BorderStroke(
            width = if (isSelected) 1.4.dp else 1.dp,
            color = if (isSelected) RevelationGold else MaterialTheme.colorScheme.outlineVariant
        ),
        shape = MaterialTheme.shapes.large,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect)
            .testTag("saved_note_card_${note.id}")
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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = note.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = RadiantCreamGold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (note.verseRef.isNotBlank()) append("${note.verseRef} · ")
                            if (note.bibleVersion.isNotBlank()) append("${note.bibleVersion} · ")
                            append(dateLabel)
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = stringResource(R.string.notas_btn_edit),
                            tint = RevelationGold
                        )
                    }
                    IconButton(onClick = onExport) {
                        Icon(
                            imageVector = Icons.Rounded.IosShare,
                            contentDescription = stringResource(R.string.notas_btn_export),
                            tint = MaterialTheme.colorScheme.secondary
                        )
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = stringResource(R.string.notas_btn_delete),
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            Text(
                text = note.content,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
