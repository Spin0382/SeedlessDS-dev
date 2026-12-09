package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.seedlessds.app.ra.RaLbEntry
import com.seedlessds.app.ra.RaLeaderboard
import com.seedlessds.app.ra.RetroAchievements

@Composable
fun LeaderboardsScreen(onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val buckets by RetroAchievements.leaderboards
    val loading by RetroAchievements.lbLoading
    val loggedIn by RetroAchievements.loggedIn
    val title by RetroAchievements.gameTitle
    var openLb by remember { mutableStateOf<RaLeaderboard?>(null) }
    val listState = rememberLazyListState()

    BackHandler { if (openLb != null) openLb = null else onBack() }
    LaunchedEffect(Unit) { RetroAchievements.refreshLeaderboards() }

    val current = openLb
    if (current != null) { LeaderboardEntries(current) { openLb = null }; return }

    val scheme = MaterialTheme.colorScheme
    SeedlessRailScaffold(
        onBack = onBack,
        acceptLabel = uiContext.getString(R.string.common_view),
        header = {
            Column(Modifier.weight(1f)) {
                Text(
                    text = uiContext.getString(R.string.common_leaderboards),
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                )
                Text(
                    text = title ?: uiContext.getString(R.string.common_no_game_identified),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            SeedlessHeaderAction(
                icon = Icons.Rounded.Refresh,
                contentDescription = uiContext.getString(R.string.common_refresh),
                onClick = { RetroAchievements.refreshLeaderboards() },
            )
        },
    ) {
        val flat = remember(buckets) { buckets.flatMap { it.leaderboards } }
        val positions = remember(buckets) {
            val out = ArrayList<Int>()
            var pos = 0
            buckets.forEach { bucket ->
                pos++
                bucket.leaderboards.forEach { out.add(pos); pos++ }
            }
            out
        }
        val cursor = rememberMenuCursor(
            count = flat.size,
            onAccept = { i -> flat.getOrNull(i)?.let { openLb = it } },
            onCancel = onBack,
        )
        LaunchedEffect(cursor.index, positions) {
            positions.getOrNull(cursor.index)?.let { runCatching { listState.animateScrollToItem(it) } }
        }
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.widthIn(max = 760.dp).fillMaxSize().align(Alignment.TopCenter)) {
                if (loggedIn && buckets.isNotEmpty()) Row(
                    Modifier.fillMaxWidth().padding(start = Spacing.l, top = Spacing.s, end = Spacing.l, bottom = Spacing.xs),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Rounded.Info, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                    Text(
                        text = uiContext.getString(R.string.leaderboards_live_tracking_and_submission_require_hardcore),
                        color = scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(start = Spacing.s),
                    )
                }
                when {
                    !loggedIn -> LbEmpty(uiContext.getString(R.string.leaderboards_sign_in_at_settings_retroachievements_to_see))
                    loading && buckets.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    buckets.isEmpty() -> LbEmpty(
                        if (title == null) uiContext.getString(R.string.achievements_this_game_isn_t_identified_in_retroachievements)
                        else uiContext.getString(R.string.leaderboards_this_game_has_no_leaderboards)
                    )
                    else -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                            .verticalScrollbar(listState, scheme.outline),
                        contentPadding = PaddingValues(start = Spacing.l, top = Spacing.xs, end = Spacing.l, bottom = Spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                    ) {
                        buckets.forEach { bucket ->
                            item(key = "lh-${bucket.type}") {
                                SeedlessSectionLabel(
                                    uiContext.getString(R.string.label_with_count, bucket.label, bucket.leaderboards.size),
                                    Modifier.fillMaxWidth(),
                                )
                            }
                            itemsIndexed(bucket.leaderboards, key = { _, lb -> "l-${lb.id}" }) { index, lb ->
                                val i = flat.indexOf(lb)
                                LeaderboardRow(
                                    lb = lb,
                                    shape = ListItemDefaults.segmentedShapes(index, bucket.leaderboards.size).shape,
                                    selected = i == cursor.index,
                                    modifier = Modifier.animateItem(
                                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                        fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                    ),
                                ) {
                                    cursor.select(i)
                                    openLb = lb
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LeaderboardRow(
    lb: RaLeaderboard,
    shape: Shape,
    selected: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    SeedlessRow(
        modifier = modifier,
        minHeight = 56.dp,
        shape = shape,
        selected = selected,
        external = {
            ExternalSettingInfo(
                title = lb.title,
                description = lb.description.ifBlank { uiContext.getString(R.string.leaderboards_leaderboard) },
                crumb = uiContext.getString(R.string.common_leaderboards),
            )
        },
        onClick = onClick,
    ) {
        Icon(Icons.Rounded.Leaderboard, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                text = lb.title.ifBlank { uiContext.getString(R.string.unknown_symbol) },
                color = scheme.onSurface,
                style = MaterialTheme.typography.titleSmallEmphasized,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (lb.description.isNotBlank()) Text(
                text = lb.description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (lb.trackerValue.isNotBlank() && lb.state in 1..2) {
            Text(
                text = lb.trackerValue,
                color = scheme.onTertiaryContainer,
                style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFeatureSettings = "tnum"),
                modifier = Modifier
                    .padding(start = Spacing.s)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(scheme.tertiaryContainer)
                    .padding(horizontal = Spacing.s, vertical = Spacing.xs),
            )
        }
    }
}

@Composable
private fun LeaderboardEntries(lb: RaLeaderboard, onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val entries by RetroAchievements.lbEntries
    val loading by RetroAchievements.lbEntriesLoading
    val error by RetroAchievements.lbEntriesError
    var aroundMe by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    LaunchedEffect(lb.id, aroundMe) { RetroAchievements.fetchLbEntries(lb.id, lb.title, aroundUser = aroundMe) }

    val scheme = MaterialTheme.colorScheme
    SeedlessRailScaffold(
        onBack = onBack,
        header = {
            Column(Modifier.weight(1f)) {
                Text(
                    text = lb.title.ifBlank { uiContext.getString(R.string.leaderboards_leaderboard) },
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (lb.description.isNotBlank()) Text(
                    text = lb.description,
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        },
    ) {
        val cursor = rememberMenuCursor(
            count = entries.size,
            onAccept = { },
            onCancel = onBack,
            onTab = { aroundMe = !aroundMe },
        )
        LaunchedEffect(cursor.index, entries) {
            runCatching { listState.animateScrollToItem(cursor.index) }
        }
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.widthIn(max = 640.dp).fillMaxSize().align(Alignment.TopCenter)) {
                SeedlessSegmented(
                    options = listOf(uiContext.getString(R.string.common_top), uiContext.getString(R.string.leaderboards_around_me)),
                    selected = if (aroundMe) 1 else 0,
                    onSelect = { aroundMe = it == 1 },
                    modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.m),
                )
                when {
                    loading && entries.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                        CircularProgressIndicator()
                    }
                    error != null -> LbEmpty(
                        msg = error ?: uiContext.getString(R.string.common_couldn_t_load_entries),
                        isError = true,
                    )
                    entries.isEmpty() -> LbEmpty(uiContext.getString(R.string.leaderboards_no_entries_yet))
                    else -> LazyColumn(
                        state = listState,
                        modifier = Modifier.fillMaxSize()
                            .verticalScrollbar(listState, scheme.outline),
                        contentPadding = PaddingValues(start = Spacing.l, top = Spacing.xs, end = Spacing.l, bottom = Spacing.xl),
                        verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                    ) {
                        itemsIndexed(
                            entries,
                            key = { _, e -> "e-${e.rank}-${e.user}" },
                        ) { i, e ->
                            EntryRow(
                                e = e,
                                shape = ListItemDefaults.segmentedShapes(i, entries.size).shape,
                                selected = i == cursor.index,
                                modifier = Modifier.animateItem(
                                    fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                    placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                    fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                ),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EntryRow(e: RaLbEntry, shape: Shape, selected: Boolean, modifier: Modifier = Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    if (selected) {
        LaunchedEffect(e.rank, e.user) {
            ExternalInfoBus.show {
                ExternalSettingInfo(
                    title = uiContext.getString(R.string.leaderboard_rank_user, e.rank, e.user),
                    description = e.display,
                    crumb = uiContext.getString(R.string.leaderboards_leaderboard),
                )
            }
        }
    }
    val rowBg by animateColorAsState(
        targetValue = when {
            selected -> scheme.surfaceContainerHigh
            e.isYou -> scheme.tertiaryContainer
            else -> scheme.surfaceContainerLow
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "entry-row-bg",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(rowBg)
            .let {
                when {
                    selected -> it.border(2.dp, scheme.primary, shape)
                    e.isYou -> it.border(1.dp, scheme.tertiary, shape)
                    else -> it
                }
            }
            .padding(horizontal = Spacing.m, vertical = Spacing.s),
    ) {
        Text(
            text = uiContext.getString(R.string.leaderboard_rank, e.rank),
            color = if (e.isYou && !selected) scheme.onTertiaryContainer else if (e.isYou) scheme.tertiary else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFeatureSettings = "tnum"),
            modifier = Modifier.width(48.dp),
        )
        Avatar(e.avatarUrl, 32.dp)
        Text(
            text = e.user,
            color = if (e.isYou && !selected) scheme.onTertiaryContainer else scheme.onSurface,
            style = if (e.isYou) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = Spacing.m),
        )
        Text(
            text = e.display,
            color = if (e.isYou && !selected) scheme.onTertiaryContainer else if (e.isYou) scheme.tertiary else scheme.onSurface,
            style = MaterialTheme.typography.titleMediumEmphasized.copy(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun Avatar(url: String?, size: androidx.compose.ui.unit.Dp) {
    if (url.isNullOrBlank()) {
        val scheme = MaterialTheme.colorScheme
        Box(
            Modifier.size(size).clip(CircleShape).background(scheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Person, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(size * 0.6f))
        }
    } else {
        AsyncImage(model = url, contentDescription = null, modifier = Modifier.size(size).clip(CircleShape))
    }
}

@Composable
private fun LbEmpty(msg: String, isError: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().padding(Spacing.xxl), Alignment.Center) {
        Text(
            text = msg,
            color = if (isError) scheme.error else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )
    }
}
