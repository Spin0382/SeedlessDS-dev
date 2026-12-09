package com.seedlessds.app.emu

import android.view.KeyEvent
import android.os.Build
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.drawBehind
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharedFlow
import kotlin.math.cos
import kotlin.math.sin
import com.seedlessds.app.R

private const val PENDING_JOIN_MS = 15_000L

enum class MultiplayerPage { PERMISSION, HUB, CREATE, EDIT, LOBBY, JOIN, CONNECTING, DIRECT_FAIL, PROFILE }

class MultiplayerActions(
    val exit: () -> Unit,
    val launchRom: (LibraryGame) -> Unit,
    val launchFirmware: () -> Unit,
    val openBiosSettings: () -> Unit,
    val openWifiSettings: () -> Unit,
    val requestPermission: (() -> Unit) -> Unit,
    val permissionPrompted: () -> Boolean,
    val markPermissionPrompted: () -> Unit,
)

@Composable
fun MultiplayerScreen(viewModel: MultiplayerViewModel, pad: SharedFlow<Int>, actions: MultiplayerActions, pendingJoin: String? = null) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val room by viewModel.room.collectAsState()
    val status by viewModel.status.collectAsState()
    val initial = remember {
        val mode = status.optInt("mode")
        when {
            room != null || MultiplayerSession.active || mode == 1 || mode == 2 -> MultiplayerPage.LOBBY
            pendingJoin == null && viewModel.directSupported && !viewModel.directPermitted() && !actions.permissionPrompted() -> MultiplayerPage.PERMISSION
            else -> MultiplayerPage.HUB
        }
    }
    var page by rememberSaveable { mutableStateOf(initial) }
    var previous by rememberSaveable { mutableStateOf(MultiplayerPage.HUB) }
    fun go(next: MultiplayerPage) {
        previous = page
        page = next
    }

    fun join(nearby: MultiplayerViewModel.Nearby, fallback: MultiplayerPage) {
        go(MultiplayerPage.CONNECTING)
        viewModel.join(nearby) { ok ->
            page = when {
                ok -> MultiplayerPage.LOBBY
                viewModel.failure.value is MultiplayerViewModel.Failure.Direct -> MultiplayerPage.DIRECT_FAIL
                else -> fallback
            }
        }
    }

    var waiting by rememberSaveable { mutableStateOf(pendingJoin) }
    val nearby by viewModel.nearby.collectAsState()
    LaunchedEffect(nearby, waiting, page) {
        val key = waiting ?: return@LaunchedEffect
        if (page != MultiplayerPage.HUB) return@LaunchedEffect
        nearby.firstOrNull { it.key == key }?.let {
            waiting = null
            join(it, MultiplayerPage.HUB)
        }
    }
    LaunchedEffect(waiting) {
        if (waiting != null) {
            delay(PENDING_JOIN_MS)
            waiting = null
        }
    }
    LaunchedEffect(Unit) {
        lifecycleOwner.lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            viewModel.refresh()
            while (true) {
                viewModel.poll()
                delay(1000)
            }
        }
    }
    val searching = page == MultiplayerPage.HUB || page == MultiplayerPage.JOIN
    DisposableEffect(searching, lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START && searching && room == null) viewModel.search()
            if (event == Lifecycle.Event.ON_STOP) viewModel.stopSearch()
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        if (searching && room == null && lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) viewModel.search()
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            if (searching) viewModel.stopSearch()
        }
    }

    LaunchedEffect(page) { viewModel.page.value = page }
    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).statusBarsPadding().navigationBarsPadding()) {
        val wide = maxWidth >= 800.dp && maxWidth / maxHeight > 1.5f
        when (page) {
            MultiplayerPage.PERMISSION -> MultiplayerPermission(
                onContinue = {
                    actions.markPermissionPrompted()
                    actions.requestPermission { go(MultiplayerPage.HUB) }
                },
                onSkip = {
                    actions.markPermissionPrompted()
                    go(MultiplayerPage.HUB)
                },
                onBack = actions.exit,
            )
            MultiplayerPage.HUB -> MultiplayerHub(
                viewModel = viewModel,
                pad = pad,
                onCreate = { go(MultiplayerPage.CREATE) },
                onCode = {
                    if (!viewModel.directSupported) viewModel.directUnavailable()
                    else actions.requestPermission {
                        if (viewModel.directPermitted()) {
                            viewModel.dismissFailure()
                            viewModel.search()
                            go(MultiplayerPage.JOIN)
                        } else viewModel.permissionDenied()
                    }
                },
                onProfile = { go(MultiplayerPage.PROFILE) },
                onJoin = { join(it, MultiplayerPage.HUB) },
                onBack = actions.exit,
            )
            MultiplayerPage.CREATE, MultiplayerPage.EDIT -> MultiplayerCreate(
                viewModel = viewModel,
                wide = wide,
                pad = pad,
                editing = page == MultiplayerPage.EDIT,
                onBios = actions.openBiosSettings,
                requestPermission = actions.requestPermission,
                onDone = { go(MultiplayerPage.LOBBY) },
                onBack = { page = if (page == MultiplayerPage.EDIT) MultiplayerPage.LOBBY else MultiplayerPage.HUB },
            )
            MultiplayerPage.LOBBY -> MultiplayerLobby(
                viewModel = viewModel,
                wide = wide,
                pad = pad,
                actions = actions,
                onEdit = { go(MultiplayerPage.EDIT) },
                onProfile = { go(MultiplayerPage.PROFILE) },
                onClosed = { page = MultiplayerPage.HUB },
            )
            MultiplayerPage.JOIN -> MultiplayerJoin(
                viewModel = viewModel,
                wide = wide,
                pad = pad,
                onJoin = { join(it, MultiplayerPage.JOIN) },
                onBack = { page = MultiplayerPage.HUB },
            )
            MultiplayerPage.CONNECTING -> MultiplayerConnecting(viewModel = viewModel, onCancel = { page = MultiplayerPage.HUB })
            MultiplayerPage.DIRECT_FAIL -> MultiplayerDirectFail(
                viewModel = viewModel,
                pad = pad,
                onRetry = {
                    viewModel.dismissFailure()
                    join(it, MultiplayerPage.HUB)
                },
                onOpenWifi = actions.openWifiSettings,
                onBack = {
                    viewModel.dismissFailure()
                    page = MultiplayerPage.HUB
                },
            )
            MultiplayerPage.PROFILE -> MultiplayerProfileScreen(
                viewModel = viewModel,
                pad = pad,
                onBack = { page = previous.takeIf { it != MultiplayerPage.PROFILE } ?: MultiplayerPage.HUB },
            )
        }
    }
}

