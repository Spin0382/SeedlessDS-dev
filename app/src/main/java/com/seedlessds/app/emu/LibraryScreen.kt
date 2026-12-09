@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)

package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AddToHomeScreen
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.FolderDelete
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VideogameAsset
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.ui.text.withStyle
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.IconButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
fun LibraryScreen(
    refreshKey: Int,
    onPlayNew: (RomLibrary.RomEntry) -> Unit,
    onGameSettings: (RomLibrary.RomEntry) -> Unit,
    onGlobalSettings: () -> Unit,
    onAddFolder: () -> Unit,
    onOpenSingle: () -> Unit,
    onBootFirmware: () -> Unit,
    onOpenMultiplayer: (String?) -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()

    var detail by remember { mutableStateOf<RomLibrary.RomEntry?>(null) }
    var profileTick by remember { mutableIntStateOf(0) }
    var profileDialog by remember { mutableStateOf(false) }
    var browseTick by remember { mutableIntStateOf(0) }

    var filter by remember { mutableStateOf(RomLibrary.filter(ctx)) }
    var sorting by remember { mutableStateOf(RomLibrary.sorting(ctx)) }
    var descending by remember { mutableStateOf(RomLibrary.sortingDescending(ctx)) }
    var viewMode by remember { mutableStateOf(RomLibrary.viewMode(ctx)) }
    var openFolder by remember { mutableStateOf<RomLibrary.VirtualFolder?>(null) }

    var scanned by remember { mutableStateOf(false) }
    var localRefresh by remember { mutableIntStateOf(0) }
    var removeFolder by remember { mutableStateOf<RomLibrary.VirtualFolder?>(null) }
    var foldersDialog by remember { mutableStateOf(false) }
    var allGames by remember { mutableStateOf<List<RomLibrary.RomEntry>>(emptyList()) }
    var folders by remember { mutableStateOf<List<RomLibrary.VirtualFolder>>(emptyList()) }
    LaunchedEffect(refreshKey, localRefresh) {
        val (g, f) = withContext(Dispatchers.IO) {
            val g = RomLibrary.scan(ctx)
            g to RomLibrary.virtualFolders(ctx, g)
        }
        allGames = g; folders = f; scanned = true
    }
    val recentAll = remember(refreshKey, browseTick, localRefresh) { RomLibrary.recent(ctx) }
    val recent = remember(recentAll, allGames, scanned) {
        if (!scanned) emptyList() else recentAll.filter { r -> allGames.any { it.uri == r.uri } }
    }
    val profile = remember(profileTick) { Profiles.current(ctx) }.let {
        if (it == Profiles.DEFAULT) uiContext.getString(R.string.profile_default) else it
    }

    var searchOpen by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val source = allGames
    val activeFilter = filter
    val activeSorting = sorting
    val activeDescending = descending
    val activeFolder = openFolder?.uri
    val search = query
    val browseKeys = arrayOf(source, browseTick, activeFilter, activeSorting, activeDescending, activeFolder, search)
    var games by remember(*browseKeys) { mutableStateOf<List<RomLibrary.RomEntry>>(emptyList()) }
    var browsing by remember(*browseKeys) { mutableStateOf(true) }
    LaunchedEffect(*browseKeys) {
        games = withContext(Dispatchers.IO) {
            val needle = normalizeForSearch(search)
            RomLibrary.browse(
                ctx, source, activeFilter, activeFolder, activeSorting, activeDescending,
                matchesName = { needle.isEmpty() || normalizeForSearch(it.name).contains(needle) },
                partial = { entries -> withContext(Dispatchers.Main) { games = entries } },
            )
        }
        browsing = false
    }
    val favorites = remember(browseTick) { RomLibrary.favorites(ctx) }
    LaunchedEffect(Unit) {
        BoxArt.ensureIndex(ctx)
    }
    var highlighted by remember { mutableStateOf<RomLibrary.RomEntry?>(null) }
    if (foldersDialog) {
        SeedlessDialog(onDismiss = { foldersDialog = false }, width = 390.dp) {
          Column(Modifier.padding(Spacing.l)) {
            Text(uiContext.getString(R.string.library_rom_folders), color = scheme.onSurface, style = MaterialTheme.typography.headlineSmallEmphasized)
            Spacer(Modifier.height(Spacing.s))
            if (folders.isEmpty()) {
                Text(uiContext.getString(R.string.library_no_folders_added_yet), color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
            } else folders.forEach { f ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = Spacing.xs)) {
                    Icon(Icons.Rounded.Folder, null, tint = scheme.secondary, modifier = Modifier.size(20.dp))
                    Column(Modifier.weight(1f).padding(horizontal = Spacing.m)) {
                        Text(f.name, color = scheme.onSurface, style = MaterialTheme.typography.titleSmallEmphasized, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(uiContext.resources.getQuantityString(R.plurals.common_games_2, f.gameCount, f.gameCount) + folderPath(f.uri), color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    SeedlessButton(uiContext.getString(R.string.library_remove), scheme.error, onClick = { removeFolder = f })
                }
            }
            Spacer(Modifier.height(Spacing.s))
            SeedlessButton(uiContext.getString(R.string.common_close), scheme.surfaceContainerHighest, onClick = { foldersDialog = false }, fillWidth = true)
          }
        }
    }
    removeFolder?.let { f ->
        SeedlessConfirmDialog(
            title = uiContext.getString(R.string.library_remove_folder),
            message = uiContext.getString(R.string.library_leaves_the_library_no_file_is_deleted_you_can_add_the_folder_again_later, f.name),
            confirmLabel = uiContext.getString(R.string.library_remove),
            onConfirm = {
                RomLibrary.removeFolder(ctx, f.uri)
                runCatching {
                    ctx.contentResolver.releasePersistableUriPermission(f.uri,
                        android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
                }
                if (openFolder?.uri == f.uri) openFolder = null
                removeFolder = null
                localRefresh++
            },
            onDismiss = { removeFolder = null },
        )
    }

    LaunchedEffect(highlighted, profile, browseTick) {
        val entry = highlighted
        if (entry == null) {
            ExternalInfoBus.clear()
            return@LaunchedEffect
        }
        val icon = withContext(Dispatchers.IO) { RomLibrary.info(ctx, entry).icon }
        val coverUrl = BoxArt.resolveUrl(ctx, entry)
        val raIconUrl = BoxArt.raIconUrl(ctx, entry)
        val platform = withContext(Dispatchers.IO) { RomPlatforms.get(ctx, entry) }
        val stats = RomLibrary.stats(ctx, entry.uri)
        val fav = RomLibrary.favorites(ctx).contains(entry.uri.toString())
        val ra = RomLibrary.hasAchievements(ctx, entry)
        ExternalInfoBus.show {
            ExternalLibraryGameInfo(
                title = entry.title,
                icon = icon?.asImageBitmap(),
                coverUrl = coverUrl,
                raIconUrl = raIconUrl,
                platformLabel = RomLibrary.platformLabel(uiContext, platform),
                profile = profile,
                favorite = fav,
                hasAchievements = ra,
                playTimeLabel = if (stats.playTimeMs >= 60_000L) RomLibrary.formatPlayTime(uiContext, stats.playTimeMs) else null,
                continueSlot = null,
            )
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) {
        onDispose { ExternalInfoBus.clear() }
    }

    val atRoot = filter == RomLibrary.Filter.ALL && openFolder == null && query.isEmpty()

    detail?.let { entry ->
        GameDetailDialog(
            entry = entry,
            profile = profile,
            favorite = favorites.contains(entry.uri.toString()),
            onDismiss = { detail = null },
            onPlayNew = { detail = null; onPlayNew(entry) },
            onSettings = { detail = null; onGameSettings(entry) },
            onToggleFavorite = { RomLibrary.toggleFavorite(ctx, entry); browseTick++ },
        )
    }

    if (profileDialog) {
        ProfilesDialog(
            onDismiss = { profileDialog = false },
            onChanged = { profileTick++ },
        )
    }

    androidx.activity.compose.BackHandler(enabled = openFolder != null) { openFolder = null }

    androidx.compose.runtime.DisposableEffect(Unit) {
        LibraryKeyRouter.cycleFilter = { forward ->
            val all = RomLibrary.Filter.entries
            val next = all[(all.indexOf(filter) + if (forward) 1 else all.size - 1) % all.size]
            filter = next
            openFolder = null
            RomLibrary.setFilter(ctx, next)
            true
        }
        LibraryKeyRouter.openOptions = {
            val entry = highlighted
            if (entry != null) { detail = entry; true } else false
        }
        LibraryKeyRouter.toggleFavorite = {
            val entry = highlighted
            if (entry != null) { RomLibrary.toggleFavorite(ctx, entry); browseTick++; true } else false
        }
        LibraryKeyRouter.openMultiplayer = { onOpenMultiplayer(null); true }
        onDispose {
            LibraryKeyRouter.cycleFilter = null
            LibraryKeyRouter.openOptions = null
            LibraryKeyRouter.toggleFavorite = null
            LibraryKeyRouter.openMultiplayer = null
        }
    }


    Scaffold(
        modifier = Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.systemBars.only(WindowInsetsSides.Horizontal)),
        containerColor = scheme.background,
        topBar = {
            Column(Modifier.background(scheme.background)) {
                if (!searchOpen && openFolder == null) {
                    TopAppBar(
                        title = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                SeedlessLogo(width = 34.dp)
                                Spacer(Modifier.width(Spacing.s))
                                Column {
                                Text(
                                    text = androidx.compose.ui.text.buildAnnotatedString {
                                        append("seedless")
                                        withStyle(androidx.compose.ui.text.SpanStyle(color = scheme.tertiary)) { append("DS") }
                                    },
                                    color = scheme.onSurface,
                                    style = MaterialTheme.typography.headlineSmallEmphasized,
                                    maxLines = 1,
                                )
                                Text(
                                    text = uiContext.resources.getQuantityString(R.plurals.common_games, games.size, games.size),
                                    color = scheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.labelMedium.copy(fontFamily = SeedlessMono),
                                    maxLines = 1,
                                )
                            }
                            }
                        },
                        actions = {
                            IconButton(onClick = { searchOpen = true }) {
                                Icon(Icons.Rounded.Search, uiContext.getString(R.string.library_search))
                            }
                            IconButton(onClick = onGlobalSettings) {
                                Icon(Icons.Rounded.Settings, uiContext.getString(R.string.common_settings))
                            }
                            Spacer(Modifier.width(Spacing.xs))
                            ProfileChip(profile) { profileDialog = true }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = scheme.background,
                            scrolledContainerColor = scheme.background,
                        ),
                    )
                } else Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = Spacing.l, end = Spacing.s, top = Spacing.xs, bottom = Spacing.xs),
                ) {
                    val folder = openFolder
                    if (searchOpen) {
                        val searchFocus = remember { FocusRequester() }
                        Box(
                            Modifier.size(48.dp).clip(CircleShape).clickable {
                                searchOpen = false
                                query = ""
                            },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack, uiContext.getString(R.string.library_close_search),
                                tint = scheme.onSurface, modifier = Modifier.size(20.dp),
                            )
                        }
                        val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
                        // Search pill: same String state/focus wiring as before,
                        // only restyled (full shape + leading search icon).
                        Box(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .clip(CircleShape)
                                .background(scheme.surfaceContainerHigh)
                                .padding(horizontal = Spacing.m),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Rounded.Search, null,
                                    tint = scheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp),
                                )
                                Spacer(Modifier.width(Spacing.s))
                                androidx.compose.foundation.text.BasicTextField(
                                    value = query,
                                    onValueChange = { query = it },
                                    singleLine = true,
                                    keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                                        imeAction = androidx.compose.ui.text.input.ImeAction.Search,
                                    ),
                                    keyboardActions = androidx.compose.foundation.text.KeyboardActions(
                                        onSearch = { focusManager.clearFocus() },
                                    ),
                                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = scheme.onSurface),
                                    cursorBrush = androidx.compose.ui.graphics.SolidColor(scheme.primary),
                                    decorationBox = { field ->
                                        Box {
                                            if (query.isEmpty()) {
                                                Text(
                                                    text = uiContext.getString(R.string.library_search_games),
                                                    color = scheme.onSurfaceVariant,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                )
                                            }
                                            field()
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .focusRequester(searchFocus),
                                )
                            }
                        }
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            runCatching { searchFocus.requestFocus() }
                        }
                        if (query.isNotEmpty()) {
                            Box(
                                Modifier.size(48.dp).clip(CircleShape).clickable { query = "" },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    Icons.Rounded.Close, uiContext.getString(R.string.common_clear),
                                    tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp),
                                )
                            }
                        }
                    } else if (folder != null) {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape).clickable { openFolder = null },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.AutoMirrored.Rounded.ArrowBack, uiContext.getString(R.string.common_back),
                                tint = scheme.onSurface, modifier = Modifier.size(20.dp),
                            )
                        }
                        Column(Modifier.weight(1f).padding(start = Spacing.s)) {
                            Text(
                                text = folder.name,
                                color = scheme.onSurface,
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = uiContext.resources.getQuantityString(R.plurals.common_games, games.size, games.size),
                                color = scheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono, fontSize = 9.sp),
                            )
                        }
                    } else {
                        SeedlessBrandHeader(
                            subtitle = uiContext.resources.getQuantityString(R.plurals.common_games, games.size, games.size),
                            modifier = Modifier.weight(1f),
                        )
                    }
                    if (!searchOpen) {
                        SeedlessHeaderAction(Icons.Rounded.Search, uiContext.getString(R.string.library_search), { searchOpen = true })
                        Spacer(Modifier.width(Spacing.xs))
                        ProfileChip(profile) { profileDialog = true }
                    }
                }
                if (!searchOpen) {
                    MultiplayerNearbyWatch()
                }
                LibraryFilterRow(
                    selected = filter,
                    onSelect = {
                        filter = it
                        openFolder = null
                        RomLibrary.setFilter(ctx, it)
                    },
                    modifier = Modifier.padding(bottom = Spacing.s),
                    trailing = { if (!searchOpen && openFolder == null) MultiplayerInvitePill { onOpenMultiplayer(it) } },
                )
                Box(Modifier.fillMaxWidth().height(1.dp).background(scheme.outlineVariant))
            }
        },
        bottomBar = {
            Column {
                if (!searchOpen) {
                    LibraryToolbarRow(
                        onMultiplayer = { onOpenMultiplayer(null) },
                        viewMode = viewMode,
                        onViewMode = {
                            viewMode = it
                            RomLibrary.setViewMode(ctx, it)
                        },
                        onOpenSingle = onOpenSingle,
                        onAddFolder = onAddFolder,
                        onRemoveFolder = { foldersDialog = true },
                        onBootFirmware = onBootFirmware,
                    )
                }
            GamepadHintsFooter(
                modifier = Modifier.background(scheme.background).navigationBarsPadding(),
                hintSpacing = if (LocalConfiguration.current.screenWidthDp < 600) Spacing.s else Spacing.l,
                wrapHints = LocalConfiguration.current.screenWidthDp < 600,
                hints = listOf(
                    GamepadHint(null, uiContext.getString(R.string.common_navigate)),
                    GamepadHint(uiContext.getString(R.string.button_a), uiContext.getString(R.string.common_play)),
                    GamepadHint(uiContext.getString(R.string.button_x), uiContext.getString(R.string.library_options)),
                    GamepadHint(uiContext.getString(R.string.button_y), uiContext.getString(R.string.common_favorite)),
                    GamepadHint(uiContext.getString(R.string.library_lb), uiContext.getString(R.string.library_filter)),
                ),
            )
            }
        },
    ) { pad ->
        if (scanned && folders.isEmpty() && allGames.isEmpty()) {
            EmptyLibrary(onAddFolder, onOpenSingle, Modifier.fillMaxSize().padding(pad))
            return@Scaffold
        }

        val gridState = rememberLazyGridState()
        LaunchedEffect(filter) { gridState.scrollToItem(0) }
        val showAlphabet = sorting == RomLibrary.Sorting.ALPHABETICALLY && games.size > 12
        val alphabetIndex = remember(games) {
            linkedMapOf<Char, Int>().apply {
                games.forEachIndexed { i, g -> putIfAbsent(indexLetter(g.title), i) }
            }
        }
        val showFolders = atRoot && folders.size > 1
        val showRecent = atRoot && recent.isNotEmpty()
        val headerItems = (if (showFolders) 2 else 0) + (if (showRecent) 2 else 0) + 1

        Row(Modifier.fillMaxSize().padding(pad)) {
            LazyVerticalGrid(
                columns = if (viewMode == RomLibrary.ViewMode.GRID) {
                    GridCells.Adaptive(minSize = 104.dp)
                } else {
                    GridCells.Fixed(1)
                },
                state = gridState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxSize()
                    .verticalScrollbar(gridState, scheme.secondary),
                contentPadding = PaddingValues(Spacing.l),
                horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                verticalArrangement = Arrangement.spacedBy(if (viewMode == RomLibrary.ViewMode.GRID) Spacing.m else Spacing.s),
            ) {
                if (showFolders) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SeedlessSectionLabel(uiContext.getString(R.string.library_folders), Modifier.padding(top = 0.dp))
                    }
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                            contentPadding = PaddingValues(bottom = Spacing.xs),
                        ) {
                            items(folders, key = { "f_" + it.uri }) { folder ->
                                VirtualFolderChip(folder, active = false, onLongClick = { removeFolder = folder }) { openFolder = folder }
                            }
                        }
                    }
                }
                if (showRecent) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Text(
                            text = uiContext.getString(R.string.library_continue_playing),
                            color = scheme.onSurface,
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            modifier = Modifier.padding(top = Spacing.s, bottom = Spacing.m),
                        )
                    }
                    // Hero + remaining recents stay ONE grid item so headerItems
                    // (alphabet rail scroll offset above) is unchanged.
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Column(verticalArrangement = Arrangement.spacedBy(Spacing.m)) {
                            ContinuePlayingHero(
                                entry = recent.first(),
                                onPlay = { onPlayNew(recent.first()) },
                                onMenu = { detail = recent.first() },
                                onHighlight = { highlighted = recent.first() },
                            )
                            if (recent.size > 1) {
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(Spacing.m),
                                    contentPadding = PaddingValues(bottom = Spacing.xs),
                                ) {
                                    items(recent.drop(1), key = { "r_" + it.uri }) { entry ->
                                        RecentCard(
                                            entry = entry,
                                            onPlay = { onPlayNew(entry) },
                                            onMenu = { detail = entry },
                                            onHighlight = { highlighted = entry },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Column(Modifier.fillMaxWidth().padding(top = Spacing.m, bottom = Spacing.s)) {
                        val status = if (browsing) {
                            uiContext.getString(R.string.common_loading)
                        } else {
                            uiContext.resources.getQuantityString(R.plurals.common_games, games.size, games.size)
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = sectionTitle(uiContext, filter, openFolder),
                                color = scheme.onSurface,
                                style = MaterialTheme.typography.headlineSmallEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f),
                            )
                            Text(
                                text = status,
                                color = scheme.onSurfaceVariant,
                                style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                                maxLines = 1,
                            )
                        }
                        Spacer(Modifier.height(Spacing.s))
                        LibrarySortGroup(
                            labels = RomLibrary.Sorting.entries.map { sortLabel(uiContext, it) },
                            selectedIndex = RomLibrary.Sorting.entries.indexOf(sorting),
                            descending = descending,
                            ascendingSuffix = uiContext.getString(R.string.sort_ascending_suffix),
                            descendingSuffix = uiContext.getString(R.string.sort_descending_suffix),
                            onSelect = { index ->
                                val mode = RomLibrary.Sorting.entries[index]
                                descending = if (sorting == mode) !descending else false
                                sorting = mode
                                RomLibrary.setSorting(ctx, sorting, descending)
                            },
                        )
                    }
                }
                items(games, key = { it.uri.toString() }) { entry ->
                    val fav = favorites.contains(entry.uri.toString())
                    if (viewMode == RomLibrary.ViewMode.GRID) {
                        GameCard(
                            entry = entry,
                            favorite = fav,
                            onPlay = { onPlayNew(entry) },
                            onMenu = { detail = entry },
                            onHighlight = { highlighted = entry },
                        )
                    } else {
                        GameListRow(
                            entry = entry,
                            favorite = fav,
                            onPlay = { onPlayNew(entry) },
                            onMenu = { detail = entry },
                            onFavorite = { RomLibrary.toggleFavorite(ctx, entry); browseTick++ },
                            onHighlight = { highlighted = entry },
                        )
                    }
                }
                if (games.isEmpty() && !browsing) {
                    item(span = { GridItemSpan(maxLineSpan) }) {
                        Box(Modifier.fillMaxWidth().padding(Spacing.xxl), Alignment.Center) {
                            Text(
                                text = emptyMessage(uiContext, filter),
                                color = scheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyMedium,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }
            if (showAlphabet) {
                val activeLetter by androidx.compose.runtime.remember {
                    androidx.compose.runtime.derivedStateOf {
                        val first = gridState.firstVisibleItemIndex - headerItems
                        games.getOrNull(first.coerceAtLeast(0))?.let { indexLetter(it.title) }
                    }
                }
                AlphabetIndexRail(
                    letters = alphabetIndex.keys.toList(),
                    activeLetter = activeLetter,
                    onTop = { scope.launch { gridState.scrollToItem(0) } },
                    onLetter = { letter ->
                        alphabetIndex[letter]?.let { scope.launch { gridState.scrollToItem(headerItems + it) } }
                    },
                    modifier = Modifier.padding(end = Spacing.xs),
                )
            }
        }
    }
}

private fun sortLabel(uiContext: android.content.Context, mode: RomLibrary.Sorting) = when (mode) {
    RomLibrary.Sorting.ALPHABETICALLY -> uiContext.getString(R.string.library_a_z)
    RomLibrary.Sorting.RECENTLY_PLAYED -> uiContext.getString(R.string.library_recent)
    RomLibrary.Sorting.MOST_PLAYED -> uiContext.getString(R.string.library_most_played)
}

private val NonAscii = Regex("[^\\p{ASCII}]")

private fun normalizeForSearch(input: String): String =
    java.text.Normalizer.normalize(input, java.text.Normalizer.Form.NFD)
        .replace(NonAscii, "")
        .lowercase()

private fun folderPath(uri: android.net.Uri): String =
    runCatching { android.provider.DocumentsContract.getTreeDocumentId(uri).substringAfter(':') }.getOrDefault("")

private fun sectionTitle(uiContext: android.content.Context, filter: RomLibrary.Filter, folder: RomLibrary.VirtualFolder?): String = when {
    folder != null -> uiContext.getString(R.string.library_in_this_folder)
    filter == RomLibrary.Filter.FAVORITES -> uiContext.getString(R.string.common_favorites)
    filter == RomLibrary.Filter.DS -> uiContext.getString(R.string.library_ds_games)
    filter == RomLibrary.Filter.DSIWARE -> uiContext.getString(R.string.common_dsiware)
    filter == RomLibrary.Filter.RETRO_ACHIEVEMENTS -> uiContext.getString(R.string.library_with_achievements)
    else -> uiContext.getString(R.string.library_all_games)
}

private fun emptyMessage(uiContext: android.content.Context, filter: RomLibrary.Filter): String = when (filter) {
    RomLibrary.Filter.FAVORITES -> uiContext.getString(R.string.library_no_favorites_yet_hold_a_game_or_press_y_to)
    RomLibrary.Filter.DS -> uiContext.getString(R.string.library_no_ds_cartridge_dumps_in_the_added_folders)
    RomLibrary.Filter.DSIWARE -> uiContext.getString(R.string.library_no_dsiware_titles_in_the_added_folders)
    RomLibrary.Filter.RETRO_ACHIEVEMENTS ->
        uiContext.getString(R.string.library_no_games_with_achievements_yet_a_game_joins_this_list_once_you_launch_it_an)
    RomLibrary.Filter.ALL -> uiContext.getString(R.string.library_no_roms_in_the_added_folders)
}

/**
 * The library's secondary actions as ONE connected toolbar (multiplayer,
 * view mode, ROM/folder actions, firmware, settings), replacing the loose
 * pills/circles and the separate firmware text row. Horizontally scrollable
 * so narrow windows keep a single thin row; every segment keeps the
 * clickable+focus-border pattern, so D-pad traversal is unchanged.
 */
@Composable
private fun LibraryToolbarRow(
    onMultiplayer: () -> Unit,
    viewMode: RomLibrary.ViewMode,
    onViewMode: (RomLibrary.ViewMode) -> Unit,
    onOpenSingle: () -> Unit,
    onAddFolder: () -> Unit,
    onRemoveFolder: () -> Unit,
    onBootFirmware: () -> Unit,
) {
    val uiContext = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    HorizontalFloatingToolbar(
        expanded = true,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = Spacing.l, vertical = Spacing.xs),
    ) {
        Box(Modifier.horizontalScroll(rememberScrollState())) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            modifier = Modifier.padding(Spacing.xs),
        ) {
            LibraryToolbarLabeledAction(
                label = uiContext.getString(R.string.multiplayer_title),
                icon = Icons.Rounded.SportsEsports,
                onClick = onMultiplayer,
            )
            LibraryToolbarDivider()
            ViewModeToggle(viewMode, onViewMode)
            LibraryToolbarDivider()
            LibraryToolbarAction(Icons.Rounded.VideogameAsset, uiContext.getString(R.string.library_open_rom), onOpenSingle)
            LibraryToolbarAction(Icons.Rounded.CreateNewFolder, uiContext.getString(R.string.library_add_folder), onAddFolder)
            LibraryToolbarAction(Icons.Rounded.FolderDelete, uiContext.getString(R.string.library_remove_folder), onRemoveFolder)
            LibraryToolbarDivider()
            LibraryToolbarLabeledAction(
                label = uiContext.getString(R.string.firmware_boot),
                onClick = onBootFirmware,
            )
        }
        }
    }
}

