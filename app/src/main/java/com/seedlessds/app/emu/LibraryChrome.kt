@file:OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Folder
import androidx.compose.material.icons.rounded.GridView
import androidx.compose.material.icons.rounded.ViewList
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun LibraryFilterChip(
    label: String,
    active: Boolean,
    icon: ImageVector? = null,
    iconTint: Color? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.small
    // Text tab, no container: 48dp row, selected = onSurface plus a 3dp
    // primary indicator; label weight stays fixed so width never jumps.
    val bg by animateColorAsState(
        targetValue = if (focused) scheme.surfaceContainerHigh else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "chipBg")
    Box(
        modifier = Modifier
            .height(48.dp)
            .clip(shape)
            .background(bg)
            .let { if (focused) it.border(2.dp, scheme.primary, shape) else it }
            .selectable(interactionSource = interactionSource, indication = null, selected = active, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = Spacing.m),
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (active) scheme.onSurface else (iconTint ?: scheme.onSurfaceVariant),
                    modifier = Modifier.size(16.dp),
                )
                Spacer(Modifier.width(Spacing.xs))
            }
            Text(
                text = label,
                color = if (active) scheme.onSurface else scheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLarge,
                maxLines = 1,
            )
        }
        AnimatedVisibility(
            visible = active,
            enter = fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                expandVertically(
                    expandFrom = Alignment.Bottom,
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                ),
            exit = fadeOut(MaterialTheme.motionScheme.defaultEffectsSpec()) +
                shrinkVertically(
                    shrinkTowards = Alignment.Bottom,
                    animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                ),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = Spacing.xs)
                    .height(3.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(scheme.primary),
            )
        }
    }
}

@Composable
fun LibraryFilterRow(
    selected: RomLibrary.Filter,
    onSelect: (RomLibrary.Filter) -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val sideMargin = Spacing.screenMargin(androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 600)
    val fadeColor = MaterialTheme.colorScheme.background
    Row(modifier.fillMaxWidth().height(48.dp), verticalAlignment = Alignment.CenterVertically) {
        // Fade the cut edge instead of ending a chip mid-word: the row reads
        // as scrollable, not broken.
        Box(
            Modifier.weight(1f).height(48.dp).drawWithContent {
                drawContent()
                drawRect(
                    Brush.horizontalGradient(
                        0f to Color.Transparent,
                        1f to fadeColor,
                    ),
                    topLeft = Offset(size.width * 0.9f, 0f),
                    size = androidx.compose.ui.geometry.Size(size.width * 0.1f, size.height),
                )
            },
        ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.xs),
            contentPadding = PaddingValues(start = sideMargin, end = Spacing.s),
            modifier = Modifier.fillMaxWidth().height(48.dp),
        ) {
            item {
                LibraryFilterChip(uiContext.getString(R.string.common_all), selected == RomLibrary.Filter.ALL) { onSelect(RomLibrary.Filter.ALL) }
            }
            item {
                LibraryFilterChip(uiContext.getString(R.string.common_favorites_filter), selected == RomLibrary.Filter.FAVORITES) { onSelect(RomLibrary.Filter.FAVORITES) }
            }
            item { LibraryFilterChip(uiContext.getString(R.string.common_ds_filter), selected == RomLibrary.Filter.DS) { onSelect(RomLibrary.Filter.DS) } }
            item { LibraryFilterChip(uiContext.getString(R.string.common_dsiware), selected == RomLibrary.Filter.DSIWARE) { onSelect(RomLibrary.Filter.DSIWARE) } }
            item {
                LibraryFilterChip(uiContext.getString(R.string.library_ra_filter), selected == RomLibrary.Filter.RETRO_ACHIEVEMENTS) { onSelect(RomLibrary.Filter.RETRO_ACHIEVEMENTS) }
            }
        }
        }
        Box(Modifier.padding(end = sideMargin)) { trailing() }
    }
}

val FavoriteStar = Color(0xFFFFD23F)

