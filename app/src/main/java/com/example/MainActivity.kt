package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppTab
import com.example.data.RevelacionRepository
import com.example.ui.AuthScreen
import com.example.ui.RevelacionViewModel
import com.example.ui.authStateFlow
import com.example.ui.screens.BibliaScreen
import com.example.ui.screens.LogosScreen
import com.example.ui.screens.NotasScreen
import com.example.ui.screens.StrongScreen
import com.example.ui.signOut
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.RevelacionTheme
import com.example.ui.theme.SlateSanctuary
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RevelacionTheme {
                AppContent()
            }
        }
    }
}

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val currentUser by auth.authStateFlow().collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val user = currentUser

    if (user == null) {
        AuthScreen(onAuthSuccess = {})
    } else {
        val uid = user.uid
        key(uid) {
            RevelacionAppShell(
                currentUserId = uid,
                userDisplayName = user.displayName ?: user.email ?: "Usuario"
            )
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(AppTab.BIBLIA, R.string.nav_biblia, Icons.Rounded.MenuBook, "nav_biblia"),
    NavDestination(AppTab.STRONG, R.string.nav_strong, Icons.Rounded.Translate, "nav_strong"),
    NavDestination(AppTab.LOGOS, R.string.nav_logos, Icons.Rounded.Language, "nav_logos"),
    NavDestination(AppTab.NOTAS, R.string.nav_notas, Icons.Rounded.EditNote, "nav_notas")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevelacionAppShell(
    currentUserId: String,
    userDisplayName: String
) {
    val viewModel: RevelacionViewModel = viewModel(
        key = currentUserId,
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                RevelacionViewModel(RevelacionRepository(db), currentUserId)
            }
        }
    )

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val snackbarHostState = remember { SnackbarHostState() }
    var showAccountMenu by remember { mutableStateOf(false) }

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val versions by viewModel.allBibleVersions.collectAsStateWithLifecycle()
    val selectedVersionCode by viewModel.selectedVersionCode.collectAsStateWithLifecycle()
    val selectedBook by viewModel.selectedBook.collectAsStateWithLifecycle()
    val selectedChapter by viewModel.selectedChapter.collectAsStateWithLifecycle()
    val bibleSearchQuery by viewModel.bibleSearchQuery.collectAsStateWithLifecycle()
    val filteredVerses by viewModel.filteredVerses.collectAsStateWithLifecycle()

    val strongQuery by viewModel.strongQuery.collectAsStateWithLifecycle()
    val strongLanguage by viewModel.strongLanguage.collectAsStateWithLifecycle()
    val strongEntries by viewModel.filteredStrongEntries.collectAsStateWithLifecycle()

    val notesState by viewModel.notesState.collectAsStateWithLifecycle()
    val noteDraft by viewModel.noteDraft.collectAsStateWithLifecycle()
    val selectedNoteId by viewModel.selectedNoteId.collectAsStateWithLifecycle()
    val isNoteEditorOpen by viewModel.isNoteEditorOpen.collectAsStateWithLifecycle()
    val isSavingNote by viewModel.isSavingNote.collectAsStateWithLifecycle()

    LaunchedEffect(statusMessage) {
        val msg = statusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearStatusMessage()
        }
    }

    BackHandler(enabled = activeTab != AppTab.BIBLIA && activeTab != AppTab.LOGOS) {
        viewModel.selectTab(AppTab.BIBLIA)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(ObsidianNight, SlateSanctuary, ObsidianNight)
                )
            )
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianNight.copy(alpha = 0f),
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SlateSanctuary.copy(alpha = 0.94f),
                        titleContentColor = RadiantCreamGold
                    ),
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.7f)),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.hero_revelacion),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .clip(CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.app_name).uppercase(),
                                style = MaterialTheme.typography.titleLarge,
                                color = RadiantCreamGold
                            )
                        }
                    },
                    actions = {
                        Box {
                            IconButton(onClick = { showAccountMenu = true }) {
                                Icon(
                                    imageVector = Icons.Rounded.AccountCircle,
                                    contentDescription = "Cuenta de usuario",
                                    tint = RevelationGold
                                )
                            }
                            DropdownMenu(
                                expanded = showAccountMenu,
                                onDismissRequest = { showAccountMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = userDisplayName,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = RadiantCreamGold
                                        )
                                    },
                                    onClick = { showAccountMenu = false }
                                )
                                DropdownMenuItem(
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    text = { Text(stringResource(R.string.auth_sign_out)) },
                                    onClick = {
                                        showAccountMenu = false
                                        signOut(credentialManager, scope)
                                    }
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar(
                        containerColor = SlateSanctuary,
                        tonalElevation = 8.dp
                    ) {
                        destinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = RadiantCreamGold,
                                    selectedTextColor = RadiantCreamGold,
                                    indicatorColor = DeepBurnishedGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWideScreen) {
                    NavigationRail(
                        containerColor = SlateSanctuary,
                        windowInsets = WindowInsets(0, 0, 0, 0),
                        modifier = Modifier.fillMaxHeight()
                    ) {
                        destinations.forEach { dest ->
                            val selected = activeTab == dest.tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = dest.icon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = RadiantCreamGold,
                                    selectedTextColor = RadiantCreamGold,
                                    indicatorColor = DeepBurnishedGold,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier.testTag(dest.testTag)
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val contentModifier = if (activeTab == AppTab.LOGOS) {
                        Modifier.fillMaxSize()
                    } else {
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = 840.dp)
                            .fillMaxHeight()
                    }

                    when (activeTab) {
                        AppTab.BIBLIA -> BibliaScreen(
                            versions = versions,
                            selectedVersionCode = selectedVersionCode,
                            selectedBook = selectedBook,
                            selectedChapter = selectedChapter,
                            searchQuery = bibleSearchQuery,
                            verses = filteredVerses,
                            onSelectVersion = viewModel::selectVersion,
                            onSelectBook = viewModel::selectBook,
                            onSelectChapter = viewModel::selectChapter,
                            onSearchQueryChange = viewModel::updateBibleSearch,
                            onAddVersion = viewModel::addCustomBibleVersion,
                            onDeleteCustomVersion = viewModel::deleteCustomBibleVersion,
                            onStudyStrongCode = viewModel::openStrongWithCode,
                            onCreateNoteFromVerse = viewModel::startNoteFromVerse,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.STRONG -> StrongScreen(
                            query = strongQuery,
                            selectedLanguage = strongLanguage,
                            entries = strongEntries,
                            onQueryChange = viewModel::updateStrongQuery,
                            onLanguageChange = viewModel::selectStrongLanguage,
                            onSaveEntryToNote = viewModel::startNoteFromStrong,
                            modifier = contentModifier
                        )

                        AppTab.LOGOS -> LogosScreen(modifier = contentModifier)

                        AppTab.NOTAS -> NotasScreen(
                            notesState = notesState,
                            draft = noteDraft,
                            selectedNoteId = selectedNoteId,
                            isEditorOpen = isNoteEditorOpen,
                            isSaving = isSavingNote,
                            onNewNote = viewModel::startNewNote,
                            onSaveNote = viewModel::saveCurrentNote,
                            onEditNote = viewModel::startEditingNote,
                            onSelectNote = viewModel::selectNoteForPreview,
                            onCloseEditor = viewModel::closeNoteEditor,
                            onTitleChange = viewModel::updateDraftTitle,
                            onVerseRefChange = viewModel::updateDraftVerseRef,
                            onVersionChange = viewModel::updateDraftBibleVersion,
                            onContentChange = viewModel::updateDraftContent,
                            onDeleteNote = viewModel::deleteNote,
                            formatSingleNote = viewModel::formatSingleNoteForExport,
                            formatAllNotes = viewModel::formatAllNotesForExport,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )
                    }
                }
            }
        }
    }
}
