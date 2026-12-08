package com.seedlessds.app.emu

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.clickable
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.seedlessds.app.R

@Composable
fun MultiplayerNearbyWatch() {
    val context = LocalContext.current
    val owner = LocalLifecycleOwner.current
    DisposableEffect(owner) {
        var lease: Any? = null
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> if (lease == null) lease = MultiplayerNearby.acquire(context)
                Lifecycle.Event.ON_STOP -> {
                    MultiplayerNearby.release(lease)
                    lease = null
                }
                else -> Unit
            }
        }
        owner.lifecycle.addObserver(observer)
        onDispose {
            owner.lifecycle.removeObserver(observer)
            MultiplayerNearby.release(lease)
        }
    }
}

@Composable
fun MultiplayerInvitePill(onJoin: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val rooms by MultiplayerNearby.rooms.collectAsState()
    val room = rooms.minByOrNull { it.app != MultiplayerNearby.OWN_APP }
    var last by remember { mutableStateOf(room) }
    if (room != null && room != last) last = room
    AnimatedVisibility(room != null, enter = expandHorizontally() + fadeIn(), exit = shrinkHorizontally() + fadeOut()) {
        val value = room ?: last ?: return@AnimatedVisibility
        val (_, tint) = roomMeta(value)
        val label = stringResource(R.string.mp_invite_title, value.host.nickname)
        val interaction = remember { MutableInteractionSource() }
        val focused by interaction.collectIsFocusedAsState()
        Row(
            Modifier
                .padding(start = Spacing.s)
                .height(48.dp)
                .clip(CircleShape)
                .background(if (focused) scheme.primaryContainer else scheme.surfaceContainerHigh)
                .border(if (focused) 2.dp else 1.5.dp, if (focused) scheme.primary else scheme.secondary, CircleShape)
                .clickable(interactionSource = interaction, indication = null) { onJoin(value.key) }
                .semantics { contentDescription = label }
                .padding(horizontal = Spacing.xs),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.s),
        ) {
            MultiplayerAvatar(value.host, 28.dp)
            Pulse()
            Text(
                listOf(value.host.nickname, roomTitle(value)).filter { it.isNotEmpty() }.joinToString(" · "),
                color = if (focused) scheme.onPrimaryContainer else scheme.onSurface,
                style = MaterialTheme.typography.titleSmallEmphasized.copy(fontSize = 12.sp),
                maxLines = 1, overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 220.dp),
            )
            Mono(
                listOfNotNull("${value.players}/${value.maximum}", (rooms.size - 1).takeIf { it > 0 }?.let { "+$it" }).joinToString(" "),
                color = tint, size = 10.sp, spacing = 0.5.sp,
            )
            Box(
                Modifier.height(32.dp).clip(CircleShape).background(scheme.primary).padding(horizontal = Spacing.m),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.mp_join).uppercase(), color = scheme.onPrimary,
                    style = MaterialTheme.typography.labelSmallEmphasized,
                )
            }
        }
    }
}

@Composable
fun MultiplayerHeaderButton(onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val nearby by MultiplayerNearby.rooms.collectAsState()
    Row(
        Modifier.height(48.dp).clip(CircleShape).background(scheme.surfaceContainerHigh)
            .let { if (focused) it.border(2.dp, scheme.primary, CircleShape) else it }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(start = 6.dp, end = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.height(24.dp).clip(CircleShape).background(scheme.surfaceContainerHighest).padding(horizontal = 7.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                "SELECT", color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelSmallEmphasized.copy(fontSize = 9.sp, letterSpacing = 0.5.sp),
            )
        }
        Spacer(Modifier.width(Spacing.s))
        if (nearby.isNotEmpty()) {
            Pulse()
            Spacer(Modifier.width(Spacing.s))
        }
        Text(
            stringResource(R.string.multiplayer_title), color = scheme.onSurface,
            style = MaterialTheme.typography.titleMediumEmphasized.copy(fontSize = 15.sp),
        )
    }
}