@Composable
fun VirtualFolderChip(
    folder: RomLibrary.VirtualFolder,
    active: Boolean,
    onLongClick: (() -> Unit)? = null,
    onClick: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.small
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(if (active) scheme.surfaceContainerHighest else scheme.surfaceContainerLow)
            .border(
                width = if (focused) 2.dp else 1.dp,
                color = when {
                    focused -> scheme.primary
                    else -> scheme.outlineVariant
                },
                shape = shape,
            )
            .combinedClickable(interactionSource = interactionSource, indication = null, onClick = onClick, onLongClick = onLongClick)
            .padding(horizontal = Spacing.m, vertical = Spacing.s),
    ) {
        Icon(Icons.Rounded.Folder, null, tint = if (active) scheme.onSurface else scheme.secondary, modifier = Modifier.size(20.dp))
        Text(
            text = folder.name,
            color = scheme.onSurface,
            style = if (active) MaterialTheme.typography.titleSmallEmphasized else MaterialTheme.typography.titleSmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = Spacing.s),
        )
        Text(
            text = uiContext.resources.getQuantityString(R.plurals.common_games, folder.gameCount, folder.gameCount),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
            maxLines = 1,
            modifier = Modifier.padding(start = Spacing.xs),
        )
        if (active) {
            Icon(
                Icons.Rounded.Check, null,
                tint = scheme.primary,
                modifier = Modifier.padding(start = Spacing.xs).size(16.dp),
            )
        }
    }
}

/**
 * Grid/list selector as two connected segments. No own container: it lives
 * inside the library action toolbar, so dropping it keeps one container.
 * Selected = surfaceContainerHighest plus a primary indicator; focus gains a primary border
 * (same interactionSource pattern as the filter chips).
 */
@Composable
fun ViewModeToggle(mode: RomLibrary.ViewMode, onSelect: (RomLibrary.ViewMode) -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        ViewModeSegment(
            value = RomLibrary.ViewMode.GRID,
            icon = Icons.Rounded.GridView,
            contentDescription = uiContext.getString(R.string.library_grid_view),
            active = mode == RomLibrary.ViewMode.GRID,
            onSelect = onSelect,
        )
        ViewModeSegment(
            value = RomLibrary.ViewMode.LIST,
            icon = Icons.Rounded.ViewList,
            contentDescription = uiContext.getString(R.string.library_list_view),
            active = mode == RomLibrary.ViewMode.LIST,
            onSelect = onSelect,
        )
    }
}

@Composable
private fun ViewModeSegment(
    value: RomLibrary.ViewMode,
    icon: ImageVector,
    contentDescription: String,
    active: Boolean,
    onSelect: (RomLibrary.ViewMode) -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.medium
    val bg by animateColorAsState(
        targetValue = if (active) scheme.surfaceContainerHighest else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "viewModeBg")
    Box(
        Modifier
            .size(48.dp)
            .clip(shape)
            .background(bg)
            .let { if (focused) it.border(2.dp, scheme.primary, shape) else it }
            .selectable(interactionSource = interactionSource, indication = null, selected = active, role = Role.RadioButton) { onSelect(value) },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (active) scheme.onSurface else scheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
        if (active) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = Spacing.xs)
                    .width(16.dp)
                    .height(3.dp)
                    .clip(MaterialTheme.shapes.extraSmall)
                    .background(scheme.primary),
            )
        }
    }
}

/** Icon-only segment of the connected library toolbar; labelled [contentDescription]. */
@Composable
fun LibraryToolbarAction(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.medium
    val bg by animateColorAsState(
        targetValue = if (focused) scheme.surfaceContainerHighest else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "toolbarBg")
    Box(
        Modifier
            .size(48.dp)
            .clip(shape)
            .background(bg)
            .let { if (focused) it.border(2.dp, scheme.primary, shape) else it }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (focused) scheme.onSurface else scheme.onSurfaceVariant,
            modifier = Modifier.size(20.dp),
        )
    }
}

/** Labelled segment of the connected library toolbar (multiplayer, firmware). */
@Composable
fun LibraryToolbarLabeledAction(
    label: String,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.medium
    val bg by animateColorAsState(
        targetValue = if (focused) scheme.surfaceContainerHighest else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "toolbarLabeledBg")
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(bg)
            .let { if (focused) it.border(2.dp, scheme.primary, shape) else it }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Spacing.m),
    ) {
        if (icon != null) {
            Icon(icon, null, tint = scheme.secondary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.s))
        }
        Text(
            text = label,
            color = scheme.onSurface,
            style = MaterialTheme.typography.labelLargeEmphasized,
            maxLines = 1,
        )
    }
}

