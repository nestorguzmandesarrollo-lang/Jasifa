package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.CompareArrows
import androidx.compose.material.icons.automirrored.rounded.ManageSearch
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountTree
import androidx.compose.material.icons.rounded.AutoStories
import androidx.compose.material.icons.rounded.ContentPasteSearch
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FindInPage
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Pin
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Widgets
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.AppTab
import com.example.data.BibleDictionaryRepository
import com.example.data.BibleJsonRepository
import com.example.data.CrossReferencesRepository
import com.example.data.RevelacionRepository
import com.example.ui.RevelacionViewModel
import com.example.ui.components.GlobalFontSizeBar
import com.example.ui.screens.BibliaScreen
import com.example.ui.screens.ComentariosBiblicosScreen
import com.example.ui.screens.CompararVersiculoScreen
import com.example.ui.screens.ConcordanciaScreen
import com.example.ui.screens.DiccionarioBiblicoScreen
import com.example.ui.screens.ExtraerScreen
import com.example.ui.screens.HermeneuticaScreen
import com.example.ui.screens.HexegesisScreen
import com.example.ui.screens.LogosScreen
import com.example.ui.screens.NotasScreen
import com.example.ui.screens.NumerologiaBiblicaScreen
import com.example.ui.screens.ParalelosScreen
import com.example.ui.screens.ReferenciasArmoniasScreen
import com.example.ui.screens.StrongScreen
import com.example.ui.screens.TeologiaScreen
import com.example.ui.screens.TiposAntitiposScreen
import com.example.ui.screens.UsosCostumbresScreen
import com.example.ui.theme.DeepBurnishedGold
import com.example.ui.theme.ObsidianNight
import com.example.ui.theme.RadiantCreamGold
import com.example.ui.theme.RevelationGold
import com.example.ui.theme.RevelacionTheme
import com.example.ui.theme.SlateSanctuary
import com.example.ui.theme.scaledTypography
import com.google.firebase.firestore.FirebaseFirestore

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RevelacionTheme {
                RevelacionAppShell()
            }
        }
    }
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val contentDescRes: Int,
    val icon: ImageVector,
    val testTag: String
)

private val destinations = listOf(
    NavDestination(AppTab.BIBLIA, R.string.nav_biblia, R.string.nav_biblia, Icons.AutoMirrored.Rounded.MenuBook, "nav_biblia"),
    NavDestination(AppTab.STRONG, R.string.nav_strong, R.string.nav_strong, Icons.Rounded.Translate, "nav_strong"),
    NavDestination(AppTab.LOGOS, R.string.nav_logos, R.string.nav_logos, Icons.Rounded.Language, "nav_logos"),
    NavDestination(AppTab.TEOLOGIA, R.string.nav_teologia_short, R.string.nav_teologia, Icons.Rounded.AccountBalance, "nav_teologia"),
    NavDestination(AppTab.HERMENEUTICA, R.string.nav_hermeneutica, R.string.nav_hermeneutica, Icons.AutoMirrored.Rounded.ManageSearch, "nav_hermeneutica"),
    NavDestination(AppTab.COMENTARIOS_BIBLICOS, R.string.nav_comentarios_biblicos_short, R.string.nav_comentarios_biblicos, Icons.Rounded.Forum, "nav_comentarios_biblicos"),
    NavDestination(AppTab.TIPOS_ANTITIPOS, R.string.nav_tipos_antitipos_short, R.string.nav_tipos_antitipos, Icons.Rounded.Layers, "nav_tipos_antitipos"),
    NavDestination(AppTab.NUMEROLOGIA_BIBLICA, R.string.nav_numerologia_biblica_short, R.string.nav_numerologia_biblica, Icons.Rounded.Pin, "nav_numerologia_biblica"),
    NavDestination(AppTab.HEXEGESIS, R.string.nav_hexegesis, R.string.nav_hexegesis, Icons.Rounded.FindInPage, "nav_hexegesis"),
    NavDestination(AppTab.DICCIONARIO, R.string.nav_diccionario, R.string.nav_diccionario, Icons.Rounded.AutoStories, "nav_diccionario"),
    NavDestination(AppTab.COMPARAR_VERSICULO, R.string.nav_comparar_versiculo, R.string.nav_comparar_versiculo, Icons.AutoMirrored.Rounded.CompareArrows, "nav_comparar_versiculo"),
    NavDestination(AppTab.USOS_COSTUMBRES, R.string.nav_usos_costumbres_short, R.string.nav_usos_costumbres, Icons.Rounded.Public, "nav_usos_costumbres"),
    NavDestination(AppTab.REFERENCIAS_ARMONIAS, R.string.nav_referencias_armonias, R.string.nav_referencias_armonias, Icons.Rounded.AccountTree, "nav_referencias_armonias"),
    NavDestination(AppTab.NOTAS, R.string.nav_notas, R.string.nav_notas, Icons.Rounded.EditNote, "nav_notas")
)