@Composable
private fun LibraryToolbarDivider() {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.width(1.dp).height(24.dp).background(scheme.outlineVariant))
}

@Composable
private fun ProfileChip(profile: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = CircleShape
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 42.dp)
            .clip(shape)
            .background(scheme.surfaceContainerHigh)
            .let { if (focused) it.border(2.dp, scheme.primary, shape) else it }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Spacing.m, vertical = Spacing.s),
    ) {
        Icon(Icons.Rounded.Person, null, tint = scheme.secondary, modifier = Modifier.size(18.dp))
        Text(
            text = profile,
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmallEmphasized.copy(fontFamily = SeedlessMono),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = Spacing.s),
        )
    }
}

@androidx.compose.runtime.Immutable
private data class GameArtState(
    val icon: ImageBitmap? = null,
    val coverUrl: String? = null,
    val raIconUrl: String? = null,
    val resolving: Boolean = true,
    val platform: RomLibrary.Platform? = null,
)

@Composable
private fun rememberGameArt(entry: RomLibrary.RomEntry): GameArtState {
    val ctx = LocalContext.current
    var state by remember(entry.uri) {
        mutableStateOf(GameArtState(icon = RomLibrary.cachedIcon(entry.uri)?.asImageBitmap(), platform = RomPlatforms.cached(ctx, entry)))
    }
    LaunchedEffect(entry.uri) {
        if (state.icon == null) {
            val romIcon = withContext(Dispatchers.IO) { RomLibrary.info(ctx, entry).icon }
            state = state.copy(icon = romIcon?.asImageBitmap())
        }
        if (state.platform == null) {
            val p = withContext(Dispatchers.IO) { RomPlatforms.get(ctx, entry) }
            state = state.copy(platform = p)
        }
        state = state.copy(raIconUrl = BoxArt.raIconUrl(ctx, entry))
        state = state.copy(coverUrl = BoxArt.resolveUrl(ctx, entry), resolving = false)
    }
    return state
}