@Composable
fun MultiplayerPermission(onContinue: () -> Unit, onSkip: () -> Unit, onBack: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val compact = compactMultiplayerLayout()
    val focus = remember { FocusRequester() }
    BackHandler { onSkip() }
    LaunchedEffect(compact) { runCatching { focus.requestFocus() } }
    val radar: @Composable (Modifier) -> Unit = { modifier ->
        Box(modifier.panel(), contentAlignment = Alignment.Center) {
            Waves(Modifier.size(if (compact) 116.dp else 220.dp), compact)
            Mono(stringResource(R.string.mp_perm_radar), Modifier.align(Alignment.BottomCenter).padding(bottom = 8.dp), size = 10.sp)
        }
    }
    val explanation: @Composable (Modifier) -> Unit = { modifier ->
        Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val ask = stringResource(if (Build.VERSION.SDK_INT >= 33) R.string.mp_perm_nearby else R.string.mp_perm_location)
            Text(
                buildAnnotatedString {
                    val text = stringResource(R.string.mp_perm_body, ask)
                    val start = text.indexOf(ask)
                    append(text)
                    if (start >= 0) addStyle(SpanStyle(color = scheme.tertiary), start, start + ask.length)
                },
                color = scheme.onSurface, style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(bottom = 2.dp),
            )
            PermissionPoint(true, stringResource(R.string.mp_perm_find), stringResource(R.string.mp_perm_find_sub))
            PermissionPoint(true, stringResource(R.string.mp_perm_direct), stringResource(R.string.mp_perm_direct_sub))
            PermissionPoint(false, stringResource(R.string.mp_perm_private), stringResource(R.string.mp_perm_private_sub))
        }
    }
    val buttons: @Composable (Modifier) -> Unit = { modifier ->
        Row(modifier, horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
            PillButton(
                text = stringResource(R.string.mp_continue),
                onClick = onContinue,
                modifier = Modifier.weight(1.5f).focusRequester(focus),
                height = 50.dp,
            )
            MenuTile(onSkip, Modifier.weight(1f).heightIn(min = 50.dp)) {
                TileTitle(stringResource(R.string.mp_not_now), size = 15.sp)
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        MultiplayerHeader(stringResource(R.string.mp_perm_title), onBack = onBack) {
            Mono(stringResource(R.string.mp_first_time))
        }
        if (compact) {
            Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                explanation(Modifier.fillMaxWidth())
                radar(Modifier.fillMaxWidth().height(132.dp))
            }
            buttons(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp))
        } else {
            Row(Modifier.weight(1f).fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                radar(Modifier.width(236.dp).fillMaxHeight())
                Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    explanation(Modifier.weight(1f).verticalScroll(rememberScrollState()))
                    buttons(Modifier.fillMaxWidth())
                }
            }
        }
        MultiplayerFooter(compactContent = {
            Mono(stringResource(R.string.mp_direct_permission).uppercase(), size = 10.sp, spacing = 0.5.sp, lines = 2)
        }) {
            Hint("A", stringResource(R.string.mp_hint_choose))
            Hint("B", stringResource(R.string.multiplayer_back))
            Grow()
            Mono(stringResource(R.string.mp_direct_permission).uppercase(), size = 10.sp, spacing = 0.5.sp)
        }
    }
}

