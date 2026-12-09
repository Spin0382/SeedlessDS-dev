package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KeyMapperScreen(onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val ctx = LocalContext.current
    var refresh by remember { mutableIntStateOf(0) }
    var capturing by remember { mutableStateOf<KeyMap.Btn?>(null) }
    var nameDialog by remember { mutableStateOf(false) }
    var capturingFn by remember { mutableStateOf<KeyMap.Special?>(null) }
    val profile = KeyMap.activeProfile(ctx).let { refresh; it }
    androidx.activity.compose.BackHandler { onBack() }

    if (nameDialog) KeyNamerDialog(profile, onDismiss = { nameDialog = false }, onNamed = { refresh++ })

    SeedlessScreenScaffold(
        title = uiContext.getString(R.string.keymap_map_controller),
        subtitle = uiContext.getString(R.string.keymap_physical_gamepad),
        onBack = onBack,
        modifier = Modifier.fillMaxSize(),
    ) { pad ->
        val total = KeyMap.buttons.size + KeyMap.specials.size
        val cursor = rememberMenuCursor(
            count = if (capturing == null && capturingFn == null) total else 0,
            onAccept = { i ->
                if (i < KeyMap.buttons.size) capturing = KeyMap.buttons[i]
                else capturingFn = KeyMap.specials.getOrNull(i - KeyMap.buttons.size)
            },
            onCancel = {
                when {
                    capturing != null -> capturing = null
                    capturingFn != null -> capturingFn = null
                    else -> onBack()
                }
            },
        )
        val listState = rememberLazyListState()
        androidx.compose.runtime.LaunchedEffect(cursor.index) {
            val extraHeaders = if (cursor.index >= KeyMap.buttons.size) 1 else 0
            runCatching { listState.animateScrollToItem(cursor.index + 1 + extraHeaders) }
        }
        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize().padding(pad)
                .verticalScrollbar(listState, MaterialTheme.colorScheme.outline)
        ) {
            item {
                @Suppress("UNUSED_EXPRESSION") refresh

                SeedlessSectionLabel(
                    uiContext.getString(R.string.keymap_mapping_profile),
                    Modifier.padding(horizontal = Spacing.m),
                )
                Row(
                    Modifier.fillMaxWidth().padding(start = Spacing.l, end = Spacing.l, top = Spacing.s),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.s)
                ) {
                    (0..2).forEach { pr ->
                        FilterChip(
                            selected = pr == profile,
                            onClick = { KeyMap.setActiveProfile(ctx, pr); refresh++ },
                            label = { Text(uiContext.getString(R.string.keymap_profile_2, pr + 1)) },
                            modifier = Modifier.heightIn(min = 48.dp),
                        )
                    }
                }

                IconCard(
                    icon = Icons.Rounded.SportsEsports,
                    title = uiContext.getString(R.string.keymap_profile_device),
                    subtitle = KeyMap.deviceName(ctx, profile).ifBlank { uiContext.getString(R.string.keymap_unnamed) }
                ) {
                    TextButton(
                        onClick = { nameDialog = true },
                        modifier = Modifier.heightIn(min = 48.dp),
                    ) { Text(uiContext.getString(R.string.common_name)) }
                }

                SeedlessSectionLabel(
                    uiContext.getString(R.string.keymap_ds_buttons),
                    Modifier.padding(horizontal = Spacing.m),
                )
            }

            itemsIndexed(KeyMap.buttons) { i, b ->
                @Suppress("UNUSED_EXPRESSION") refresh
                val kc = KeyMap.keyCodeOf(ctx, b.index)
                ButtonMapCard(
                    modifier = Modifier.animateItem(
                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>(),
                        fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
                    ),
                    label = uiContext.getString(R.string.keymap_ds_button, uiContext.getString(b.label)),
                    keyName = KeyMap.keyName(uiContext, kc),
                    assigned = kc >= 0,
                    selected = i == cursor.index,
                    onMap = { cursor.select(i); capturing = b },
                    onClear = { KeyMap.clearMapping(ctx, b.index); refresh++ }
                )
            }

            item {
                SeedlessSectionLabel(
                    uiContext.getString(R.string.keymap_emulator_functions),
                    Modifier.padding(horizontal = Spacing.m),
                )
            }

            itemsIndexed(KeyMap.specials) { i, sp ->
                @Suppress("UNUSED_EXPRESSION") refresh
                val kc = KeyMap.specialKeyCodeOf(ctx, sp.fn)
                ButtonMapCard(
                    modifier = Modifier.animateItem(
                        fadeInSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
                        placementSpec = MaterialTheme.motionScheme.defaultSpatialSpec<IntOffset>(),
                        fadeOutSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>(),
                    ),
                    label = uiContext.getString(sp.label),
                    keyName = if (kc >= 0) KeyMap.keyName(uiContext, kc) else uiContext.getString(R.string.keymap_unassigned_2),
                    assigned = kc >= 0,
                    selected = KeyMap.buttons.size + i == cursor.index,
                    onMap = { cursor.select(KeyMap.buttons.size + i); capturingFn = sp },
                    onClear = { KeyMap.clearSpecialMapping(ctx, sp.fn); refresh++ }
                )
            }

            item { Spacer(Modifier.height(Spacing.xl)) }
        }
    }

    capturing?.let { b ->
        CaptureOverlay(uiContext.getString(b.label), onCancel = { capturing = null }) { kc ->
            KeyMap.setMapping(ctx, b.index, kc); capturing = null; refresh++
        }
    }

    capturingFn?.let { sp ->
        CaptureOverlay(uiContext.getString(sp.label), onCancel = { capturingFn = null }) { kc ->
            KeyMap.setSpecialMapping(ctx, sp.fn, kc); capturingFn = null; refresh++
        }
    }
}