/**
 * Continue-playing hero: the most recent game as a wide 16/10 banner with
 * the title over a bottom scrim gradient (text over art), a tonal platform
 * badge and a solid circular play affordance. Focus/highlight, press-scale
 * and click/long-click wiring match the tile it replaces.
 */
@Composable
private fun ContinuePlayingHero(
    entry: RomLibrary.RomEntry,
    onPlay: () -> Unit,
    onMenu: () -> Unit,
    onHighlight: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val art = rememberGameArt(entry)
    val platform = art.platform ?: RomLibrary.Platform.DS
    val hasRa = remember(entry.uri) { RomLibrary.hasAchievements(ctx, entry) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = MaterialTheme.shapes.large
    LaunchedEffect(focused) { if (focused) onHighlight() }
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.97f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "press",
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 300.dp)
            .aspectRatio(16f / 10f)
            .scale(pressScale)
            .shadow(8.dp, shape)
            .clip(shape)
            .let { if (focused) it.border(3.dp, scheme.primary, shape) else it }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPlay,
                onLongClick = onMenu,
            ),
    ) {
        GameArt(entry.title, art.icon, Modifier.fillMaxSize(),
            coverUrl = art.coverUrl, raIconUrl = art.raIconUrl, loading = art.resolving)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.TopStart).padding(Spacing.m),
        ) {
            PlatformBadge(RomLibrary.platformLabel(uiContext, platform))
            if (hasRa) {
                Spacer(Modifier.width(Spacing.xs))
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(scheme.tertiaryContainer)
                        .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents, null,
                        tint = scheme.onTertiaryContainer, modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(Color.Transparent, scheme.scrim))
                )
                .padding(start = Spacing.m, end = Spacing.xxxl + Spacing.m, top = Spacing.xl, bottom = Spacing.m),
        ) {
            Text(
                text = entry.title,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(end = Spacing.m, bottom = Spacing.m)
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(scheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.PlayArrow, null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(28.dp))
        }
    }
}