@Composable
fun AlphabetIndexRail(
    letters: List<Char>,
    activeLetter: Char?,
    onLetter: (Char) -> Unit,
    onTop: () -> Unit,
    modifier: Modifier = Modifier,
    showTopIcon: Boolean = true,
) {
    if (letters.isEmpty()) return
    val scheme = MaterialTheme.colorScheme
    val totalItems = letters.size + (if (showTopIcon) 1 else 0)

    var hoverChar by remember { mutableStateOf<Char?>(null) }
    var hoverTop by remember { mutableStateOf(false) }
    var touching by remember { mutableStateOf(false) }
    var barHeightPx by remember { mutableIntStateOf(0) }

    fun handleDrag(yPx: Float) {
        if (barHeightPx <= 0 || totalItems == 0) return
        val itemHeight = barHeightPx.toFloat() / totalItems
        val clamped = (yPx / itemHeight).toInt().coerceIn(0, totalItems - 1)
        if (showTopIcon && clamped == 0) {
            if (!hoverTop) { hoverTop = true; hoverChar = null; onTop() }
            return
        }
        hoverTop = false
        val ch = letters.getOrNull(clamped - (if (showTopIcon) 1 else 0)) ?: return
        if (ch != hoverChar) { hoverChar = ch; onLetter(ch) }
    }

    Box(modifier = modifier) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .width(24.dp)
                .fillMaxHeight()
                .focusProperties { canFocus = false }
                .onSizeChanged { barHeightPx = it.height }
                .pointerInput(letters, showTopIcon) {
                    detectVerticalDragGestures(
                        onDragStart = { touching = true; handleDrag(it.y) },
                        onDragEnd = { touching = false; hoverChar = null; hoverTop = false },
                        onDragCancel = { touching = false; hoverChar = null; hoverTop = false },
                    ) { change, _ ->
                        handleDrag(change.position.y)
                        change.consume()
                    }
                },
        ) {
            Column(
                modifier = Modifier.fillMaxHeight(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (showTopIcon) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .focusProperties { canFocus = false }
                            .clickable(onClick = onTop),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Rounded.Folder, null,
                            tint = if (hoverTop) scheme.secondary else scheme.onSurfaceVariant,
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
                letters.forEach { ch ->
                    val hovered = hoverChar == ch
                    val highlighted = hovered || (hoverChar == null && !touching && activeLetter == ch)
                    val scale by animateFloatAsState(
                        targetValue = if (hovered) 1.7f else if (highlighted) 1.15f else 1f,
                        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
                        label = "letter_scale",
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .focusProperties { canFocus = false }
                            .clickable { onLetter(ch) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = ch.toString(),
                            modifier = Modifier.scale(scale),
                            color = if (highlighted) scheme.secondary else scheme.onSurfaceVariant,
                            style = (if (highlighted) MaterialTheme.typography.labelSmallEmphasized else MaterialTheme.typography.labelSmall).copy(
                                fontFamily = SeedlessMono,
                                fontSize = 8.5.sp,
                                lineHeight = 11.sp,
                            ),
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }
        }

        if (touching && (hoverChar != null || hoverTop)) {
            Box(
                modifier = Modifier
                    .align(Alignment.Center)
                    .size(96.dp)
                    .shadow(8.dp, CircleShape)
                    .clip(CircleShape)
                    .background(scheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                if (hoverTop) {
                    Icon(Icons.Rounded.Folder, null, tint = scheme.onPrimary, modifier = Modifier.size(48.dp))
                } else {
                    Text(
                        text = hoverChar.toString(),
                        color = scheme.onPrimary,
                        style = MaterialTheme.typography.displayLargeEmphasized.copy(fontSize = 44.sp),
                    )
                }
            }
        }
    }
}

fun indexLetter(title: String): Char {
    val c = title.trimStart().firstOrNull()?.uppercaseChar() ?: '#'
    return if (c in 'A'..'Z') c else '#'
}