@Composable
private fun IconCard(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    trailing: @Composable () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = scheme.surfaceContainerLow,
        contentColor = scheme.onSurface,
        modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(Spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, null, tint = scheme.onSurfaceVariant, modifier = Modifier.size(Spacing.xl))
            Column(Modifier.weight(1f).padding(start = Spacing.m)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall,
                    color = scheme.onSurfaceVariant, modifier = Modifier.padding(top = Spacing.xs))
            }
            trailing()
        }
    }
}

@Composable
private fun ButtonMapCard(
    label: String,
    keyName: String,
    assigned: Boolean,
    selected: Boolean,
    onMap: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(
        targetValue = if (selected) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "mapCardBg")
    val borderColor by animateColorAsState(
        targetValue = if (selected) scheme.primary else Color.Transparent,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "mapCardBorder")
    Surface(
        shape = MaterialTheme.shapes.medium,
        color = bg,
        contentColor = scheme.onSurface,
        border = androidx.compose.foundation.BorderStroke(2.dp, borderColor),
        modifier = modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(Spacing.m),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f).padding(end = Spacing.s)) {
                Text(label, style = MaterialTheme.typography.titleMedium)
                Text(
                    keyName,
                    // Mapped key is data: mono, and it leads only when assigned.
                    color = if (assigned) scheme.onSurface else scheme.onSurfaceVariant,
                    style = (if (assigned) MaterialTheme.typography.bodyMediumEmphasized
                    else MaterialTheme.typography.bodyMedium).copy(fontFamily = SeedlessMono),
                    modifier = Modifier.padding(top = Spacing.xs),
                )
            }
            TextButton(onClick = onMap, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(uiContext.getString(R.string.keymap_map))
            }
            TextButton(
                onClick = onClear,
                modifier = Modifier.heightIn(min = 48.dp),
                colors = androidx.compose.material3.ButtonDefaults.textButtonColors(
                    contentColor = scheme.error
                )
            ) { Text(uiContext.getString(R.string.common_clear)) }
        }
    }
}

@Composable
private fun KeyNamerDialog(profile: Int, onDismiss: () -> Unit, onNamed: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val ctx = LocalContext.current
    var name by remember { mutableStateOf(KeyMap.deviceName(ctx, profile)) }
    var bonded by remember { mutableStateOf(KeyMap.bondedDeviceNames(ctx)) }
    val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
    ) { granted -> if (granted) bonded = KeyMap.bondedDeviceNames(ctx) }
    androidx.compose.runtime.LaunchedEffect(Unit) {
        if (android.os.Build.VERSION.SDK_INT >= 31 && bonded.isEmpty())
            permLauncher.launch("android.permission.BLUETOOTH_CONNECT")
    }
    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(uiContext.getString(R.string.keymap_name_device)) },
        text = {
            Column {
                androidx.compose.material3.OutlinedTextField(name, { name = it }, singleLine = true,
                    label = { Text(uiContext.getString(R.string.common_name)) }, modifier = Modifier.fillMaxWidth())
                if (bonded.isNotEmpty()) {
                    Text(uiContext.getString(R.string.keymap_paired_bluetooth_devices),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = Spacing.m))
                    bonded.forEach { dev ->
                        Text(
                            dev,
                            Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { name = dev }
                                .padding(vertical = Spacing.s),
                            color = MaterialTheme.colorScheme.onSurface,
                            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = SeedlessMono),
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { KeyMap.setDeviceName(ctx, profile, name); onNamed(); onDismiss() },
                modifier = Modifier.heightIn(min = 48.dp),
            ) { Text(uiContext.getString(R.string.common_save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.heightIn(min = 48.dp)) {
                Text(uiContext.getString(R.string.common_cancel))
            }
        }
    )
}

@Composable
private fun CaptureOverlay(label: String, onCancel: () -> Unit, onKey: (Int) -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    LifecycleResumeEffect(onKey) {
        KeyCapture.onKey = onKey
        onPauseOrDispose { if (KeyCapture.onKey === onKey) KeyCapture.onKey = null }
    }
    val scheme = MaterialTheme.colorScheme
    Box(
        Modifier.fillMaxSize()
            .background(scheme.scrim)
            .clickable(enabled = false) {},
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            color = scheme.surfaceContainerLow,
            contentColor = scheme.onSurface,
            modifier = Modifier.width(340.dp).padding(Spacing.xl)
        ) {
            Column(
                Modifier.padding(Spacing.xl).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Rounded.Keyboard, null,
                    tint = scheme.onSurfaceVariant,
                    modifier = Modifier.size(Spacing.xxl))
                Text(
                    uiContext.getString(R.string.keymap_press_a_key),
                    style = MaterialTheme.typography.headlineSmallEmphasized,
                    color = scheme.onSurface,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = Spacing.l),
                )
                Text(
                    uiContext.getString(R.string.keymap_press_the_physical_button_for, label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = scheme.onSurfaceVariant,
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                    modifier = Modifier.padding(top = Spacing.s, bottom = Spacing.l),
                )
                TextButton(onClick = onCancel, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(uiContext.getString(R.string.common_cancel))
                }
            }
        }
    }
}