@Composable
private fun RecentCard(
    entry: RomLibrary.RomEntry,
    onPlay: () -> Unit,
    onMenu: () -> Unit,
    onHighlight: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val art = rememberGameArt(entry)
    val platform = art.platform ?: RomLibrary.Platform.DS
    val hasRa = remember(entry.uri) { RomLibrary.hasAchievements(ctx, entry) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = MaterialTheme.shapes.medium
    LaunchedEffect(focused) { if (focused) onHighlight() }
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "press",
    )

    Column(
        modifier = Modifier
            .width(132.dp)
            .scale(pressScale)
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPlay,
                onLongClick = onMenu,
            ),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(DsBoxArtAspectRatio)
                .shadow(6.dp, shape)
                .clip(shape)
                .let { if (focused) it.border(3.dp, scheme.primary, shape) else it },
        ) {
            GameArt(entry.title, art.icon, Modifier.fillMaxSize(),
                coverUrl = art.coverUrl, raIconUrl = art.raIconUrl, loading = art.resolving)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.align(Alignment.TopStart).padding(Spacing.s),
            ) {
                PlatformBadge(RomLibrary.platformLabel(uiContext, platform))
                if (hasRa) {
                    Spacer(Modifier.width(Spacing.xs))
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .background(scheme.tertiaryContainer)
                            .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                    ) {
                        Icon(
                            Icons.Rounded.EmojiEvents, null,
                            tint = scheme.onTertiaryContainer, modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        }
        Text(
            text = entry.title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleSmallEmphasized,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.s, start = Spacing.xs, end = Spacing.xs),
        )
    }
}