private val moduleMenuDestinations = listOf(
    NavDestination(AppTab.EXTRAER, R.string.nav_extraer, R.string.nav_extraer, Icons.Rounded.ContentPasteSearch, "menu_extraer"),
    NavDestination(AppTab.PARALELOS, R.string.nav_paralelos, R.string.nav_paralelos, Icons.AutoMirrored.Rounded.CompareArrows, "menu_paralelos"),
    NavDestination(AppTab.CONCORDANCIA, R.string.nav_concordancia, R.string.nav_concordancia, Icons.AutoMirrored.Rounded.ManageSearch, "menu_concordancia"),
    NavDestination(AppTab.COMENTARIOS_BIBLICOS, R.string.nav_comentarios_biblicos, R.string.nav_comentarios_biblicos, Icons.Rounded.Forum, "menu_comentarios"),
    NavDestination(AppTab.TIPOS_ANTITIPOS, R.string.nav_tipos_antitipos_short, R.string.nav_tipos_antitipos, Icons.Rounded.Layers, "menu_tipos"),
    NavDestination(AppTab.NUMEROLOGIA_BIBLICA, R.string.nav_numerologia_biblica, R.string.nav_numerologia_biblica, Icons.Rounded.Pin, "menu_numerologia"),
    NavDestination(AppTab.USOS_COSTUMBRES, R.string.nav_usos_costumbres, R.string.nav_usos_costumbres, Icons.Rounded.Public, "menu_costumbres"),
    NavDestination(AppTab.COMPARAR_VERSICULO, R.string.nav_comparar_versiculo, R.string.nav_comparar_versiculo, Icons.AutoMirrored.Rounded.CompareArrows, "menu_comparar"),
    NavDestination(AppTab.REFERENCIAS_ARMONIAS, R.string.nav_referencias_armonias, R.string.nav_referencias_armonias, Icons.Rounded.AccountTree, "menu_referencias"),
    NavDestination(AppTab.DICCIONARIO, R.string.nav_diccionario, R.string.nav_diccionario, Icons.Rounded.AutoStories, "menu_diccionario"),
    NavDestination(AppTab.HEXEGESIS, R.string.nav_hexegesis, R.string.nav_hexegesis, Icons.Rounded.FindInPage, "menu_hexegesis"),
    NavDestination(AppTab.NOTAS, R.string.nav_notas, R.string.nav_notas, Icons.Rounded.EditNote, "menu_notas")
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RevelacionAppShell() {
    val viewModel: RevelacionViewModel = viewModel(
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val savedStateHandle = createSavedStateHandle()
                if (app is JasifaApplication) {
                    RevelacionViewModel(
                        repository = app.revelacionRepository,
                        bibleJsonRepository = app.bibleJsonRepository,
                        dictionaryRepository = app.dictionaryRepository,
                        crossReferencesRepository = app.crossReferencesRepository,
                        comparisonRepository = app.bibleComparisonRepository,
                        savedStateHandle = savedStateHandle
                    )
                } else {
                    val databaseId = app.getString(R.string.firestore_database_id)
                    val db = FirebaseFirestore.getInstance(databaseId)
                    RevelacionViewModel(
                        repository = RevelacionRepository(db),
                        bibleJsonRepository = BibleJsonRepository(app.applicationContext),
                        dictionaryRepository = BibleDictionaryRepository(app.applicationContext),
                        crossReferencesRepository = CrossReferencesRepository(app.applicationContext),
                        savedStateHandle = savedStateHandle
                    )
                }
            }
        }
    )

    val snackbarHostState = remember { SnackbarHostState() }

    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val statusMessage by viewModel.statusMessage.collectAsStateWithLifecycle()

    val versions by viewModel.allBibleVersions.collectAsStateWithLifecycle()
    val selectedVersionCode by viewModel.selectedVersionCode.collectAsStateWithLifecycle()
    val displayedVersionCode by viewModel.displayedVersionCode.collectAsStateWithLifecycle()
    val isUsingFallbackTranslation by viewModel.isUsingFallbackTranslation.collectAsStateWithLifecycle()
    val selectedBook by viewModel.selectedBook.collectAsStateWithLifecycle()
    val selectedChapter by viewModel.selectedChapter.collectAsStateWithLifecycle()
    val selectedVerseNumber by viewModel.selectedVerseNumber.collectAsStateWithLifecycle()
    val loadedChaptersForBook by viewModel.loadedChaptersForSelectedBook.collectAsStateWithLifecycle()
    val bibleSearchQuery by viewModel.bibleSearchQuery.collectAsStateWithLifecycle()
    val matchedReference by viewModel.matchedReference.collectAsStateWithLifecycle()
    val bibleReferenceSuggestions by viewModel.bibleReferenceSuggestions.collectAsStateWithLifecycle()
    val isWordSearchActive by viewModel.isWordSearchActive.collectAsStateWithLifecycle()
    val isBibleLoading by viewModel.isBibleLoading.collectAsStateWithLifecycle()
    val bibleDownloadState by viewModel.bibleDownloadState.collectAsStateWithLifecycle()
    val filteredVerses by viewModel.filteredVerses.collectAsStateWithLifecycle()
    val bibleVerseFontSizeSp by viewModel.bibleVerseFontSizeSp.collectAsStateWithLifecycle()

    val strongQuery by viewModel.strongQuery.collectAsStateWithLifecycle()
    val strongLanguage by viewModel.strongLanguage.collectAsStateWithLifecycle()
    val strongEntries by viewModel.filteredStrongEntries.collectAsStateWithLifecycle()

    val theologyQuery by viewModel.theologyQuery.collectAsStateWithLifecycle()
    val selectedTheologyDivisionId by viewModel.selectedTheologyDivisionId.collectAsStateWithLifecycle()
    val theologyDivisions by viewModel.filteredTheologyDivisions.collectAsStateWithLifecycle()

    val hermeneuticsQuery by viewModel.hermeneuticsQuery.collectAsStateWithLifecycle()
    val selectedHermeneuticsSectionId by viewModel.selectedHermeneuticsSectionId.collectAsStateWithLifecycle()
    val hermeneuticsSections by viewModel.filteredHermeneuticsSections.collectAsStateWithLifecycle()

    val hexegesisQuery by viewModel.hexegesisQuery.collectAsStateWithLifecycle()
    val selectedHexegesisStepId by viewModel.selectedHexegesisStepId.collectAsStateWithLifecycle()
    val hexegesisSteps by viewModel.filteredHexegesisSteps.collectAsStateWithLifecycle()

    val dictionaryQuery by viewModel.dictionaryQuery.collectAsStateWithLifecycle()
    val selectedDictionaryCategory by viewModel.selectedDictionaryCategory.collectAsStateWithLifecycle()
    val selectedDictionaryLetter by viewModel.selectedDictionaryLetter.collectAsStateWithLifecycle()
    val availableDictionaryLetters by viewModel.availableDictionaryLetters.collectAsStateWithLifecycle()
    val dictionaryEntries by viewModel.filteredDictionaryEntries.collectAsStateWithLifecycle()

    val compareReferenceQuery by viewModel.compareReferenceQuery.collectAsStateWithLifecycle()
    val compareReferenceSuggestions by viewModel.compareReferenceSuggestions.collectAsStateWithLifecycle()
    val compareBook by viewModel.compareBook.collectAsStateWithLifecycle()
    val compareChapter by viewModel.compareChapter.collectAsStateWithLifecycle()
    val compareVerse by viewModel.compareVerse.collectAsStateWithLifecycle()
    val compareMaxVerse by viewModel.compareMaxVerseInChapter.collectAsStateWithLifecycle()
    val canGoPreviousCompareVerse by viewModel.canGoPreviousCompareVerse.collectAsStateWithLifecycle()
    val canGoNextCompareVerse by viewModel.canGoNextCompareVerse.collectAsStateWithLifecycle()
    val compareAvailableVersions by viewModel.compareAvailableVersions.collectAsStateWithLifecycle()
    val selectedCompareVersions by viewModel.selectedCompareVersionCodes.collectAsStateWithLifecycle()
    val compareLoadedVerseCounts by viewModel.compareLoadedVerseCounts.collectAsStateWithLifecycle()
    val compareViewMode by viewModel.compareViewMode.collectAsStateWithLifecycle()
    val highlightCompareDifferences by viewModel.highlightCompareDifferences.collectAsStateWithLifecycle()
    val comparedTranslations by viewModel.comparedTranslations.collectAsStateWithLifecycle()
    val compareStrongCodes by viewModel.compareStrongCodes.collectAsStateWithLifecycle()

    val crossRefQuery by viewModel.crossRefQuery.collectAsStateWithLifecycle()
    val selectedCrossRefCategory by viewModel.selectedCrossRefCategory.collectAsStateWithLifecycle()
    val crossRefEntries by viewModel.filteredCrossRefEntries.collectAsStateWithLifecycle()
    val activeBiblePreviewState by viewModel.activeBiblePreviewState.collectAsStateWithLifecycle()

    val typologyQuery by viewModel.typologyQuery.collectAsStateWithLifecycle()
    val selectedTypologyCategory by viewModel.selectedTypologyCategory.collectAsStateWithLifecycle()
    val typologyEntries by viewModel.filteredTypologyEntries.collectAsStateWithLifecycle()

    val numerologyQuery by viewModel.numerologyQuery.collectAsStateWithLifecycle()
    val numerologyEntries by viewModel.filteredNumerologyEntries.collectAsStateWithLifecycle()

    val commentaryQuery by viewModel.commentaryQuery.collectAsStateWithLifecycle()
    val commentaryKeywordChips by viewModel.commentaryKeywordChips.collectAsStateWithLifecycle()
    val commentarySuggestions by viewModel.commentarySuggestions.collectAsStateWithLifecycle()
    val commentaryEntries by viewModel.filteredCommentaries.collectAsStateWithLifecycle()

    val customsQuery by viewModel.customsQuery.collectAsStateWithLifecycle()
    val selectedCustomsCategory by viewModel.selectedCustomsCategory.collectAsStateWithLifecycle()
    val customsEntries by viewModel.filteredCustomsEntries.collectAsStateWithLifecycle()

    val concordanceQuery by viewModel.concordanceQuery.collectAsStateWithLifecycle()
    val concordanceMode by viewModel.concordanceMode.collectAsStateWithLifecycle()
    val concordanceScopeType by viewModel.concordanceScopeType.collectAsStateWithLifecycle()
    val concordanceScopeBook by viewModel.concordanceScopeBook.collectAsStateWithLifecycle()
    val concordanceVersionCode by viewModel.concordanceVersionCode.collectAsStateWithLifecycle()
    val concordanceSearchResult by viewModel.concordanceSearchResult.collectAsStateWithLifecycle()

    val extractQuery by viewModel.extractQuery.collectAsStateWithLifecycle()
    val extractSuggestions by viewModel.extractSuggestions.collectAsStateWithLifecycle()
    val extractAnalysis by viewModel.extractAnalysis.collectAsStateWithLifecycle()
    val expandedExtractCards by viewModel.expandedExtractCards.collectAsStateWithLifecycle()
    val extractBrowserState by viewModel.extractBrowserState.collectAsStateWithLifecycle()

    val parallelsQuery by viewModel.parallelsQuery.collectAsStateWithLifecycle()
    val parallelsSuggestions by viewModel.parallelsSuggestions.collectAsStateWithLifecycle()
    val parallelsLookupResult by viewModel.parallelsLookupResult.collectAsStateWithLifecycle()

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
            .background(ObsidianNight)
    ) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            containerColor = ObsidianNight,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                var showModulesMenu by remember { mutableStateOf(false) }
                Column(modifier = Modifier.fillMaxWidth()) {
                    CenterAlignedTopAppBar(
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = SlateSanctuary,
                        titleContentColor = RadiantCreamGold
                    ),
                    navigationIcon = {
                        val isModuleMenuTabActive = activeTab == AppTab.CONCORDANCIA ||
                            activeTab == AppTab.EXTRAER ||
                            activeTab == AppTab.PARALELOS
                        Box(modifier = Modifier.padding(start = 8.dp)) {
                            Surface(
                                color = if (isModuleMenuTabActive) RevelationGold else ObsidianNight,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { showModulesMenu = true }
                                    .testTag("header_modules_menu_button")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Widgets,
                                        contentDescription = "Menú de módulos",
                                        tint = if (isModuleMenuTabActive) ObsidianNight else RevelationGold,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = when (activeTab) {
                                            AppTab.CONCORDANCIA -> "Concord."
                                            AppTab.EXTRAER -> "Extraer"
                                            AppTab.PARALELOS -> "Paralelos"
                                            else -> "Módulos"
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isModuleMenuTabActive) ObsidianNight else RadiantCreamGold,
                                        maxLines = 1
                                    )
                                }
                            }

                            DropdownMenu(
                                expanded = showModulesMenu,
                                onDismissRequest = { showModulesMenu = false },
                                containerColor = SlateSanctuary
                            ) {
                                moduleMenuDestinations.forEach { dest ->
                                    val isCurrent = activeTab == dest.tab
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                fontWeight = if (isCurrent) FontWeight.Bold else FontWeight.Medium,
                                                color = if (isCurrent) RevelationGold else RadiantCreamGold
                                            )
                                        },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = dest.icon,
                                                contentDescription = null,
                                                tint = if (isCurrent) RevelationGold else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        onClick = {
                                            showModulesMenu = false
                                            viewModel.selectTab(dest.tab)
                                        },
                                        modifier = Modifier.testTag(dest.testTag)
                                    )
                                }
                            }
                        }
                    },
                    title = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.7f)),
                                modifier = Modifier.size(30.dp)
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
                                text = stringResource(R.string.brand_title).uppercase(),
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 3.sp
                                ),
                                color = RadiantCreamGold
                            )
                        }
                    },
                    actions = {
                        val isTiposActive = activeTab == AppTab.TIPOS_ANTITIPOS ||
                            activeTab == AppTab.NUMEROLOGIA_BIBLICA
                        Surface(
                            color = if (isTiposActive) RevelationGold else ObsidianNight,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, RevelationGold.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { viewModel.selectTab(AppTab.TIPOS_ANTITIPOS) }
                                .testTag("header_tipos_antitipos_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Layers,
                                    contentDescription = stringResource(R.string.nav_tipos_antitipos),
                                    tint = if (isTiposActive) ObsidianNight else RevelationGold,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Tipos",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isTiposActive) ObsidianNight else RadiantCreamGold,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                )
                    GlobalFontSizeBar(
                        fontSizeSp = bibleVerseFontSizeSp,
                        onDecreaseFontSize = viewModel::decreaseBibleVerseFontSize,
                        onIncreaseFontSize = viewModel::increaseBibleVerseFontSize
                    )
                }
            },
            bottomBar = {
                if (!isWideScreen) {
                    ScrollableBottomNavigationBar(
                        activeTab = activeTab,
                        onSelectTab = viewModel::selectTab
                    )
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
                                        contentDescription = stringResource(dest.contentDescRes)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(dest.labelRes),
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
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

                    val contentTypography = remember(bibleVerseFontSizeSp) {
                        scaledTypography(bibleVerseFontSizeSp)
                    }
                    MaterialTheme(typography = contentTypography) {
                    when (activeTab) {
                        AppTab.BIBLIA -> BibliaScreen(
                            versions = versions,
                            selectedVersionCode = selectedVersionCode,
                            displayedVersionCode = displayedVersionCode,
                            isUsingFallbackTranslation = isUsingFallbackTranslation,
                            selectedBook = selectedBook,
                            selectedChapter = selectedChapter,
                            selectedVerseNumber = selectedVerseNumber,
                            loadedChaptersForBook = loadedChaptersForBook,
                            searchQuery = bibleSearchQuery,
                            matchedReference = matchedReference,
                            referenceSuggestions = bibleReferenceSuggestions,
                            isWordSearchActive = isWordSearchActive,
                            isBibleLoading = isBibleLoading,
                            bibleDownloadState = bibleDownloadState,
                            verses = filteredVerses,
                            onSelectVersion = viewModel::selectVersion,
                            onSelectBook = viewModel::selectBook,
                            onSelectChapter = viewModel::selectChapter,
                            onSelectVerse = viewModel::selectVerse,
                            onSearchQueryChange = viewModel::updateBibleSearch,
                            onSelectReferenceSuggestion = viewModel::selectBibleReferenceSuggestion,
                            onConfirmSearch = viewModel::confirmBibleSearch,
                            onOpenSearchResult = viewModel::openSearchResult,
                            onRetryDownload = viewModel::retryFullBibleDownload,
                            onInspectJsonFile = viewModel::inspectBibleJsonFile,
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

                        AppTab.LOGOS -> LogosScreen(
                            fontSizeSp = bibleVerseFontSizeSp,
                            modifier = contentModifier
                        )

                        AppTab.TEOLOGIA -> TeologiaScreen(
                            query = theologyQuery,
                            selectedDivisionId = selectedTheologyDivisionId,
                            divisions = theologyDivisions,
                            onQueryChange = viewModel::updateTheologyQuery,
                            onSelectDivision = viewModel::selectTheologyDivision,
                            onOpenBibleReference = viewModel::openBibleReferenceFromTheology,
                            onSendToNotes = viewModel::startNoteFromTheology,
                            onOpenTiposAntitipos = { viewModel.selectTab(AppTab.TIPOS_ANTITIPOS) },
                            modifier = contentModifier
                        )

                        AppTab.HERMENEUTICA -> HermeneuticaScreen(
                            query = hermeneuticsQuery,
                            selectedSectionId = selectedHermeneuticsSectionId,
                            sections = hermeneuticsSections,
                            onQueryChange = viewModel::updateHermeneuticsQuery,
                            onSelectSection = viewModel::selectHermeneuticsSection,
                            onOpenBibleReference = viewModel::openBibleReferenceFromHermeneutics,
                            onSendToNotes = viewModel::startNoteFromHermeneutics,
                            onOpenTiposAntitipos = { viewModel.selectTab(AppTab.TIPOS_ANTITIPOS) },
                            onOpenComentarios = { viewModel.selectTab(AppTab.COMENTARIOS_BIBLICOS) },
                            onOpenUsosCostumbres = { viewModel.selectTab(AppTab.USOS_COSTUMBRES) },
                            onOpenExtraer = { viewModel.selectTab(AppTab.EXTRAER) },
                            modifier = contentModifier
                        )

                        AppTab.COMENTARIOS_BIBLICOS -> ComentariosBiblicosScreen(
                            query = commentaryQuery,
                            keywordChips = commentaryKeywordChips,
                            suggestions = commentarySuggestions,
                            entries = commentaryEntries,
                            onQueryChange = viewModel::updateCommentaryQuery,
                            onSelectSuggestion = viewModel::selectCommentarySuggestion,
                            onConfirmSearch = viewModel::confirmCommentarySearch,
                            onClearQuery = viewModel::clearCommentaryQuery,
                            onOpenBibleReference = viewModel::openBibleReferenceFromCommentary,
                            onOpenStrongCode = viewModel::openStrongWithCode,
                            onSendToNotes = viewModel::startNoteFromCommentary,
                            onOpenHermeneutica = { viewModel.selectTab(AppTab.HERMENEUTICA) },
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.CONCORDANCIA -> ConcordanciaScreen(
                            query = concordanceQuery,
                            searchMode = concordanceMode,
                            scopeType = concordanceScopeType,
                            scopeBook = concordanceScopeBook,
                            selectedVersionCode = concordanceVersionCode,
                            availableVersions = compareAvailableVersions,
                            searchResult = concordanceSearchResult,
                            onQueryChange = viewModel::updateConcordanceQuery,
                            onClearQuery = viewModel::clearConcordanceQuery,
                            onSelectMode = viewModel::selectConcordanceMode,
                            onSelectScopeType = viewModel::selectConcordanceScopeType,
                            onSelectScopeBook = viewModel::selectConcordanceScopeBook,
                            onSelectVersionCode = viewModel::selectConcordanceVersion,
                            onOpenVerseInBible = viewModel::openBibleReferenceFromConcordance,
                            onSendToNotes = viewModel::startNoteFromConcordance,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.EXTRAER -> ExtraerScreen(
                            query = extractQuery,
                            suggestions = extractSuggestions,
                            analysis = extractAnalysis,
                            expandedCardIds = expandedExtractCards,
                            browserState = extractBrowserState,
                            onQueryChange = viewModel::updateExtractQuery,
                            onConfirmSearch = viewModel::confirmExtractSearch,
                            onSelectReference = viewModel::selectExtractReference,
                            onClearSelectedVerse = viewModel::clearExtractSelection,
                            onToggleCard = viewModel::toggleExtractCard,
                            onToggleBrowserExpanded = viewModel::toggleExtractBrowserExpanded,
                            onOpenBrowserAtStep = viewModel::openExtractBrowserAtStep,
                            onSelectBrowserTestament = viewModel::selectExtractBrowserTestament,
                            onBrowserBookFilterChange = viewModel::updateExtractBrowserBookFilter,
                            onToggleBrowserVersePreviews = viewModel::toggleExtractBrowserVersePreviews,
                            onSelectBrowserBook = viewModel::selectExtractBrowserBook,
                            onSelectBrowserChapter = viewModel::selectExtractBrowserChapter,
                            onSelectBrowserVerse = viewModel::selectExtractBrowserVerse,
                            onStudyStrongCode = viewModel::openStrongWithCode,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.PARALELOS -> ParalelosScreen(
                            query = parallelsQuery,
                            suggestions = parallelsSuggestions,
                            lookupResult = parallelsLookupResult,
                            versions = compareAvailableVersions,
                            selectedVersionCode = selectedVersionCode,
                            onQueryChange = viewModel::updateParallelsQuery,
                            onConfirmSearch = viewModel::confirmParallelsSearch,
                            onSelectReference = viewModel::selectParallelsReference,
                            onClearSelection = viewModel::clearParallelsSelection,
                            onSelectVersion = viewModel::selectVersion,
                            onOpenInBible = viewModel::openBibleReferenceFromParallels,
                            onSendToNotes = viewModel::startNoteFromParallels,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.TIPOS_ANTITIPOS -> TiposAntitiposScreen(
                            query = typologyQuery,
                            selectedCategory = selectedTypologyCategory,
                            entries = typologyEntries,
                            biblePreviewState = activeBiblePreviewState,
                            onQueryChange = viewModel::updateTypologyQuery,
                            onSelectCategory = viewModel::selectTypologyCategory,
                            onClearFilters = viewModel::clearTypologyFilters,
                            onOpenBibleReference = viewModel::openBibleReferenceFromTypology,
                            onSendReferenceToCompare = viewModel::openCompareReferenceFromTypology,
                            onOpenStrongCode = viewModel::openStrongWithCode,
                            onSendToNotes = viewModel::startNoteFromTypology,
                            onOpenNumerologia = { viewModel.selectTab(AppTab.NUMEROLOGIA_BIBLICA) },
                            onOpenComentarios = { viewModel.selectTab(AppTab.COMENTARIOS_BIBLICOS) },
                            onOpenUsosCostumbres = { viewModel.selectTab(AppTab.USOS_COSTUMBRES) },
                            onOpenConcordancia = { viewModel.selectTab(AppTab.CONCORDANCIA) },
                            onOpenExtraer = { viewModel.selectTab(AppTab.EXTRAER) },
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.NUMEROLOGIA_BIBLICA -> NumerologiaBiblicaScreen(
                            query = numerologyQuery,
                            entries = numerologyEntries,
                            biblePreviewState = activeBiblePreviewState,
                            onQueryChange = viewModel::updateNumerologyQuery,
                            onClearQuery = viewModel::clearNumerologyQuery,
                            onOpenBibleReference = viewModel::openBibleReferenceFromNumerology,
                            onSendToNotes = viewModel::startNoteFromNumerology,
                            onOpenTiposAntitipos = { viewModel.selectTab(AppTab.TIPOS_ANTITIPOS) },
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.USOS_COSTUMBRES -> UsosCostumbresScreen(
                            query = customsQuery,
                            selectedCategory = selectedCustomsCategory,
                            entries = customsEntries,
                            biblePreviewState = activeBiblePreviewState,
                            onQueryChange = viewModel::updateCustomsQuery,
                            onSelectCategory = viewModel::selectCustomsCategory,
                            onClearFilters = viewModel::clearCustomsFilters,
                            onOpenBibleReference = viewModel::openBibleReferenceFromCustoms,
                            onSendReferenceToCompare = viewModel::openCompareReferenceFromCustoms,
                            onSendToNotes = viewModel::startNoteFromCustoms,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.HEXEGESIS -> HexegesisScreen(
                            query = hexegesisQuery,
                            selectedStepId = selectedHexegesisStepId,
                            steps = hexegesisSteps,
                            onQueryChange = viewModel::updateHexegesisQuery,
                            onSelectStep = viewModel::selectHexegesisStep,
                            onOpenBibleReference = viewModel::openBibleReferenceFromHexegesis,
                            onOpenStrong = viewModel::openStrongFromHexegesis,
                            onSaveToNotes = viewModel::startNoteFromHexegesis,
                            modifier = contentModifier
                        )

                        AppTab.DICCIONARIO -> DiccionarioBiblicoScreen(
                            query = dictionaryQuery,
                            selectedCategory = selectedDictionaryCategory,
                            selectedLetter = selectedDictionaryLetter,
                            availableLetters = availableDictionaryLetters,
                            entries = dictionaryEntries,
                            onQueryChange = viewModel::updateDictionaryQuery,
                            onSelectCategory = viewModel::selectDictionaryCategory,
                            onSelectLetter = viewModel::selectDictionaryLetter,
                            onOpenBibleReference = viewModel::openBibleReferenceFromDictionary,
                            onOpenStrongCode = viewModel::openStrongFromDictionary,
                            onSendToNotes = viewModel::startNoteFromDictionary,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.COMPARAR_VERSICULO -> CompararVersiculoScreen(
                            referenceQuery = compareReferenceQuery,
                            referenceSuggestions = compareReferenceSuggestions,
                            selectedBook = compareBook,
                            selectedChapter = compareChapter,
                            selectedVerse = compareVerse,
                            maxVerseInChapter = compareMaxVerse,
                            canGoPreviousVerse = canGoPreviousCompareVerse,
                            canGoNextVerse = canGoNextCompareVerse,
                            availableVersions = compareAvailableVersions,
                            selectedVersionCodes = selectedCompareVersions,
                            loadedVerseCountsByVersion = compareLoadedVerseCounts,
                            viewMode = compareViewMode,
                            highlightDifferences = highlightCompareDifferences,
                            comparedTranslations = comparedTranslations,
                            strongCodes = compareStrongCodes,
                            onReferenceQueryChange = viewModel::updateCompareReferenceQuery,
                            onConfirmReferenceQuery = viewModel::confirmCompareReferenceQuery,
                            onSelectQuickReference = viewModel::selectCompareQuickReference,
                            onSelectBook = viewModel::selectCompareBook,
                            onSelectChapter = viewModel::selectCompareChapter,
                            onSelectVerse = viewModel::selectCompareVerse,
                            onPreviousVerse = viewModel::previousCompareVerse,
                            onNextVerse = viewModel::nextCompareVerse,
                            onToggleVersion = viewModel::toggleCompareVersion,
                            onViewModeChange = viewModel::setCompareViewMode,
                            onHighlightDifferencesChange = viewModel::setHighlightCompareDifferences,
                            onInspectJsonFile = viewModel::inspectBibleJsonFile,
                            onAddVersion = viewModel::addCustomBibleVersion,
                            onDeleteCustomVersion = viewModel::deleteCustomBibleVersion,
                            onStudyStrongCode = viewModel::openStrongWithCode,
                            formatSingleTranslationForCopy = viewModel::formatSingleTranslationForCopy,
                            onSendSingleTranslationToNotes = viewModel::startNoteFromSingleTranslation,
                            formatComparisonForCopy = viewModel::formatComparisonForCopy,
                            onSendToNotes = viewModel::startNoteFromComparison,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

                        AppTab.REFERENCIAS_ARMONIAS -> ReferenciasArmoniasScreen(
                            query = crossRefQuery,
                            selectedCategory = selectedCrossRefCategory,
                            entries = crossRefEntries,
                            biblePreviewState = activeBiblePreviewState,
                            onQueryChange = viewModel::updateCrossRefQuery,
                            onSelectCategory = viewModel::selectCrossRefCategory,
                            onOpenBibleReference = viewModel::openBibleReferenceFromHarmony,
                            onSendToNotes = viewModel::startNoteFromHarmony,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )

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
                            onContentChange = viewModel::updateDraftContent,
                            onDeleteNote = viewModel::deleteNote,
                            onRetryNotes = viewModel::retryNotes,
                            formatNoteForShare = viewModel::formatActiveNoteForShare,
                            onShowMessage = viewModel::showStatusMessage,
                            modifier = contentModifier
                        )
                    }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScrollableBottomNavigationBar(
    activeTab: AppTab,
    onSelectTab: (AppTab) -> Unit
) {
    val listState = rememberLazyListState()

    LaunchedEffect(activeTab) {
        val index = destinations.indexOfFirst { it.tab == activeTab }
        if (index >= 0) {
            listState.animateScrollToItem(index)
        }
    }

    Surface(
        color = SlateSanctuary,
        tonalElevation = 0.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .windowInsetsPadding(WindowInsets.navigationBars)
        ) {
            HorizontalDivider(color = RevelationGold.copy(alpha = 0.22f))
            LazyRow(
                state = listState,
                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                itemsIndexed(destinations, key = { _, item -> item.tab.route }) { _, dest ->
                    val selected = activeTab == dest.tab
                    val contentColor = if (selected) {
                        RadiantCreamGold
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .defaultMinSize(minWidth = 76.dp, minHeight = 56.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onSelectTab(dest.tab) }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag(dest.testTag)
                    ) {
                        Surface(
                            color = if (selected) DeepBurnishedGold else SlateSanctuary.copy(alpha = 0f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.height(30.dp)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp)
                            ) {
                                Icon(
                                    imageVector = dest.icon,
                                    contentDescription = stringResource(dest.contentDescRes),
                                    tint = contentColor,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = stringResource(dest.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 11.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            ),
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
