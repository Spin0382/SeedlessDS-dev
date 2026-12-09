package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun RequestInitialFocus(focusRequester: FocusRequester) {
    LaunchedEffect(focusRequester) {
        repeat(12) {
            if (runCatching { focusRequester.requestFocus() }.isSuccess) {
                return@LaunchedEffect
            }
            delay(30)
        }
    }
}

@Composable
fun SeedlessSwitch(
    checked: Boolean,
    onCheckedChange: ((Boolean) -> Unit)?,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    // M3 switch geometry: 52x32dp track, thumb grows 16dp -> 24dp when on.
    // Kept custom (not the stock Switch) so the row cursor system stays the
    // single focus owner for gamepad navigation; this switch never takes focus.
    val trackColor by animateColorAsState(
        targetValue = if (checked) scheme.primary else scheme.surfaceContainerHighest,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "switch_track",
    )
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 20.dp else 4.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "switch_knob",
    )
    val knobSize by animateDpAsState(
        targetValue = if (checked) 24.dp else 16.dp,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
        label = "switch_knob_size",
    )
    Box(
        modifier = modifier
            .size(width = 52.dp, height = 32.dp)
            .clip(CircleShape)
            .background(trackColor)
            .border(2.dp, if (checked) scheme.primary else scheme.outline, CircleShape)
            .let {
                if (onCheckedChange != null && enabled) {
                    it.clickable { onCheckedChange(!checked) }
                } else {
                    it
                }
            }
            .padding(horizontal = Spacing.xs, vertical = Spacing.xs),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(knobSize)
                .shadow(2.dp, CircleShape)
                .clip(CircleShape)
                .background(if (checked) scheme.onPrimary else scheme.outline),
        )
    }
}

@Composable
fun SeedlessSectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    top: Dp = Spacing.xl,
) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelLarge,
        modifier = modifier.padding(start = Spacing.xs, top = top, bottom = Spacing.s),
    )
}

@Composable
fun SeedlessCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    val shape = MaterialTheme.shapes.medium
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        content = content,
    )
}

@Composable
fun SeedlessRowSeparator() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}

@Composable
fun SeedlessRow(
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    enabled: Boolean = true,
    external: (@Composable () -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    minHeight: androidx.compose.ui.unit.Dp = 48.dp,
    shape: Shape? = null,
    onClick: () -> Unit,
    content: @Composable androidx.compose.foundation.layout.RowScope.(focused: Boolean) -> Unit,
) {
    val rowCursor = LocalRowCursor.current
    val myIndex = remember { if (enabled) rowCursor?.let { it.next++ } ?: -1 else -1 }
    androidx.compose.runtime.SideEffect {
        if (rowCursor != null) {
            if (rowCursor.total < rowCursor.next) rowCursor.total = rowCursor.next
            if (myIndex >= 0) rowCursor.actions[myIndex] = onClick
        }
    }
    val interactionSource = remember { MutableInteractionSource() }
    val focusedByPointer by interactionSource.collectIsFocusedAsState()
    val isFocused = if (rowCursor != null) {
        myIndex >= 0 && rowCursor.selected == myIndex
    } else {
        focusedByPointer || selected
    }
    if (external != null) {
        androidx.compose.runtime.LaunchedEffect(isFocused) {
            if (isFocused) ExternalInfoBus.show(external)
        }
    }
    val center = LocalCenterScroll.current
    val scheme = MaterialTheme.colorScheme
    val effectiveShape = shape ?: MaterialTheme.shapes.small
    // Focus is the primary border; the fill only steps one surface up.
    // Selected steps one more, so focus and selection never look alike.
    val rowBg by animateColorAsState(
        targetValue = when {
            isFocused -> scheme.surfaceContainerHigh
            selected -> scheme.surfaceContainerHighest
            else -> Color.Transparent
        },
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec(),
        label = "rowBg",
    )
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .centerScrollTarget(center, isFocused)
            .heightIn(min = minHeight)
            .clip(effectiveShape)
            .alpha(if (enabled) 1f else 0.4f)
            .background(rowBg)
            .let { if (isFocused) it.border(2.dp, scheme.primary, effectiveShape) else it }
            .let { if (focusRequester != null) it.focusRequester(focusRequester) else it }
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick,
            )
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
    ) {
        content(isFocused)
    }
}