/** Tonal platform chip (solid secondaryContainer/onSecondaryContainer pair). */
@Composable
internal fun PlatformBadge(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 10.sp,
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSecondaryContainer,
        style = MaterialTheme.typography.labelSmall.copy(
            fontFamily = SeedlessMono,
            fontSize = fontSize,
            fontWeight = FontWeight.SemiBold,
        ),
        modifier = modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(horizontal = Spacing.s, vertical = Spacing.xs),
    )
}

@Composable
private fun GameCard(
    entry: RomLibrary.RomEntry,
    favorite: Boolean,
    onPlay: () -> Unit,
    onMenu: () -> Unit,
    onHighlight: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val art = rememberGameArt(entry)
    val platform = art.platform ?: RomLibrary.Platform.DS
    val hasRa = remember(entry.uri) { RomLibrary.hasAchievements(ctx, entry) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val pressed by interactionSource.collectIsPressedAsState()
    val shape = MaterialTheme.shapes.medium
    LaunchedEffect(focused) { if (focused) onHighlight() }
    val pressScale by androidx.compose.animation.core.animateFloatAsState(
        targetValue = if (pressed) 0.93f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "press",
    )

    Column(
        modifier = Modifier
            .scale(pressScale)
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPlay,
                onLongClick = onMenu,
            ),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(DsBoxArtAspectRatio)
                .shadow(5.dp, shape, ambientColor = scheme.scrim, spotColor = scheme.scrim)
                .clip(shape)
                .let { if (focused) it.border(3.dp, scheme.primary, shape) else it },
        ) {
        GameArt(entry.title, art.icon, Modifier.fillMaxSize(), showInitial = art.icon == null,
            coverUrl = art.coverUrl, raIconUrl = art.raIconUrl, loading = art.resolving) { coverLoaded ->
            if (coverLoaded) {
                RomIconBadge(art.icon)
            }
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.align(Alignment.TopStart).padding(Spacing.s),
        ) {
            PlatformBadge(RomLibrary.platformLabel(uiContext, platform))
            if (hasRa) {
                Spacer(Modifier.width(Spacing.xs))
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(scheme.tertiaryContainer)
                        .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
                ) {
                    Icon(
                        Icons.Rounded.EmojiEvents, null,
                        tint = scheme.onTertiaryContainer, modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
            if (favorite) {
                Icon(
                    imageVector = Icons.Filled.Star,
                    contentDescription = null,
                    tint = FavoriteStar,
                    modifier = Modifier.align(Alignment.TopEnd).padding(top = Spacing.s, end = Spacing.s).size(16.dp),
                )
            }
        }
        Text(
            text = entry.title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleSmallEmphasized,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = Spacing.s, start = Spacing.xs, end = Spacing.xs),
        )
    }
}

@Composable
private fun GameListRow(
    entry: RomLibrary.RomEntry,
    favorite: Boolean,
    onPlay: () -> Unit,
    onMenu: () -> Unit,
    onFavorite: () -> Unit,
    onHighlight: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val art = rememberGameArt(entry)
    val platform = art.platform ?: RomLibrary.Platform.DS
    val stats = remember(entry.uri) { RomLibrary.stats(ctx, entry.uri) }
    val hasRa = remember(entry.uri) { RomLibrary.hasAchievements(ctx, entry) }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.small
    LaunchedEffect(focused) { if (focused) onHighlight() }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 64.dp)
            .clip(shape)
            .background(if (focused) scheme.surfaceContainerHigh else scheme.surfaceContainerLow)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) scheme.primary else scheme.outlineVariant,
                shape = shape,
            )
            .combinedClickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onPlay,
                onLongClick = onMenu,
            )
            .padding(horizontal = Spacing.m, vertical = Spacing.s),
    ) {
        Box(Modifier.width(48.dp).aspectRatio(DsBoxArtAspectRatio).clip(MaterialTheme.shapes.small)) {
            GameArt(entry.title, art.icon, Modifier.fillMaxSize(),
                coverUrl = art.coverUrl, raIconUrl = art.raIconUrl, loading = art.resolving)
        }
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                text = entry.title,
                color = scheme.onSurface,
                style = MaterialTheme.typography.titleSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = RomLibrary.platformLabel(uiContext, platform),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                )
                if (hasRa) {
                    Icon(
                        Icons.Rounded.EmojiEvents, null,
                        tint = scheme.tertiary,
                        modifier = Modifier.padding(start = Spacing.s).size(12.dp),
                    )
                }
                if (stats.playTimeMs >= 60_000L) {
                    Text(
                        text = uiContext.getString(R.string.detail_suffix, RomLibrary.formatPlayTime(uiContext, stats.playTimeMs)),
                        color = scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                    )
                }
            }
        }
        Box(
            Modifier.size(48.dp).clip(CircleShape).clickable(onClick = onFavorite),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = if (favorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                contentDescription = uiContext.getString(R.string.common_favorite),
                tint = if (favorite) FavoriteStar else scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@Composable
private fun GameDetailDialog(
    entry: RomLibrary.RomEntry,
    profile: String,
    favorite: Boolean,
    onDismiss: () -> Unit,
    onPlayNew: () -> Unit,
    onSettings: () -> Unit,
    onToggleFavorite: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    val art = rememberGameArt(entry)
    val platform = art.platform ?: RomLibrary.Platform.DS
    val stats = remember(entry.uri) { RomLibrary.stats(ctx, entry.uri) }
    var isFavorite by remember(entry.uri, favorite) { mutableStateOf(favorite) }

    SeedlessDialog(onDismiss = onDismiss, width = 340.dp) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth().padding(start = Spacing.xl, end = Spacing.m, top = Spacing.xl, bottom = Spacing.m),
        ) {
            Box(
                Modifier.width(44.dp).aspectRatio(DsBoxArtAspectRatio).clip(MaterialTheme.shapes.extraSmall),
                contentAlignment = Alignment.Center,
            ) {
                GameArt(entry.title, art.icon, Modifier.fillMaxSize(),
                    coverUrl = art.coverUrl, raIconUrl = art.raIconUrl, loading = art.resolving)
            }
            Column(Modifier.weight(1f).padding(start = Spacing.m)) {
                Text(
                    text = entry.title,
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.titleLargeEmphasized,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(uiContext.getString(R.string.library_platform_profile, RomLibrary.platformLabel(uiContext, platform), profile))
                        if (stats.playTimeMs >= 60_000L) append(uiContext.getString(R.string.detail_suffix, RomLibrary.formatPlayTime(uiContext, stats.playTimeMs)))
                    },
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            }
            Box(
                Modifier.size(48.dp).clip(CircleShape).clickable {
                    onToggleFavorite(); isFavorite = !isFavorite
                },
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = if (isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = uiContext.getString(R.string.common_favorite),
                    tint = if (isFavorite) FavoriteStar else scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
            }
        }
        SeedlessRowSeparator()
        Column(Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s)) {
            DetailAction(
                icon = Icons.Rounded.PlayArrow,
                primary = true,
                title = uiContext.getString(R.string.library_start_game),
                desc = uiContext.getString(R.string.library_start_a_new_game_from_the_beginning),
                onClick = onPlayNew,
            )
            if (platform == RomLibrary.Platform.DS) DetailAction(
                icon = Icons.Rounded.PlayArrow,
                title = uiContext.getString(R.string.phantom_title),
                desc = uiContext.getString(R.string.phantom_action_description),
                onClick = {
                    onDismiss()
                    ctx.startActivity(android.content.Intent(ctx, PhantomActivity::class.java)
                        .setData(entry.uri).putExtra(PhantomActivity.ROM_NAME, entry.name))
                },
            )
            DetailAction(
                icon = Icons.Rounded.Tune,
                title = uiContext.getString(R.string.common_game_settings),
                desc = uiContext.getString(R.string.library_config_for_this_game_only),
                onClick = onSettings,
            )
            DetailAction(
                icon = Icons.Rounded.AddToHomeScreen,
                title = uiContext.getString(R.string.library_create_shortcut),
                desc = uiContext.getString(R.string.library_add_this_game_to_the_home_screen),
                onClick = { RomLibrary.createShortcut(ctx, entry); onDismiss() },
            )
        }
    }
}