@Composable
private fun PermissionPoint(yes: Boolean, title: String, detail: String) {
    val scheme = MaterialTheme.colorScheme
    Row(
        Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).background(tileColor(false, false)).padding(horizontal = Spacing.m, vertical = Spacing.s),
        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
    ) {
        Mono(if (yes) "✓" else "✕", Modifier.width(18.dp).padding(top = 2.dp), color = if (yes) scheme.tertiary else scheme.onSurfaceVariant, size = 11.sp)
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(title, color = scheme.onSurface, style = MaterialTheme.typography.titleMediumEmphasized)
            Mono(detail.uppercase(), size = 10.sp, spacing = 0.5.sp, lines = Int.MAX_VALUE)
        }
    }
}

internal fun seatAngleDegrees(index: Int, count: Int): Float {
    if (count <= 1) return -90f
    val start = -160f
    val sweep = 140f
    return start + sweep * index.coerceIn(0, count - 1) / (count - 1)
}

internal fun seatOffset(index: Int, count: Int, radiusPx: Float): Offset {
    if (count <= 0 || radiusPx <= 0f) return Offset.Zero
    val angleRad = seatAngleDegrees(index, count) * (Math.PI / 180.0).toFloat()
    return Offset(cos(angleRad) * radiusPx, sin(angleRad) * radiusPx)
}

internal fun seatRadiusPx(containerPx: Float, seatPx: Float, paddingPx: Float): Float =
    ((containerPx - seatPx) / 2f - paddingPx).coerceAtLeast(0f)