@Composable
fun SeedlessToggleRow(
    label: String,
    checked: Boolean,
    onToggle: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    external: (@Composable () -> Unit)? = null,
    focusRequester: FocusRequester? = null,
) {
    // The row owns the toggle: switch semantics live here and the trailing
    // switch is visual only, so there is exactly one toggle target.
    SeedlessRow(
        modifier = modifier.semantics(mergeDescendants = true) {
            role = Role.Switch
            toggleableState = ToggleableState(checked)
            onClick { onToggle(!checked); true }
        },
        enabled = enabled,
        external = external,
        focusRequester = focusRequester,
        onClick = { onToggle(!checked) },
    ) {
        Text(
            text = label,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.titleMedium,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        SeedlessSwitch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

data class GamepadHint(val button: String?, val label: String)

@Composable
fun rememberGamepadConnected(): Boolean {
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val connected = remember { androidx.compose.runtime.mutableStateOf(KeyMap.hasGamepad()) }
    androidx.compose.runtime.DisposableEffect(Unit) {
        val im = ctx.getSystemService(android.content.Context.INPUT_SERVICE) as android.hardware.input.InputManager
        val l = object : android.hardware.input.InputManager.InputDeviceListener {
            override fun onInputDeviceAdded(id: Int) { connected.value = KeyMap.hasGamepad() }
            override fun onInputDeviceRemoved(id: Int) { connected.value = KeyMap.hasGamepad() }
            override fun onInputDeviceChanged(id: Int) { connected.value = KeyMap.hasGamepad() }
        }
        im.registerInputDeviceListener(l, null)
        onDispose { im.unregisterInputDeviceListener(l) }
    }
    return connected.value
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GamepadHintsFooter(
    hints: List<GamepadHint>,
    modifier: Modifier = Modifier,
    showTopBorder: Boolean = true,
    hintSpacing: Dp = 18.dp,
    wrapHints: Boolean = false,
) {
    val scheme = MaterialTheme.colorScheme
    val hintContent: @Composable () -> Unit = {
        hints.forEach { hint ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (hint.button == null) {
                    Icon(
                        imageVector = Icons.Filled.SportsEsports,
                        contentDescription = null,
                        tint = scheme.onSurfaceVariant,
                        modifier = Modifier.size(15.dp),
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(17.dp)
                            .border(1.5.dp, scheme.onSurfaceVariant, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = hint.button,
                            color = scheme.onSurfaceVariant,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontFamily = SeedlessMono,
                                fontSize = 9.sp,
                                lineHeight = 9.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
                Text(
                    text = hint.label,
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SeedlessMono,
                        fontSize = 10.sp,
                    ),
                    modifier = Modifier.padding(start = Spacing.xs),
                )
            }
        }
    }
    val gamepadConnected = rememberGamepadConnected()
    AnimatedVisibility(
        visible = gamepadConnected,
        modifier = modifier,
        enter = fadeIn(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            expandVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
        exit = fadeOut(animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec()) +
            shrinkVertically(animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()),
    ) {
        Column(Modifier.fillMaxWidth()) {
        if (showTopBorder) {
            Box(Modifier.fillMaxWidth().height(1.dp).background(scheme.outlineVariant))
        }
        val rowModifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s)
        val arrangement = Arrangement.spacedBy(hintSpacing, Alignment.CenterHorizontally)
        if (wrapHints) {
            FlowRow(modifier = rowModifier, horizontalArrangement = arrangement,
                verticalArrangement = Arrangement.spacedBy(4.dp)) { hintContent() }
        } else {
            Row(modifier = rowModifier, horizontalArrangement = arrangement,
                verticalAlignment = Alignment.CenterVertically) { hintContent() }
        }
    }
    }
}

@Composable
fun SeedlessNavHints(
    acceptLabel: String = androidx.compose.ui.res.stringResource(R.string.common_accept),
    backLabel: String = androidx.compose.ui.res.stringResource(R.string.common_back),
    modifier: Modifier = Modifier,
) = run {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    GamepadHintsFooter(
    hints = listOf(
        GamepadHint(null, uiContext.getString(R.string.common_navigate)),
        GamepadHint(uiContext.getString(R.string.button_a), acceptLabel),
        GamepadHint(uiContext.getString(R.string.button_b), backLabel),
    ),
    modifier = modifier,
)
}