@Composable
private fun DetailAction(
    icon: ImageVector,
    primary: Boolean = false,
    title: String,
    desc: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    SeedlessRow(minHeight = 56.dp, onClick = onClick, modifier = Modifier.padding(vertical = Spacing.xs)) {
        Box(
            Modifier
                .size(40.dp)
                .clip(MaterialTheme.shapes.small)
                .background(if (primary) scheme.primaryContainer else scheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                icon, null,
                tint = if (primary) scheme.primary else scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                text = title,
                color = scheme.onSurface,
                style = if (primary) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.titleSmall,
            )
            Text(
                text = desc,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}

@Composable
private fun ProfilesDialog(onDismiss: () -> Unit, onChanged: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val ctx = LocalContext.current
    var tick by remember { mutableIntStateOf(0) }
    val profiles = remember(tick) { Profiles.list(ctx) }
    val current = remember(tick) { Profiles.current(ctx) }
    var newName by remember { mutableStateOf("") }
    var confirmDelete by remember { mutableStateOf<String?>(null) }
    val trimmed = newName.trim()
    val nameError = when {
        trimmed.isEmpty() -> null
        trimmed.length > 20 -> uiContext.getString(R.string.library_max_20_characters)
        (trimmed.equals(Profiles.DEFAULT, ignoreCase = true) || trimmed.equals(uiContext.getString(R.string.profile_default), ignoreCase = true)) -> uiContext.getString(R.string.library_reserved_name)
        profiles.any { it.equals(trimmed, ignoreCase = true) } -> uiContext.getString(R.string.library_already_exists)
        else -> null
    }
    val canCreate = trimmed.isNotEmpty() && nameError == null

    SeedlessDialog(onDismiss = onDismiss, width = 340.dp) {
        Text(
            text = uiContext.getString(R.string.library_user_profile),
            color = scheme.onSurface,
            style = MaterialTheme.typography.headlineSmallEmphasized,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.xl, bottom = Spacing.m),
        )
        Column(Modifier.padding(horizontal = Spacing.m)) {
            profiles.forEach { name ->
                SeedlessRow(
                    modifier = Modifier.padding(vertical = Spacing.xs),
                    selected = name == current,
                    onClick = { Profiles.switch(ctx, name); tick++; onChanged() },
                ) {
                    Box(
                        Modifier.size(20.dp).clip(CircleShape)
                            .border(2.dp, if (name == current) scheme.secondary else scheme.outline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (name == current) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(scheme.secondary))
                        }
                    }
                    Text(
                        text = if (name == Profiles.DEFAULT) uiContext.getString(R.string.profile_default) else name,
                        color = if (name == current) scheme.onSurface else scheme.onSurfaceVariant,
                        style = if (name == current) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f).padding(start = Spacing.m),
                    )
                    if (name != Profiles.DEFAULT) {
                        Box(
                            Modifier.size(48.dp).clip(CircleShape).clickable { confirmDelete = name },
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Rounded.Delete, uiContext.getString(R.string.common_delete), tint = scheme.error, modifier = Modifier.size(20.dp)) }
                    }
                }
            }
            Row(
                verticalAlignment = Alignment.Top,
                modifier = Modifier.fillMaxWidth().padding(top = Spacing.m),
            ) {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    modifier = Modifier.weight(1f),
                    label = { Text(uiContext.getString(R.string.library_new_profile)) },
                    singleLine = true,
                    isError = nameError != null,
                    supportingText = nameError?.let { { Text(it, style = MaterialTheme.typography.bodySmall) } },
                    shape = MaterialTheme.shapes.small,
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = scheme.surfaceContainerHigh,
                        unfocusedContainerColor = scheme.surfaceContainerHigh,
                        errorContainerColor = scheme.surfaceContainerHigh,
                        focusedIndicatorColor = scheme.primary,
                        unfocusedIndicatorColor = scheme.outlineVariant,
                        errorIndicatorColor = scheme.error,
                    ),
                )
                Spacer(Modifier.width(Spacing.s))
                SeedlessButton(
                    text = uiContext.getString(R.string.library_create),
                    accent = scheme.primary,
                    enabled = canCreate,
                    modifier = Modifier.padding(top = Spacing.xs),
                    onClick = { Profiles.create(ctx, trimmed); newName = ""; tick++; onChanged() },
                )
            }
            Text(
                text = uiContext.getString(R.string.library_each_profile_keeps_its_own_settings_and_key),
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(start = Spacing.xs, top = Spacing.s, bottom = Spacing.l),
            )
        }
    }

    confirmDelete?.let { name ->
        SeedlessConfirmDialog(
            title = uiContext.getString(R.string.library_delete_the_profile, name),
            message = uiContext.getString(R.string.library_this_removes_its_settings_and_key_mappings_it),
            confirmLabel = uiContext.getString(R.string.common_delete),
            onConfirm = { Profiles.delete(ctx, name); tick++; onChanged(); confirmDelete = null },
            onDismiss = { confirmDelete = null },
        )
    }
}

@Composable
private fun EmptyLibrary(onAddFolder: () -> Unit, onOpenSingle: () -> Unit, modifier: Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Column(modifier.padding(Spacing.xl), Arrangement.Center, Alignment.CenterHorizontally) {
        Text(
            text = uiContext.getString(R.string.library_your_library_is_empty),
            color = scheme.onSurface,
            style = MaterialTheme.typography.headlineMediumEmphasized,
        )
        Text(
            text = uiContext.getString(R.string.library_add_a_folder_with_nds_roms_or_open_one_directly),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = Spacing.s, bottom = Spacing.xl),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
            SeedlessButton(uiContext.getString(R.string.library_add_folder), scheme.primary, icon = Icons.Rounded.CreateNewFolder, onClick = onAddFolder, height = 64.dp)
            SeedlessButton(uiContext.getString(R.string.library_open_rom), scheme.surfaceContainerHigh, icon = Icons.Rounded.Add, onClick = onOpenSingle, height = 64.dp)
        }
    }
}