@Composable
private fun Waves(modifier: Modifier, compact: Boolean = false) {
    val scheme = MaterialTheme.colorScheme
    val transition = rememberInfiniteTransition(label = "waves")
    val first by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(2400), RepeatMode.Restart), label = "first")
    val samples = listOf(
        MultiplayerProfile("Mara", "", 8, "diamond", 1, 1),
        MultiplayerProfile("Leo", "", 11, "bolt", 1, 1),
        MultiplayerProfile("Sofi", "", 5, "flower", 1, 1),
        MultiplayerProfile("", "", 2, "star", 1, 1),
    )
    val ringSize = if (compact) 104.dp else 220.dp
    val stillSize = if (compact) 78.dp else 150.dp
    val seatSize = if (compact) 34.dp else 56.dp
    val avatarSize = seatSize - if (compact) 10.dp else 14.dp
    val seatCount = 4
    val density = LocalDensity.current
    BoxWithConstraints(modifier, Alignment.Center) {
        val radiusPx = with(density) {
            seatRadiusPx(minOf(maxWidth, maxHeight).toPx(), seatSize.toPx(), 4.dp.toPx())
        }
        listOf(first, (first + 0.5f) % 1f).forEach { phase ->
            Box(Modifier.size(ringSize).scale(0.35f + phase * 0.65f).alpha(1f - phase).clip(CircleShape)
                .border(2.dp, scheme.tertiary, CircleShape))
        }
        Box(Modifier.size(stillSize).border(1.dp, scheme.outlineVariant, CircleShape))
        Box(Modifier.size(if (compact) 38.dp else 60.dp).clip(CircleShape).background(scheme.tertiaryContainer)
            .border(2.dp, scheme.tertiary, CircleShape), contentAlignment = Alignment.Center) {
            Icon(Icons.Filled.SportsEsports, null, tint = scheme.onTertiaryContainer,
                modifier = Modifier.size(if (compact) 20.dp else 32.dp))
        }
        (0 until seatCount).forEach { index ->
            val seat = seatOffset(index, seatCount, radiusPx)
            val seatModifier = Modifier.offset(x = with(density) { seat.x.toDp() }, y = with(density) { seat.y.toDp() })
            when (index) {
                0 -> Box(seatModifier.size(seatSize), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(seatSize).clip(CircleShape).border(3.dp, scheme.primary, CircleShape)
                        .padding(if (compact) 2.dp else 4.dp), contentAlignment = Alignment.Center) {
                        MultiplayerAvatar(samples[0], avatarSize)
                    }
                    Box(Modifier.align(Alignment.TopEnd).size(if (compact) 15.dp else 20.dp).clip(CircleShape)
                        .background(scheme.tertiary), contentAlignment = Alignment.Center) {
                        Icon(Icons.Filled.Check, null, tint = scheme.onTertiary,
                            modifier = Modifier.size(if (compact) 10.dp else 13.dp))
                    }
                }
                1 -> Box(seatModifier.size(seatSize), contentAlignment = Alignment.Center) {
                    Box(Modifier.size(seatSize).scale(0.55f + first * 0.9f).alpha(1f - first).clip(CircleShape)
                        .border(2.dp, scheme.tertiary, CircleShape))
                    Box(Modifier.size(seatSize).clip(CircleShape).border(3.dp, scheme.tertiary, CircleShape)
                        .padding(if (compact) 2.dp else 4.dp), contentAlignment = Alignment.Center) {
                        MultiplayerAvatar(samples[1], avatarSize)
                    }
                }
                else -> Box(seatModifier.size(seatSize).drawBehind {
                    val strokeWidth = 2.dp.toPx()
                    drawCircle(scheme.outline.copy(alpha = 0.55f), size.minDimension / 2 - strokeWidth / 2,
                        style = Stroke(strokeWidth, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx()))))
                }, contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.Add, null, tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(if (compact) 16.dp else 22.dp))
                }
            }
        }
    }
}

