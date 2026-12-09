package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.border
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.runtime.setValue
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Leaderboard
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.seedlessds.app.ra.RaAchievement
import com.seedlessds.app.ra.RaBucket
import com.seedlessds.app.ra.RaChallenge
import com.seedlessds.app.ra.RaMastery
import com.seedlessds.app.ra.RetroAchievements

@Composable
fun AchievementsScreen(onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val buckets by RetroAchievements.achievements
    val loading by RetroAchievements.achLoading
    val loggedIn by RetroAchievements.loggedIn
    val title by RetroAchievements.gameTitle
    val total by RetroAchievements.achTotal
    val unlocked by RetroAchievements.achUnlocked
    val score by RetroAchievements.score
    val listState = rememberLazyListState()

    var detail by remember { androidx.compose.runtime.mutableStateOf<RaAchievement?>(null) }

    BackHandler { if (detail != null) detail = null else onBack() }
    LaunchedEffect(Unit) { RetroAchievements.refreshAchievements() }

    detail?.let { AchievementDetailDialog(it) { detail = null } }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { ExternalInfoBus.clear() } }

    val flat = remember(buckets) { buckets.flatMap { it.achievements } }
    var cursorScrollKey by remember { androidx.compose.runtime.mutableIntStateOf(0) }
    androidx.compose.runtime.LaunchedEffect(cursorScrollKey) {
        var pos = 0
        var seen = 0
        for (b in buckets) {
            pos++
            if (cursorScrollKey < seen + b.achievements.size) { pos += cursorScrollKey - seen; break }
            seen += b.achievements.size
            pos += b.achievements.size
        }
        runCatching { listState.animateScrollToItem(pos) }
    }
    val cursor = rememberMenuCursor(
        count = flat.size,
        onAccept = { i -> flat.getOrNull(i)?.let { detail = it } },
        onCancel = { if (detail != null) detail = null else onBack() },
    )
    androidx.compose.runtime.LaunchedEffect(cursor.index) { cursorScrollKey = cursor.index }

    SeedlessRailScaffold(
        onBack = onBack,
        acceptLabel = uiContext.getString(R.string.common_view),
        header = {
            Column(Modifier.weight(1f)) {
                Text(
                    text = uiContext.getString(R.string.common_achievements),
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
            if (title != null) SummaryChip(unlocked, total, score)
            SeedlessHeaderAction(
                icon = Icons.Rounded.Refresh,
                contentDescription = uiContext.getString(R.string.common_refresh),
                onClick = { RetroAchievements.refreshAchievements() },
            )
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            when {
                !loggedIn -> EmptyMsg(uiContext.getString(R.string.achievements_sign_in_at_settings_retroachievements_to_see))
                loading && buckets.isEmpty() -> Box(Modifier.fillMaxSize(), Alignment.Center) {
                    CircularProgressIndicator()
                }
                buckets.isEmpty() -> EmptyMsg(
                    if (title == null) uiContext.getString(R.string.achievements_this_game_isn_t_identified_in_retroachievements)
                    else uiContext.getString(R.string.achievements_this_game_has_no_achievements)
                )
                else -> LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 760.dp)
                        .fillMaxSize()
                        .align(Alignment.TopCenter)
                        .verticalScrollbar(listState, scheme.outline),
                    contentPadding = PaddingValues(start = Spacing.l, top = Spacing.xs, end = Spacing.l, bottom = Spacing.xl),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                ) {
                    buckets.forEach { bucket ->
                        item(key = "h-${bucket.type}") { BucketHeader(bucket) }
                        itemsIndexed(
                            bucket.achievements,
                            key = { _, a -> "a-${a.id}" },
                        ) { index, a ->
                            val flatIndex = flat.indexOf(a)
                            AchievementRow(
                                a = a,
                                shape = ListItemDefaults.segmentedShapes(index, bucket.achievements.size).shape,
                                selected = flatIndex == cursor.index,
                                onFocused = { pushAchievementToExternal(uiContext, a) },
                                modifier = Modifier.animateItem(
                                    fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                    placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                                    fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
                                ),
                            ) {
                                cursor.select(flatIndex)
                                detail = a
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryChip(unlocked: Int, total: Int, score: Int) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.End,
        modifier = Modifier.padding(end = Spacing.s),
    ) {
        Text(
            text = uiContext.getString(R.string.achievement_count_ratio, unlocked, total),
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleMediumEmphasized.copy(fontFeatureSettings = "tnum"),
        )
        Text(
            text = uiContext.getString(R.string.common_pts, score),
            color = scheme.tertiary,
            style = MaterialTheme.typography.labelSmallEmphasized.copy(fontFeatureSettings = "tnum"),
        )
    }
}

@Composable
private fun BucketHeader(bucket: RaBucket) =
    run {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    SeedlessSectionLabel(uiContext.getString(R.string.label_with_count, bucket.label, bucket.achievements.size), Modifier.fillMaxWidth())
}

@Composable
private fun AchievementRow(
    a: RaAchievement,
    shape: Shape,
    selected: Boolean,
    onFocused: (RaAchievement) -> Unit,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val focused = selected
    LaunchedEffect(focused) { if (focused) onFocused(a) }
    val rowBg by animateColorAsState(
        targetValue = when {
            focused -> scheme.surfaceContainerHigh
            a.unlocked -> scheme.tertiaryContainer
            else -> scheme.surfaceContainerLow
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "achievement-row-bg",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(rowBg)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = if (focused) scheme.primary else scheme.outlineVariant,
                shape = shape,
            )
            .clickable(onClick = onClick)
            .padding(Spacing.m),
    ) {
        Badge(a.badgeUrl, 48.dp)
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                text = a.title.ifBlank { uiContext.getString(R.string.unknown_symbol) },
                color = if (a.unlocked && !focused) scheme.onTertiaryContainer else scheme.onSurface,
                style = MaterialTheme.typography.titleSmallEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = a.description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
            )
            if (!a.unlocked && a.percent in 1..99) {
                Spacer(Modifier.size(Spacing.s))
                LinearProgressIndicator(
                    progress = { a.percent / 100f },
                    color = scheme.tertiary,
                    trackColor = scheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                )
                Text(
                    text = a.progress ?: uiContext.getString(R.string.progress_percentage, a.percent),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            }
        }
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(start = Spacing.s),
        ) {
            Icon(
                imageVector = if (a.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                contentDescription = null,
                tint = if (a.unlocked) scheme.tertiary else scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
            Text(
                text = uiContext.getString(R.string.number_value, a.points),
                color = if (a.unlocked && !focused) scheme.onTertiaryContainer else scheme.tertiary,
                style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

private fun pushAchievementToExternal(uiContext: android.content.Context, a: RaAchievement) {
    ExternalInfoBus.show {
        ExternalAchievementInfo(
            title = a.title,
            description = a.description,
            badgeUrl = a.badgeUrl,
            unlocked = a.unlocked,
            points = a.points,
            progress = if (!a.unlocked && a.percent in 1..99) (a.progress ?: uiContext.getString(R.string.progress_percentage, a.percent)) else null,
        )
    }
}

@Composable
private fun AchievementDetailDialog(a: RaAchievement, onDismiss: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    SeedlessDialog(onDismiss = onDismiss, width = 380.dp) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        ) {
            Badge(a.badgeUrl, 76.dp)
            Spacer(Modifier.size(Spacing.m))
            Text(
                text = a.title.ifBlank { uiContext.getString(R.string.unknown_symbol) },
                color = scheme.onSurface,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Text(
                text = a.description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.s),
            )
            Spacer(Modifier.size(Spacing.m))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            ) {
                Icon(
                    imageVector = if (a.unlocked) Icons.Rounded.CheckCircle else Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = if (a.unlocked) scheme.tertiary else scheme.onSurfaceVariant,
                    modifier = Modifier.size(20.dp),
                )
                Text(
                    text = if (a.unlocked) uiContext.getString(R.string.achievements_unlocked) else uiContext.getString(R.string.achievements_locked),
                    color = if (a.unlocked) scheme.tertiary else scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                )
                Text(
                    text = uiContext.getString(R.string.common_pts_2, a.points),
                    color = scheme.tertiary,
                    style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFeatureSettings = "tnum"),
                )
            }
            if (!a.unlocked && a.percent in 1..99) {
                Spacer(Modifier.size(Spacing.m))
                LinearProgressIndicator(
                    progress = { a.percent / 100f },
                    color = scheme.tertiary,
                    trackColor = scheme.surfaceContainerHighest,
                    modifier = Modifier.fillMaxWidth().height(5.dp).clip(CircleShape),
                )
                Text(
                    text = a.progress ?: uiContext.getString(R.string.progress_percentage, a.percent),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.padding(top = Spacing.s),
                )
            }
            Spacer(Modifier.size(Spacing.l))
            SeedlessButton(uiContext.getString(R.string.common_close), scheme.surfaceContainerHigh, onDismiss, fillWidth = true)
        }
    }
}

@Composable
private fun Badge(url: String?, size: androidx.compose.ui.unit.Dp) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.extraSmall
    if (url.isNullOrBlank()) {
        Box(
            Modifier.size(size).clip(shape).background(scheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Rounded.EmojiEvents, null,
                tint = scheme.onSurfaceVariant, modifier = Modifier.size(size * 0.5f),
            )
        }
    } else {
        AsyncImage(
            model = url,
            contentDescription = null,
            modifier = Modifier.size(size).clip(shape),
        )
    }
}

@Composable
private fun EmptyMsg(msg: String) {
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().padding(Spacing.xxl), Alignment.Center) {
        Text(
            text = msg,
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.widthIn(max = 420.dp),
        )
    }
}

@Composable
private fun RaCard(
    iconUrl: String?,
    iconShape: Shape,
    eyebrowIcon: ImageVector,
    eyebrow: String,
    title: String,
    subtitle: String,
    subtitleLines: Int = 1,
    fallbackIcon: ImageVector = Icons.Rounded.EmojiEvents,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    Box(
        Modifier.padding(Spacing.m).widthIn(max = 400.dp)
            .shadow(10.dp, shape)
            .background(scheme.surfaceContainerHighest, shape)
            .border(1.dp, scheme.tertiary, shape)
    ) {
        Row(Modifier.padding(Spacing.m), verticalAlignment = Alignment.CenterVertically) {
            if (iconUrl.isNullOrBlank()) {
                Box(Modifier.size(48.dp).clip(iconShape).background(scheme.tertiaryContainer), Alignment.Center) {
                    Icon(fallbackIcon, null, tint = scheme.onTertiaryContainer, modifier = Modifier.size(26.dp))
                }
            } else {
                AsyncImage(model = iconUrl, contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(iconShape))
            }
            Column(Modifier.padding(start = Spacing.m)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(eyebrowIcon, null, tint = scheme.tertiary, modifier = Modifier.size(16.dp))
                    Text(
                        text = eyebrow,
                        color = scheme.tertiary,
                        style = MaterialTheme.typography.labelSmallEmphasized.copy(fontFeatureSettings = "tnum"),
                        modifier = Modifier.padding(start = Spacing.s),
                    )
                }
                Text(
                    text = title,
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = Spacing.xs),
                )
                if (subtitle.isNotBlank()) Text(
                    text = subtitle,
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = subtitleLines,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun RaUnlockOverlay(modifier: Modifier = Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val unlock by RetroAchievements.lastUnlock
    LaunchedEffect(unlock?.id) {
        if (unlock != null) { kotlinx.coroutines.delay(4500); RetroAchievements.consumeUnlock() }
    }
    AnimatedVisibility(
        visible = unlock != null,
        enter = slideInVertically { -it } + fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = slideOutVertically { -it } + fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier
    ) {
        val u = unlock ?: return@AnimatedVisibility
        RaCard(
            iconUrl = u.badgeUrl, iconShape = MaterialTheme.shapes.extraSmall,
            eyebrowIcon = Icons.Rounded.EmojiEvents,
            eyebrow = if (u.points > 0) uiContext.getString(R.string.achievements_achievement_unlocked, u.points) else uiContext.getString(R.string.achievements_achievement_unlocked_2),
            title = u.title, subtitle = u.description, subtitleLines = 2,
        )
    }
}

@Composable
fun RaRichPresenceBar(modifier: Modifier = Modifier) {
    val rp by RetroAchievements.richPresence
    val text = rp
    val scheme = MaterialTheme.colorScheme
    if (!text.isNullOrBlank()) Box(modifier.background(scheme.inverseSurface, MaterialTheme.shapes.extraSmall)) {
        Text(
            text = text,
            color = scheme.inverseOnSurface,
            style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = Spacing.s, vertical = Spacing.xs).widthIn(max = 280.dp),
        )
    }
}

@Composable
fun RaChallengeIndicators(modifier: Modifier = Modifier) {
    val challenges = RetroAchievements.challenges
    if (challenges.isEmpty()) return
    Row(modifier, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        challenges.entries.sortedBy { it.key }.take(8).forEach { (id, ch) ->
            key(id) { ChallengeBadge(id, ch) }
        }
    }
}

@Composable
private fun ChallengeBadge(id: Int, ch: RaChallenge) {
    LaunchedEffect(ch.phase) {
        if (ch.phase != 0) { kotlinx.coroutines.delay(1600); RetroAchievements.clearChallenge(id) }
    }
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.small
    val ring by animateColorAsState(
        when (ch.phase) {
            1 -> scheme.tertiary
            2 -> scheme.error
            else -> scheme.inverseOnSurface
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "ra-challenge-ring"
    )
    Box(
        Modifier
            .size(40.dp)
            .clip(shape)
            .background(scheme.inverseSurface)
            .border(2.dp, ring, shape)
            .padding(Spacing.xs),
        contentAlignment = Alignment.Center
    ) {
        Badge(ch.badgeUrl, 34.dp)
    }
}

@Composable
private fun RaCompactIndicator(iconUrl: String?, value: String, bold: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    var faded by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(3000)
        faded = true
    }
    val container by animateColorAsState(
        targetValue = if (faded) scheme.surfaceContainerLowest else scheme.surfaceContainerHigh,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "ra-indicator-container",
    )
    val content by animateColorAsState(
        targetValue = if (faded) scheme.onSurfaceVariant else scheme.onSurface,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "ra-indicator-content",
    )
    Surface(shape = MaterialTheme.shapes.extraSmall, color = container, shadowElevation = 4.dp) {
        Row(Modifier.padding(Spacing.xs), verticalAlignment = Alignment.CenterVertically) {
            Badge(iconUrl, 20.dp)
            Text(
                text = value,
                color = content,
                style = (if (bold) MaterialTheme.typography.labelMediumEmphasized else MaterialTheme.typography.labelMedium)
                    .copy(fontFeatureSettings = "tnum"),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = Spacing.xs).widthIn(max = 200.dp),
            )
        }
    }
}

@Composable
fun RaProgressPopup(modifier: Modifier = Modifier) {
    val prog by RetroAchievements.progressPopup
    AnimatedVisibility(
        visible = prog != null,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier
    ) {
        val p = prog ?: return@AnimatedVisibility
        RaCompactIndicator(p.badgeUrl, p.progress)
    }
}

@Composable
fun RaWelcomeOverlay(modifier: Modifier = Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val nonce by RetroAchievements.welcomeNonce
    val username by RetroAchievements.username
    val avatar by RetroAchievements.userAvatar
    val score by RetroAchievements.score
    val title by RetroAchievements.gameTitle
    val gameIcon by RetroAchievements.gameIconUrl
    val total by RetroAchievements.achTotal
    val unlocked by RetroAchievements.achUnlocked

    val phaseState = remember { androidx.compose.runtime.mutableIntStateOf(-1) }
    LaunchedEffect(nonce) {
        if (nonce > 0 && username != null && title != null) {
            phaseState.intValue = 0
            kotlinx.coroutines.delay(2600)
            phaseState.intValue = 1
            kotlinx.coroutines.delay(4800)
            phaseState.intValue = -1
        }
    }
    AnimatedVisibility(
        visible = phaseState.intValue >= 0,
        enter = slideInVertically { -it } + fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = slideOutVertically { -it } + fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier
    ) {
        Crossfade(targetState = phaseState.intValue.coerceAtLeast(0), animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(), label = "ra-welcome") { p ->
            if (p == 0) RaCard(
                iconUrl = avatar, iconShape = CircleShape,
                eyebrowIcon = Icons.Rounded.EmojiEvents, eyebrow = uiContext.getString(R.string.common_retroachievements),
                title = uiContext.getString(R.string.achievements_welcome, username ?: uiContext.getString(R.string.achievements_player)),
                subtitle = if (score > 0) uiContext.resources.getQuantityString(R.plurals.achievements_points_casual, score, score) else uiContext.getString(R.string.achievements_casual_mode),
            )
            else RaCard(
                iconUrl = gameIcon, iconShape = MaterialTheme.shapes.extraSmall,
                eyebrowIcon = Icons.Rounded.SportsEsports, eyebrow = uiContext.getString(R.string.achievements_now_playing),
                title = title ?: "",
                subtitle = uiContext.resources.getQuantityString(R.plurals.achievements_achievements_casual, total, unlocked, total),
            )
        }
    }
}

@Composable
fun RaMasteryOverlay(modifier: Modifier = Modifier) {
    val mastery by RetroAchievements.masteryPopup
    LaunchedEffect(mastery?.nonce) {
        val m = mastery
        if (m != null) { kotlinx.coroutines.delay(6500); RetroAchievements.clearMastery(m.nonce) }
    }
    AnimatedVisibility(
        visible = mastery != null,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            scaleIn(initialScale = 0.85f, animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            scaleOut(targetScale = 0.9f, animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        modifier = modifier
    ) {
        MasteryCard(mastery ?: return@AnimatedVisibility)
    }
}

@Composable
private fun MasteryCard(m: RaMastery) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.largeIncreased
    Box(
        Modifier.padding(Spacing.l).widthIn(max = 420.dp)
            .shadow(16.dp, shape).background(scheme.surfaceContainerHighest, shape)
            .border(2.dp, scheme.tertiary, shape)
    ) {
        Column(
            Modifier.padding(horizontal = Spacing.xl, vertical = Spacing.l),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.WorkspacePremium, null, tint = scheme.tertiary, modifier = Modifier.size(20.dp))
                Text(
                    text = if (m.isSubset) uiContext.getString(R.string.achievements_subset_completed) else uiContext.getString(R.string.achievements_game_completed),
                    color = scheme.tertiary,
                    style = MaterialTheme.typography.labelMediumEmphasized,
                    modifier = Modifier.padding(start = Spacing.s),
                )
            }
            Spacer(Modifier.size(Spacing.m))
            if (m.iconUrl.isNullOrBlank())
                Box(Modifier.size(76.dp).clip(MaterialTheme.shapes.small).background(scheme.tertiaryContainer),
                    Alignment.Center) { Icon(Icons.Rounded.WorkspacePremium, null, tint = scheme.onTertiaryContainer, modifier = Modifier.size(42.dp)) }
            else
                AsyncImage(model = m.iconUrl, contentDescription = null,
                    modifier = Modifier.size(76.dp).clip(MaterialTheme.shapes.small))
            Spacer(Modifier.size(Spacing.m))
            Text(
                text = m.title,
                color = scheme.onSurface,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Text(
                text = if (m.isSubset) uiContext.getString(R.string.achievements_all_achievements_earned_casual)
                    else uiContext.resources.getQuantityString(R.plurals.achievements_all_achievements_earned_casual_2, m.count, m.count),
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium.copy(fontFeatureSettings = "tnum"),
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable
fun RaLeaderboardTrackers(modifier: Modifier = Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val trackers = RetroAchievements.trackers
    val gameIcon by RetroAchievements.gameIconUrl
    if (trackers.isEmpty()) return
    Column(modifier, verticalArrangement = Arrangement.spacedBy(4.dp)) {
        trackers.entries.sortedBy { it.key }.take(4).forEach { (id, display) ->
            key(id) { RaCompactIndicator(gameIcon, display.ifBlank { uiContext.getString(R.string.common_not_available) }, bold = true) }
        }
    }
}

@Composable
fun RaScoreboardPopup(modifier: Modifier = Modifier) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val sb by RetroAchievements.scoreboard
    LaunchedEffect(sb?.lbId, sb?.submitted) {
        if (sb != null) { kotlinx.coroutines.delay(6000); RetroAchievements.clearScoreboard() }
    }
    AnimatedVisibility(
        visible = sb != null,
        enter = slideInVertically { it } + fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = slideOutVertically { it } + fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier
    ) {
        val s = sb ?: return@AnimatedVisibility
        RaCard(
            iconUrl = null, iconShape = MaterialTheme.shapes.extraSmall,
            eyebrowIcon = Icons.Rounded.Leaderboard, eyebrow = uiContext.getString(R.string.achievements_leaderboard),
            title = s.title.ifBlank { uiContext.getString(R.string.achievements_result_submitted) },
            subtitle = uiContext.getString(R.string.achievements_rank_of, s.rank, s.total, s.submitted),
            fallbackIcon = Icons.Rounded.Leaderboard,
        )
    }
}

@Composable
fun RaLbToast(modifier: Modifier = Modifier) {
    val msg by RetroAchievements.lbToast
    LaunchedEffect(msg) { if (msg != null) { kotlinx.coroutines.delay(2500); RetroAchievements.clearLbToast() } }
    AnimatedVisibility(
        visible = msg != null,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()),
        modifier = modifier,
    ) {
        val m = msg ?: return@AnimatedVisibility
        val scheme = MaterialTheme.colorScheme
        Box(Modifier.padding(Spacing.s).background(scheme.errorContainer, MaterialTheme.shapes.extraSmall)) {
            Text(
                text = m,
                color = scheme.onErrorContainer,
                style = MaterialTheme.typography.labelMediumEmphasized,
                modifier = Modifier.padding(horizontal = Spacing.m, vertical = Spacing.s),
            )
        }
    }
}