@Composable
fun multiplayerTitle(): AnnotatedString {
    val title = stringResource(R.string.multiplayer_title)
    val green = MaterialTheme.colorScheme.tertiary
    return buildAnnotatedString {
        if (title.startsWith("Multi") && title.length > 5) {
            append("Multi")
            withStyle(SpanStyle(color = green)) { append(title.substring(5)) }
        } else append(title)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MultiplayerHub(
    viewModel: MultiplayerViewModel,
    pad: SharedFlow<Int>,
    onCreate: () -> Unit,
    onCode: () -> Unit,
    onProfile: () -> Unit,
    onJoin: (MultiplayerViewModel.Nearby) -> Unit,
    onBack: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val compact = compactMultiplayerLayout()
    val profile by viewModel.profile.collectAsState()
    val nearby by viewModel.nearby.collectAsState()
    val failure by viewModel.failure.collectAsState()
    val library by viewModel.roms.collectAsState()
    val focus = remember { FocusRequester() }
    BackHandler { onBack() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    LaunchedEffect(pad) {
        pad.collect {
            when (it) {
                KeyEvent.KEYCODE_BUTTON_X -> onCreate()
                KeyEvent.KEYCODE_BUTTON_Y -> onCode()
                KeyEvent.KEYCODE_BUTTON_SELECT -> onProfile()
            }
        }
    }
    Column(Modifier.fillMaxSize()) {
        MultiplayerHeader(multiplayerTitle(), onBack = null, leading = { SeedlessLogo(width = 34.dp) }, trailingBesideTitle = compact) {
            if (compact) {
                Pressable(onClick = onProfile, modifier = Modifier.size(48.dp), shape = CircleShape, background = scheme.surfaceContainerHigh, border = null,
                    label = stringResource(R.string.mp_profile_cd, profile.nickname)) {
                    Box(Modifier.align(Alignment.Center).size(40.dp), contentAlignment = Alignment.Center) {
                        MultiplayerAvatar(profile, 40.dp)
                    }
                }
            } else {
                Pressable(onClick = onProfile, shape = CircleShape, background = scheme.surfaceContainerHigh, border = null,
                    label = stringResource(R.string.mp_profile_cd, profile.nickname)) {
                    Row(
                        Modifier.heightIn(min = 48.dp).padding(start = 5.dp, end = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Spacing.s),
                    ) {
                        MultiplayerAvatar(profile, 32.dp)
                        Text(
                            profile.nickname, color = scheme.onSurface,
                            style = MaterialTheme.typography.titleMediumEmphasized.copy(fontSize = 15.sp),
                        )
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 14.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Pressable(
                onClick = onCreate,
                modifier = Modifier.weight(1f).then(if (compact) Modifier else Modifier.widthIn(max = 320.dp)).height(52.dp).focusRequester(focus)
                    .onFocusChanged { if (it.isFocused) viewModel.focus.value = null },
                shape = MaterialTheme.shapes.small,
                background = scheme.primary,
                border = null,
                label = stringResource(R.string.mp_create_title),
            ) {
                Row(
                    Modifier.align(Alignment.CenterStart).padding(horizontal = Spacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Add, null, tint = scheme.onPrimary, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.s))
                    TileTitle(stringResource(R.string.mp_create_title), Modifier.weight(1f), color = scheme.onPrimary)
                }
            }
            Pressable(
                onClick = onCode,
                modifier = Modifier.weight(1f).then(if (compact) Modifier else Modifier.widthIn(max = 320.dp)).height(52.dp)
                    .onFocusChanged { if (it.isFocused) viewModel.focus.value = null },
                shape = MaterialTheme.shapes.small,
                background = scheme.secondaryContainer,
                border = scheme.outlineVariant,
                label = stringResource(R.string.mp_enter_code),
            ) {
                Row(
                    Modifier.align(Alignment.CenterStart).padding(horizontal = Spacing.m),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(Icons.Filled.Keyboard, null, tint = scheme.onSecondaryContainer, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(Spacing.s))
                    TileTitle(stringResource(R.string.mp_enter_code), Modifier.weight(1f), color = scheme.onSecondaryContainer)
                }
            }
        }
        Column(Modifier.weight(1f).padding(start = 16.dp, top = 18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            FlowRow(
                Modifier.fillMaxWidth().padding(end = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.Baseline,
            ) {
                Text(stringResource(R.string.mp_nearby), color = scheme.onSurface, style = MaterialTheme.typography.titleLargeEmphasized)
                Pulse()
                Mono(stringResource(R.string.mp_searching).uppercase())
                Mono(pluralStringResource(R.plurals.mp_rooms, nearby.size, nearby.size), color = scheme.onSurfaceVariant, size = 11.sp, spacing = 0.sp)
            }
            failure?.let { value ->
                if (value is MultiplayerViewModel.Failure.Message) Text(
                    stringResource(value.text), color = scheme.error,
                    style = MaterialTheme.typography.bodyLarge,
                    modifier = Modifier.padding(end = 16.dp),
                )
            }
            if (nearby.isEmpty()) {
                Box(Modifier.weight(1f).fillMaxWidth().padding(end = 16.dp), contentAlignment = Alignment.Center) {
                    Text(
                        stringResource(R.string.mp_nearby_empty), color = scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge.copy(fontSize = 15.sp, lineHeight = 21.sp),
                        modifier = Modifier.widthIn(max = 520.dp),
                    )
                }
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(end = 16.dp)) {
                    items(nearby, key = { it.key }) { room ->
                        RoomCard(room, matchRom(library.asSequence(), room.game), onJoin) { viewModel.focus.value = MultiplayerFocus.Room(room) }
                    }
                }
            }
        }
        MultiplayerFooter(centered = true, compactContent = {
            Hint("A", stringResource(R.string.mp_join))
            Hint("X", stringResource(R.string.mp_hint_create))
            Hint("Y", stringResource(R.string.mp_code_title))
            Hint("SELECT", stringResource(R.string.mp_hint_profile))
            Hint("B", stringResource(R.string.mp_hint_library))
        }) {
            Hint("A", stringResource(R.string.mp_join))
            Hint("X", stringResource(R.string.mp_hint_create))
            Hint("Y", stringResource(R.string.mp_code_title))
            Hint("SELECT", stringResource(R.string.mp_hint_profile))
            Hint("B", stringResource(R.string.mp_hint_library))
        }
    }
}

@Composable
fun Pulse() {
    val transition = rememberInfiniteTransition(label = "pulse")
    val phase by transition.animateFloat(0f, 1f, infiniteRepeatable(tween(1800), RepeatMode.Restart), label = "phase")
    Box(Modifier.size(8.dp), contentAlignment = Alignment.Center) {
        Box(Modifier.size(8.dp).scale(1f + phase * 1.6f).alpha(0.75f * (1f - phase)).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
        Box(Modifier.size(8.dp).clip(CircleShape).background(MaterialTheme.colorScheme.tertiary))
    }
}

@Composable
fun roomTitle(room: MultiplayerViewModel.Nearby): String =
    if (room.play == MultiplayerRoom.Play.CHAT) stringResource(R.string.mp_play_chat) else room.game

@Composable
fun roomMeta(room: MultiplayerViewModel.Nearby): Pair<String, Color> {
    val scheme = MaterialTheme.colorScheme
    val other = room.app.isNotEmpty() && room.app != MultiplayerNearby.OWN_APP
    val kind = when {
        other -> room.app.uppercase()
        room.play == MultiplayerRoom.Play.DOWNLOAD -> stringResource(R.string.mp_tag_download)
        else -> stringResource(R.string.mp_tag_direct)
    }
    val color = when {
        other -> scheme.onSecondaryContainer
        else -> scheme.tertiary
    }
    return "${room.players}/${room.maximum} · $kind" to color
}

@Composable
private fun RoomCard(room: MultiplayerViewModel.Nearby, rom: LibraryGame?, onJoin: (MultiplayerViewModel.Nearby) -> Unit, onFocused: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val (meta, tint) = roomMeta(room)
    val name = stringResource(R.string.mp_room_of, room.host.nickname)
    Column(Modifier.width(136.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Pressable(onClick = { onJoin(room) }, modifier = Modifier.size(136.dp, 122.dp).onFocusChanged { if (it.isFocused) onFocused() }, border = scheme.outlineVariant, label = name) {
            RoomArt(rom, roomTitle(room), Modifier.fillMaxSize())
            Box(Modifier.align(Alignment.TopEnd).padding(6.dp).size(38.dp).clip(CircleShape).background(scheme.background), contentAlignment = Alignment.Center) {
                MultiplayerAvatar(room.host, 34.dp)
            }
        }
        Text(
            name, color = scheme.onSurface, style = MaterialTheme.typography.titleMediumEmphasized,
            maxLines = 1, overflow = TextOverflow.Ellipsis,
        )
        Mono(meta, color = tint, spacing = 0.5.sp)
    }
}

@Composable
fun MultiplayerSheet(onDismiss: () -> Unit, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val scheme = MaterialTheme.colorScheme
    BackHandler { onDismiss() }
    Box(Modifier.fillMaxSize().background(scheme.scrim), contentAlignment = Alignment.Center) {
        Column(
            modifier.padding(16.dp).shadow(18.dp, MaterialTheme.shapes.medium).clip(MaterialTheme.shapes.medium).background(scheme.surfaceContainerLow)
                .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.medium).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            content = content,
        )
    }
}

@Composable
fun ConfirmOverlay(title: String, body: String, actions: List<Pair<String, () -> Unit>>, onDismiss: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { runCatching { focus.requestFocus() } }
    MultiplayerSheet(onDismiss, Modifier.widthIn(max = 460.dp)) {
        Text(title, color = scheme.onSurface, style = MaterialTheme.typography.headlineLarge)
        Text(
            body, color = scheme.onSurfaceVariant, style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 4.dp),
        )
        actions.forEachIndexed { index, (label, action) ->
            MenuTile(action, Modifier.fillMaxWidth().height(48.dp).let { if (index == 0) it.focusRequester(focus) else it }) {
                TileTitle(label, Modifier.weight(1f))
            }
        }
    }
}
