package com.seedlessds.app.emu

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateFloatAsState
import com.seedlessds.app.R
import com.seedlessds.app.LauncherIcon
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.widthIn
import androidx.compose.ui.draw.alpha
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Monitor
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import com.seedlessds.app.ra.RaSettings
import com.seedlessds.app.ra.RetroAchievements
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.toShape
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.toggleableState
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

private class SettingsOptions(private val uiContext: android.content.Context) {
    val frameskipType = listOf(uiContext.getString(R.string.common_none), uiContext.getString(R.string.settings_manual), uiContext.getString(R.string.settings_automatic))
    val ffwdLabels = listOf(uiContext.getString(R.string.settings_0_5x), uiContext.getString(R.string.settings_1_5x), uiContext.getString(R.string.settings_2x), uiContext.getString(R.string.settings_3x), uiContext.getString(R.string.settings_4x), uiContext.getString(R.string.settings_unlimited), uiContext.getString(R.string.settings_5x), uiContext.getString(R.string.settings_6x), uiContext.getString(R.string.settings_8x), uiContext.getString(R.string.settings_10x), uiContext.getString(R.string.settings_12x), uiContext.getString(R.string.settings_16x), uiContext.getString(R.string.settings_20x))
    val ffwdOrder = listOf(0, 1, 2, 3, 4, 6, 7, 8, 9, 10, 11, 12, 5)
    val ffwdSpeed = ffwdOrder.map { ffwdLabels[it] }
    val audioLatency = listOf(uiContext.getString(R.string.settings_low), uiContext.getString(R.string.settings_medium), uiContext.getString(R.string.settings_high), uiContext.getString(R.string.settings_very_high))
    val micLevel = listOf(uiContext.getString(R.string.settings_low), uiContext.getString(R.string.settings_medium), uiContext.getString(R.string.settings_high), uiContext.getString(R.string.settings_very_high))
    val language = listOf(uiContext.getString(R.string.language_japanese), uiContext.getString(R.string.language_english), uiContext.getString(R.string.language_french), uiContext.getString(R.string.language_german), uiContext.getString(R.string.language_italian), uiContext.getString(R.string.language_spanish))
    val slot2 = listOf(uiContext.getString(R.string.common_none), uiContext.getString(R.string.settings_gba_cartridge), uiContext.getString(R.string.settings_sram_cartridge), uiContext.getString(R.string.settings_rumble_pak),
        uiContext.getString(R.string.settings_motion_pack_official), uiContext.getString(R.string.settings_motion_pack_homebrew))
    val autosave = listOf(uiContext.getString(R.string.settings_off), uiContext.getString(R.string.settings_on_pause_suspend), uiContext.getString(R.string.settings_every_5_min), uiContext.getString(R.string.settings_every_15_min), uiContext.getString(R.string.settings_every_30_min))
    val autofire = listOf(uiContext.getString(R.string.settings_speed_1_fast), uiContext.getString(R.string.settings_speed_2), uiContext.getString(R.string.settings_speed_3), uiContext.getString(R.string.settings_speed_4), uiContext.getString(R.string.settings_speed_5_slow))
    val color = listOf(uiContext.getString(R.string.settings_slate_gray), uiContext.getString(R.string.settings_mahogany), uiContext.getString(R.string.settings_brown), uiContext.getString(R.string.settings_lavender), uiContext.getString(R.string.settings_persian_orange), uiContext.getString(R.string.settings_wood),
        uiContext.getString(R.string.settings_khaki), uiContext.getString(R.string.settings_mantis), uiContext.getString(R.string.settings_viridian), uiContext.getString(R.string.settings_sea_green), uiContext.getString(R.string.settings_moonstone), uiContext.getString(R.string.settings_tufts_blue), uiContext.getString(R.string.settings_cerulean),
        uiContext.getString(R.string.settings_toolbox), uiContext.getString(R.string.settings_deep_lavender), uiContext.getString(R.string.settings_mulberry))
    val irOrder: List<Int> = SettingsRepo.irScales.indices.sortedBy { SettingsRepo.irScales[it] }
    val internalRes: List<String> = irOrder.map {
        val n = SettingsRepo.irScales[it]
        if (n == 1) uiContext.getString(R.string.settings_1x_native) else n.toString() + uiContext.getString(R.string.settings_x)
    }
    val filter = listOf(uiContext.getString(R.string.common_none), uiContext.getString(R.string.settings_linear), uiContext.getString(R.string.settings_scale2x), uiContext.getString(R.string.settings_hq2x), uiContext.getString(R.string.settings_quilez), uiContext.getString(R.string.settings_scanline), uiContext.getString(R.string.settings_fxaa), uiContext.getString(R.string.settings_fxaa_hq), uiContext.getString(R.string.settings_smaa),
        uiContext.getString(R.string.settings_sharp_bilinear), uiContext.getString(R.string.settings_sharp_bilinear_nds_color), uiContext.getString(R.string.settings_lcd1x), uiContext.getString(R.string.settings_lcd1x_nds_color), uiContext.getString(R.string.settings_zfast_lcd), uiContext.getString(R.string.settings_zfast_lcd_nds_color))
    val filterValues = listOf("None", "Linear", "Scale2X", "HQ2X", "Quilez", "Scanline", "FXAA", "FXAA HQ", "SMAA",
        "sharp_bilinear", "sharp_bilinear+nds_color", "lcd1x", "lcd1x+nds_color", "zfast_lcd", "zfast_lcd+nds_color")
    val extraFuncs = listOf(uiContext.getString(R.string.settings_off), uiContext.getString(R.string.common_fast_forward_2), uiContext.getString(R.string.common_quick_save_2), uiContext.getString(R.string.common_quick_load_2),
        uiContext.getString(R.string.common_swap_screens), uiContext.getString(R.string.common_swap_layouts_1_2), uiContext.getString(R.string.settings_show_hide_buttons),
        uiContext.getString(R.string.common_microphone_noise), uiContext.getString(R.string.common_cycle_layouts), uiContext.getString(R.string.common_turbo_rapid_fire))
    val menuPos = listOf(uiContext.getString(R.string.common_bottom), uiContext.getString(R.string.common_top), uiContext.getString(R.string.common_left), uiContext.getString(R.string.common_right), uiContext.getString(R.string.settings_hidden))
    val screenLayout = listOf(uiContext.getString(R.string.settings_landscape_1_1), uiContext.getString(R.string.settings_landscape_x_1), uiContext.getString(R.string.settings_vertical), uiContext.getString(R.string.common_integer_scale), uiContext.getString(R.string.settings_fullscreen))
    val rotation = listOf(uiContext.getString(R.string.settings_automatic), uiContext.getString(R.string.settings_landscape), uiContext.getString(R.string.settings_landscape_flipped), uiContext.getString(R.string.settings_portrait), uiContext.getString(R.string.settings_portrait_flipped))
    val rumbleDev = listOf(uiContext.getString(R.string.common_none), uiContext.getString(R.string.settings_controller), uiContext.getString(R.string.settings_internal))
    val analogStick = listOf(uiContext.getString(R.string.settings_off), uiContext.getString(R.string.settings_fps_mode), uiContext.getString(R.string.settings_stick_mode), uiContext.getString(R.string.settings_pointer_mode))
    val extDisplay = listOf(uiContext.getString(R.string.settings_clone_device), uiContext.getString(R.string.common_integer_scale), uiContext.getString(R.string.settings_fullscreen))
    val extScreen = listOf(uiContext.getString(R.string.common_top_screen), uiContext.getString(R.string.common_bottom_screen))
    val padStyle = listOf(uiContext.getString(R.string.settings_dark), uiContext.getString(R.string.settings_light), uiContext.getString(R.string.settings_outline))
    val singleScreen = listOf(uiContext.getString(R.string.settings_off), uiContext.getString(R.string.settings_top_only), uiContext.getString(R.string.settings_bottom_only))
}

private data class Cat(val icon: ImageVector, val title: String, val summary: String)

private fun settingsCategories(uiContext: android.content.Context) = listOf(
    Cat(Icons.Rounded.Movie, uiContext.getString(R.string.settings_video), ""),
    Cat(Icons.Rounded.Monitor, uiContext.getString(R.string.settings_screens), ""),
    Cat(Icons.Rounded.Gamepad, uiContext.getString(R.string.settings_on_screen_controls), ""),
    Cat(Icons.Rounded.SportsEsports, uiContext.getString(R.string.settings_physical_controller), ""),
    Cat(Icons.Rounded.VolumeUp, uiContext.getString(R.string.settings_audio), ""),
    Cat(Icons.Rounded.Memory, uiContext.getString(R.string.settings_ds_system), ""),
    Cat(Icons.Rounded.Save, uiContext.getString(R.string.settings_saves_and_states), ""),
    Cat(Icons.Rounded.Tune, uiContext.getString(R.string.settings_advanced), ""),
    Cat(Icons.Rounded.EmojiEvents, uiContext.getString(R.string.common_retroachievements_2), ""),
    Cat(Icons.Rounded.Description, uiContext.getString(R.string.settings_licenses), ""),
)

private val SettingsMaxWidth = 680.dp

/**
 * Orderable key for the settings page ladder: home (-1) < categories
 * (0..n) < sub-pages (100 + openCat). Only the relative order matters.
 */
internal fun settingsPageKey(openCat: Int, subPage: String?): Int = when {
    openCat < 0 -> -1
    subPage != null -> 100 + openCat
    else -> openCat
}

/** 1 when moving forward ([to] > [from]), -1 when moving back, 0 when unchanged. */
internal fun pageSlideDirection(from: Int, to: Int): Int = when {
    to > from -> 1
    to < from -> -1
    else -> 0
}

@Composable
fun SettingsScreen(
    initial: DsSettings,
    onSave: (DsSettings) -> Unit,
    onEnableMicrophone: () -> Unit,
    onOpenKeyMapper: () -> Unit,
    onOpenMappingInfo: () -> Unit,
    onOpenSystemTools: () -> Unit,
    onBack: () -> Unit,
    subtitle: String? = null,
    onReset: (() -> Unit)? = null,
    gameRunning: Boolean = false,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val categories = settingsCategories(uiContext)
    var s by remember { mutableStateOf(initial) }
    var openCat by remember { mutableStateOf(-1) }
    var lastCat by remember { mutableStateOf(-1) }
    var homeSelection by remember { mutableStateOf(0) }
    var subPage by remember { mutableStateOf<String?>(null) }
    var confirmReset by remember { mutableStateOf(false) }
    val setS: (DsSettings) -> Unit = { s = it }
    val perGame = subtitle != null

    androidx.compose.runtime.LaunchedEffect(openCat, perGame) {
        if (openCat < 0) {
            ExternalInfoBus.show {
                ExternalCrumbInfo(
                    crumb = if (perGame) uiContext.getString(R.string.settings_settings_per_game) else uiContext.getString(R.string.settings_settings_global),
                    title = uiContext.getString(R.string.common_settings),
                    description = if (perGame) {
                        uiContext.getString(R.string.settings_changes_here_apply_only_to, subtitle ?: uiContext.getString(R.string.settings_this_game))
                    } else {
                        uiContext.getString(R.string.settings_defaults_for_every_game_that_has_no_settings)
                    },
                )
            }
        } else {
            val cat = categories[openCat]
            ExternalInfoBus.show {
                ExternalCrumbInfo(
                    crumb = (if (perGame) uiContext.getString(R.string.settings_settings_per_game_2) else uiContext.getString(R.string.common_settings_2)) + cat.title,
                    title = cat.title,
                    description = cat.summary,
                    icon = cat.icon,
                )
            }
        }
    }
    androidx.compose.runtime.DisposableEffect(Unit) { onDispose { ExternalInfoBus.clear() } }

    fun leave() { if (s != initial) onSave(s); onBack() }
    androidx.activity.compose.BackHandler {
        if (subPage != null) subPage = null
        else if (openCat >= 0) { lastCat = openCat; openCat = -1 } else leave()
    }

    if (openCat == 9) {
        LicensesScreen {
            lastCat = openCat
            openCat = -1
        }
        return
    }

    if (confirmReset && onReset != null) SeedlessConfirmDialog(
        title = uiContext.getString(R.string.settings_reset_to_global_settings),
        message = uiContext.getString(R.string.settings_this_discards_this_game_s_own_settings_and),
        confirmLabel = uiContext.getString(R.string.common_reset),
        onConfirm = { confirmReset = false; onReset(); onBack() },
        onDismiss = { confirmReset = false },
    )

    SeedlessScreenScaffold(
        title = if (openCat < 0) uiContext.getString(R.string.common_settings) else categories[openCat].title,
        subtitle = null,
        onBack = {
            when {
                subPage != null -> subPage = null
                openCat >= 0 -> { lastCat = openCat; openCat = -1 }
                else -> leave()
            }
        },
        hints = listOf(
            GamepadHint(null, uiContext.getString(R.string.common_navigate)),
            GamepadHint(uiContext.getString(R.string.button_a), if (openCat < 0) uiContext.getString(R.string.common_open) else uiContext.getString(R.string.common_change)),
            GamepadHint(uiContext.getString(R.string.button_b), uiContext.getString(R.string.common_back)),
        ),
    ) { pad ->
        val scroll = rememberScrollState()
        val center = remember { CenterScroll() }
        val sideMargin = if (LocalConfiguration.current.screenWidthDp >= 600) Spacing.xl else Spacing.l
        androidx.compose.runtime.LaunchedEffect(openCat) { if (openCat >= 0) scroll.scrollTo(0) }
        // Entry slide over the single content composition (no AnimatedContent:
        // it would double-compose the shared cursor/scroll registration).
        // Forward enters from End, back returns from Start; alpha rides along.
        // The new page starts at progress 0 (remember(pageKey)), so the frame
        // before SideEffect updates the direction is invisible (alpha = 0).
        val pageKey = settingsPageKey(openCat, subPage)
        var prevPageKey by remember { mutableIntStateOf(pageKey) }
        var pageDirState by remember { mutableIntStateOf(0) }
        val pageDir = pageDirState
        val pageEnter = remember(pageKey) { Animatable(0f) }
        SideEffect {
            if (prevPageKey != pageKey) {
                pageDirState = pageSlideDirection(prevPageKey, pageKey)
                prevPageKey = pageKey
            }
        }
        val pageSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>()
        LaunchedEffect(pageKey) {
            pageEnter.animateTo(1f, pageSpec)
        }
        Box(Modifier.fillMaxSize().padding(pad)) {
            Column(
                Modifier
                    .widthIn(max = SettingsMaxWidth)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .graphicsLayer {
                        alpha = pageEnter.value
                        translationX = (1f - pageEnter.value) * pageDir * 48.dp.toPx()
                    }
                    .verticalScrollbar(scroll, MaterialTheme.colorScheme.outline)
                    .centerScrollViewport(center)
                    .verticalScroll(scroll)
                    .padding(horizontal = sideMargin),
            ) {
                if (openCat < 0) {
                    val homeCursor = rememberMenuCursor(
                        count = categories.size,
                        columns = if (LocalConfiguration.current.screenWidthDp >= 600) 2 else 1,
                        initial = lastCat.coerceAtLeast(0),
                        onAccept = { i -> openCat = i },
                        onCancel = { leave() },
                    )
                    androidx.compose.runtime.LaunchedEffect(lastCat) {
                        if (lastCat in categories.indices) homeCursor.select(lastCat)
                    }
                    homeSelection = homeCursor.index
                    center.Drive(scroll, homeCursor.index)
                    ScopeBanner(perGame, subtitle)
                    if (onReset != null) ResetToGlobalCard { confirmReset = true }
                    val twoColumns = LocalConfiguration.current.screenWidthDp >= 600
                    if (twoColumns) {
                        categories.chunked(2).forEachIndexed { rowIndex, pair ->
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                                pair.forEachIndexed { colIndex, c ->
                                    val i = rowIndex * 2 + colIndex
                                    CategoryCard(
                                        c, i,
                                        Modifier.weight(1f).centerScrollTarget(center, i == homeSelection),
                                        i == homeSelection,
                                    ) {
                                        openCat = i
                                    }
                                }
                                if (pair.size == 1) Spacer(Modifier.weight(1f))
                            }
                        }
                    } else {
                        categories.forEachIndexed { i, c ->
                            CategoryCard(
                                c, i,
                                Modifier.centerScrollTarget(center, i == homeSelection),
                                i == homeSelection,
                            ) { openCat = i }
                        }
                    }
                } else {
                    val rowCursor = remember(openCat, subPage) { SettingsRowCursor() }
                    val c = rememberMenuCursor(
                        count = rowCursor.total.coerceAtLeast(1),
                        onAccept = { rowCursor.actions[rowCursor.selected]?.invoke() },
                        onCancel = {
                            if (subPage != null) subPage = null
                            else { lastCat = openCat; openCat = -1 }
                        },
                    )
                    androidx.compose.runtime.LaunchedEffect(c.index) { rowCursor.selected = c.index }
                    center.Drive(scroll, rowCursor.selected)
                    androidx.compose.runtime.CompositionLocalProvider(
                        LocalSettingsCrumb provides
                            (if (perGame) uiContext.getString(R.string.settings_settings_per_game_2) else uiContext.getString(R.string.common_settings_2)) + categories[openCat].title,
                        LocalSettingsRows provides rowCursor,
                        LocalCenterScroll provides center,
                    ) {
                    when (openCat) {
                        0 -> VideoSettings(s, setS, gameRunning)
                        1 -> ScreenSettings(s, setS, subPage) { subPage = it }
                        2 -> TouchSettings(s, setS, gameRunning)
                        3 -> PadSettings(s, setS, { onSave(s); onOpenKeyMapper() }, { onSave(s); onOpenMappingInfo() })
                        4 -> AudioSettings(s, setS, onEnableMicrophone)
                        5 -> SystemSettings(s, setS)
                        6 -> SaveSettings(s, setS)
                        7 -> AdvancedSettings(s, setS, !perGame, { uiContext.startActivity(android.content.Intent(uiContext, MultiplayerActivity::class.java)) }, { onSave(s); onOpenSystemTools() })
                        8 -> RaCategory()
                    }
                    }
                }
                Spacer(Modifier.height(Spacing.xl))
            }
        }
    }
}

@Composable private fun ScopeBanner(perGame: Boolean, subtitle: String?) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.s)
            .clip(MaterialTheme.shapes.small)
            .background(if (perGame) scheme.tertiaryContainer else scheme.surfaceContainerHigh)
            .padding(horizontal = Spacing.m, vertical = Spacing.s),
    ) {
        Text(
            text = if (perGame) uiContext.getString(R.string.settings_per_game_settings) else uiContext.getString(R.string.settings_global_settings),
            color = if (perGame) scheme.onTertiaryContainer else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelMediumEmphasized,
        )
        if (perGame && subtitle != null) {
            Text(
                text = uiContext.getString(R.string.detail_suffix, subtitle),
                color = scheme.onTertiaryContainer,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = Spacing.s),
            )
        }
    }
}

@Composable private fun ResetToGlobalCard(onClick: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val shape = MaterialTheme.shapes.small
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.s)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(scheme.errorContainer)
            .let { if (focused) it.border(2.dp, scheme.error, shape) else it }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Spacing.m, vertical = Spacing.m),
    ) {
        Icon(Icons.Rounded.RestartAlt, null, tint = scheme.onErrorContainer, modifier = Modifier.size(20.dp))
        Text(
            text = uiContext.getString(R.string.settings_reset_to_global_settings_2),
            color = scheme.onErrorContainer,
            style = MaterialTheme.typography.labelLargeEmphasized,
            modifier = Modifier.padding(start = Spacing.s),
        )
    }
}

@Composable private fun VideoSettings(s: DsSettings, set: (DsSettings) -> Unit, gameRunning: Boolean = false) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    Group(uiContext.getString(R.string.settings_performance), first = true)
    DropdownRow(uiContext.getString(R.string.settings_frameskip),
        if (s.dynamicRes) uiContext.getString(R.string.settings_off_while_dynamic_3d_resolution_is_on_the_two_never_run_together) else "",
        options.frameskipType, s.frameskipType, enabled = !s.dynamicRes) { set(s.withFrameskip(it)) }
    NumberFieldRow(uiContext.getString(R.string.settings_frameskip_value), uiContext.getString(R.string.settings_how_many_frames_to_skip_manual_mode_only),
        s.frameskipValue, 0, 9, "") { set(s.copy(frameskipValue = it)) }
    SwitchRow(uiContext.getString(R.string.settings_safe_frameskip), "",
        s.frameskipSafe) { set(s.copy(frameskipSafe = it)) }
    DropdownRow(uiContext.getString(R.string.settings_max_fast_forward_speed), "",
        options.ffwdSpeed, options.ffwdOrder.indexOf(s.ffwdSpeed).coerceAtLeast(0)) { pos -> set(s.copy(ffwdSpeed = options.ffwdOrder.getOrElse(pos) { 2 })) }
    SwitchRow(uiContext.getString(R.string.settings_fast_forward_as_toggle), "",
        s.fastForwardToggle) { set(s.copy(fastForwardToggle = it)) }
    SwitchRow(uiContext.getString(R.string.settings_fast_forward_indicator), "",
        s.showFfwdIndicator) { set(s.copy(showFfwdIndicator = it)) }

    Group(uiContext.getString(R.string.settings_3d_render))
    DropdownRow(uiContext.getString(R.string.settings_internal_3d_resolution),
        if (gameRunning) uiContext.getString(R.string.settings_locked_while_a_game_is_running_close_the_game_to_change_it) else uiContext.getString(R.string.settings_renders_3d_above_native_sharper_but_heavier_applies_when_you_open_the_next),
        options.internalRes, options.irOrder.indexOf(s.internalRes).coerceAtLeast(0), enabled = !gameRunning) { pos ->
        val idx = options.irOrder.getOrElse(pos) { 1 }
        set(s.copy(internalRes = idx, hires3D = idx > 0))
    }
    SwitchRow(uiContext.getString(R.string.settings_dynamic_3d_resolution),
        if (s.frameskipType != 0) uiContext.getString(R.string.settings_off_while_frameskip_is_on_the_two_never_run_together) else uiContext.getString(R.string.settings_drops_the_3d_resolution_one_step_when_the_game_falls_behind_and_raises_it_b),
        s.dynamicRes, enabled = s.frameskipType == 0) { set(s.withDynamicRes(it)) }
    SwitchRow(uiContext.getString(R.string.settings_multi_threaded_3d_render), "",
        s.threaded3D) { set(s.copy(threaded3D = it)) }
    SwitchRow(uiContext.getString(R.string.settings_16_bit_render), "",
        s.gl16bit) { set(s.copy(gl16bit = it)) }
    SwitchRow(uiContext.getString(R.string.settings_disable_edge_marking), "",
        s.disableEdgeMarking) { set(s.copy(disableEdgeMarking = it)) }
    SwitchRow(uiContext.getString(R.string.settings_interframe_blending), "",
        s.blend) { set(s.copy(blend = it)) }
    SwitchRow(uiContext.getString(R.string.settings_keep_main_screen_on_top), uiContext.getString(R.string.settings_forces_the_game_s_main_screen_to_always_be),
        s.fixMainScreen) { set(s.copy(fixMainScreen = it)) }

    Group(uiContext.getString(R.string.settings_on_screen))
    SwitchRow(uiContext.getString(R.string.settings_show_fps), "",
        s.showFps) { set(s.copy(showFps = it)) }
    SwitchRow(uiContext.getString(R.string.settings_show_3d_resolution), "",
        s.showScale) { set(s.copy(showScale = it)) }
    SwitchRow(uiContext.getString(R.string.settings_fps_with_transparent_background), "",
        s.fpsTransparent) { set(s.copy(fpsTransparent = it)) }
}

@Composable private fun ScreenSettings(
    s: DsSettings,
    set: (DsSettings) -> Unit,
    subPage: String?,
    onSubPage: (String?) -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    val presetOn = s.dualScreenPreset != DualScreenPresets.OFF
    val panelNote = DeviceProfiles.current(LocalContext.current)?.let { uiContext.getString(R.string.presets_panel_sizes_from_the_profile, it.name) } ?: ""
    if (subPage == PRESETS_PAGE) {
        Group(uiContext.getString(R.string.common_scaling), first = true)
        SwitchRow(uiContext.getString(R.string.common_keep_ds_ratio), "",
            s.dsKeepRatio, enabled = presetOn) { set(s.copy(dsKeepRatio = it)) }
        SwitchRow(uiContext.getString(R.string.presets_same_screen_size), panelNote,
            s.dsSameSize, enabled = presetOn) { set(s.copy(dsSameSize = it)) }
        SwitchRow(uiContext.getString(R.string.common_integer_scale), "",
            s.integerScale, enabled = presetOn) { set(s.copy(integerScale = it)) }
        val fill = presetOn && (s.dsKeepRatio || s.integerScale)
        val align = fill || (presetOn && s.dsSameSize)
        Group(uiContext.getString(R.string.common_this_device))
        SwitchRow(uiContext.getString(R.string.common_fill_width), "",
            s.dsIntFillW, enabled = fill) { set(s.copy(dsIntFillW = it)) }
        SwitchRow(uiContext.getString(R.string.common_fill_height), "",
            s.dsIntFillH, enabled = fill) { set(s.copy(dsIntFillH = it)) }
        DropdownRow(uiContext.getString(R.string.common_vertical_alignment), "",
            DualScreenPresets.alignLabels(uiContext), s.dsIntAlign, enabled = align) { set(s.copy(dsIntAlign = it)) }
        Group(uiContext.getString(R.string.common_external_display))
        SwitchRow(uiContext.getString(R.string.common_fill_width), "",
            s.dsExtFillW, enabled = fill) { set(s.copy(dsExtFillW = it)) }
        SwitchRow(uiContext.getString(R.string.common_fill_height), "",
            s.dsExtFillH, enabled = fill) { set(s.copy(dsExtFillH = it)) }
        DropdownRow(uiContext.getString(R.string.common_vertical_alignment), "",
            DualScreenPresets.alignLabels(uiContext), s.dsExtAlign, enabled = align) { set(s.copy(dsExtAlign = it)) }
        return
    }

    Group(uiContext.getString(R.string.common_dual_screen_presets), first = true)
    if (presetOn) {
        SectionNote(uiContext.getString(R.string.settings_some_settings_are_hidden_the_preset_owns_them))
    }
    DropdownRow(uiContext.getString(R.string.common_preset), "",
        DualScreenPresets.labels(uiContext), s.dualScreenPreset) { set(DualScreenPresets.apply(s, it)) }
    NavRow(uiContext.getString(R.string.settings_dualscreen_presets_config), "") {
        onSubPage(PRESETS_PAGE)
    }

    Group(uiContext.getString(R.string.settings_layout))
    if (!presetOn) {
        DropdownRow(uiContext.getString(R.string.settings_screen_layout), "",
            options.screenLayout, s.screenLayout) { set(s.copy(screenLayout = it)) }
        DropdownRow(uiContext.getString(R.string.settings_second_layout), "",
            options.screenLayout, s.screenLayout2) { set(s.copy(screenLayout2 = it)) }
    }
    DropdownRow(uiContext.getString(R.string.settings_rotation), "",
        options.rotation, s.rotationMode) { set(s.copy(rotationMode = it)) }
    DropdownRow(uiContext.getString(R.string.settings_image_filter), "",
        options.filter, options.filterValues.indexOf(s.filter).coerceAtLeast(0)) { set(s.copy(filter = options.filterValues[it])) }
    SwitchRow(uiContext.getString(R.string.common_swap_screens), "",
        s.swapScreens) { set(s.copy(swapScreens = it)) }
    if (!presetOn) {
        DropdownRow(uiContext.getString(R.string.settings_single_screen), "",
            options.singleScreen, if (!s.singleScreen) 0 else if (s.singleBottom) 2 else 1) {
            set(s.copy(singleScreen = it != 0, singleBottom = it == 2))
        }
        SwitchRow(uiContext.getString(R.string.common_integer_scale), "",
            s.integerScale) { set(s.copy(integerScale = it)) }
    }
    Group(uiContext.getString(R.string.common_external_display))
    if (!presetOn) {
        DropdownRow(uiContext.getString(R.string.settings_external_screen_mode), "",
            options.extDisplay, s.extDisplayType) { set(s.copy(extDisplayType = it)) }
        DropdownRow(uiContext.getString(R.string.settings_screen_on_external_display), "",
            options.extScreen, s.extDisplayScreen) { set(s.copy(extDisplayScreen = it)) }
    }
    NumberFieldRow(uiContext.getString(R.string.settings_external_display_border), "",
        s.extDisplayBorder, 0, 20, uiContext.getString(R.string.percent_unit)) { set(s.copy(extDisplayBorder = it)) }
    NumberFieldRow(uiContext.getString(R.string.settings_internal_screen_delay), uiContext.getString(R.string.settings_frames_to_hold_back_the_built_in_screen_so_it_lines_up_with_a_tv_monitor_th),
        s.extDisplayDelay, 0, 2, uiContext.getString(R.string.settings_frames)) { set(s.copy(extDisplayDelay = it)) }
}

@Composable private fun TouchSettings(s: DsSettings, set: (DsSettings) -> Unit, gameRunning: Boolean) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    Group(uiContext.getString(R.string.settings_appearance), first = true)
    DropdownRow(uiContext.getString(R.string.settings_pad_style), "",
        options.padStyle, s.padStyle) { set(s.copy(padStyle = it)) }
    SliderRow(uiContext.getString(R.string.settings_control_opacity), uiContext.getString(R.string.settings_transparency_of_the_buttons_at_0_they_re),
        (s.controllerAlpha * 100).toInt(), 0, 100, uiContext.getString(R.string.percent_unit)) { set(s.copy(controllerAlpha = it / 100f)) }
    SwitchRow(uiContext.getString(R.string.settings_show_start_select), "",
        s.showStartSelect) { set(s.copy(showStartSelect = it)) }
    DropdownRow(uiContext.getString(R.string.settings_menu_button_position), "",
        options.menuPos, s.menuButtonPos) { set(s.copy(menuButtonPos = it)) }

    Group(uiContext.getString(R.string.settings_behavior))
    SwitchRow(uiContext.getString(R.string.settings_low_latency),
        if (gameRunning) uiContext.getString(R.string.settings_locked_while_a_game_is_running_close_the_game_to_change_it)
        else uiContext.getString(R.string.settings_low_latency_description),
        s.lowLatency, enabled = !gameRunning) { set(s.copy(lowLatency = it)) }
    SwitchRow(uiContext.getString(R.string.settings_hide_when_a_gamepad_is_connected),
        "",
        s.hideControlsWithGamepad) { set(s.copy(hideControlsWithGamepad = it)) }
    SwitchRow(uiContext.getString(R.string.settings_vibrate_on_press), "",
        s.hapticFeedback) { set(s.copy(hapticFeedback = it)) }
    SwitchRow(uiContext.getString(R.string.settings_no_d_pad_diagonals), "",
        s.noDiagonals) { set(s.copy(noDiagonals = it)) }
    SwitchRow(uiContext.getString(R.string.settings_presses_touch_the_screen), "",
        s.touchThrough) { set(s.copy(touchThrough = it)) }
    SwitchRow(uiContext.getString(R.string.settings_disable_back_button), "",
        s.disableBackButton) { set(s.copy(disableBackButton = it)) }
    SliderRow(uiContext.getString(R.string.settings_d_pad_touch_zone), "",
        ((s.dpadModifier - 1f) * 50).toInt(), 0, 100, uiContext.getString(R.string.percent_unit)) { set(s.copy(dpadModifier = 1f + it / 50f)) }
    SliderRow(uiContext.getString(R.string.settings_button_touch_zone), "",
        ((s.buttonModifier - 1f) * 50).toInt(), 0, 100, uiContext.getString(R.string.percent_unit)) { set(s.copy(buttonModifier = 1f + it / 50f)) }

    Group(uiContext.getString(R.string.settings_special_buttons))
    DropdownRow(uiContext.getString(R.string.settings_special_button_i), "",
        options.extraFuncs, s.extraFunc1) { set(s.copy(extraFunc1 = it)) }
    DropdownRow(uiContext.getString(R.string.settings_special_button_ii), "",
        options.extraFuncs, s.extraFunc2) { set(s.copy(extraFunc2 = it)) }
    DropdownRow(uiContext.getString(R.string.settings_special_button_iii), "",
        options.extraFuncs, s.extraFunc3) { set(s.copy(extraFunc3 = it)) }
}

@Composable private fun PadSettings(
    s: DsSettings, set: (DsSettings) -> Unit, openKeyMapper: () -> Unit, openMappingInfo: () -> Unit
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    Group(uiContext.getString(R.string.settings_mapping), first = true)
    NavRow(uiContext.getString(R.string.settings_map_gamepad_buttons), "", openKeyMapper)
    NavRow(uiContext.getString(R.string.settings_view_controller_mapping), "", openMappingInfo)

    Group(uiContext.getString(R.string.settings_rumble_and_sticks))
    DropdownRow(uiContext.getString(R.string.settings_rumble_device), "",
        options.rumbleDev, s.rumbleDev) { set(s.copy(rumbleDev = it)) }
    DropdownRow(uiContext.getString(R.string.settings_right_stick_mode), "",
        options.analogStick, s.analogStickMode + 1) { set(s.copy(analogStickMode = it - 1)) }
    SwitchRow(uiContext.getString(R.string.settings_analog_triggers), "",
        s.analogTriggers) { set(s.copy(analogTriggers = it)) }
    SliderRow(uiContext.getString(R.string.settings_stick_deadzone), "",
        (s.analogDeadzone * 100).toInt(), 0, 100, uiContext.getString(R.string.percent_unit)) { set(s.copy(analogDeadzone = it / 100f)) }

    Group(uiContext.getString(R.string.settings_overlay))
    SwitchRow(uiContext.getString(R.string.settings_hide_already_mapped_buttons), "",
        s.disableMapped) { set(s.copy(disableMapped = it)) }
}

@Composable private fun AudioSettings(s: DsSettings, set: (DsSettings) -> Unit, onEnableMicrophone: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    Group(uiContext.getString(R.string.settings_sound), first = true)
    SwitchRow(uiContext.getString(R.string.settings_sound_enabled), "",
        s.soundEnabled) { set(s.copy(soundEnabled = it)) }
    SliderRow(uiContext.getString(R.string.settings_volume), "",
        s.volume, 0, 10, "") { set(s.copy(volume = it)) }
    DropdownRow(uiContext.getString(R.string.settings_audio_latency), uiContext.getString(R.string.settings_lower_more_responsive_higher_fewer_dropouts),
        options.audioLatency, s.audioLatency) { set(s.copy(audioLatency = it)) }

    Group(uiContext.getString(R.string.settings_microphone))
    SwitchRow(uiContext.getString(R.string.settings_use_device_microphone), "",
        s.micEnabled) { enabled ->
        set(s.copy(micEnabled = enabled))
        if (enabled) onEnableMicrophone()
    }
    DropdownRow(uiContext.getString(R.string.settings_microphone_level), "",
        options.micLevel, s.micLevel) { set(s.copy(micLevel = it)) }
}

@Composable private fun SystemSettings(s: DsSettings, set: (DsSettings) -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    Group(uiContext.getString(R.string.settings_ds_firmware), first = true)
    TextFieldRow(uiContext.getString(R.string.settings_nickname), "",
        s.firmwareNick, 10) { set(s.copy(firmwareNick = it)) }
    DropdownRow(uiContext.getString(R.string.settings_system_language), "",
        options.language, s.firmwareLanguage) { set(s.copy(firmwareLanguage = it)) }
    DropdownRow(uiContext.getString(R.string.settings_favorite_color), "",
        options.color, s.firmwareColor) { set(s.copy(firmwareColor = it)) }
    MonthDayPickerRow(uiContext.getString(R.string.settings_birthday), "",
        s.bdayMonth, s.bdayDay) { m, d -> set(s.copy(bdayMonth = m, bdayDay = d)) }

    Group(uiContext.getString(R.string.settings_hardware))
    DropdownRow(uiContext.getString(R.string.settings_slot_2_cartridge), "",
        options.slot2, s.slot2Type) { set(s.copy(slot2Type = it)) }
    SwitchRow(uiContext.getString(R.string.settings_use_system_time_rtc), "",
        s.rtcSystemTime) { set(s.copy(rtcSystemTime = it)) }
    SwitchRow(uiContext.getString(R.string.settings_custom_ds_clock), "",
        s.customClockEnable) { set(s.copy(customClockEnable = it)) }
    if (s.customClockEnable)
        DateTimeRow(uiContext.getString(R.string.settings_custom_date_time), "",
            s.customClock, true) { set(s.copy(customClock = it)) }
}

@Composable private fun SaveSettings(s: DsSettings, set: (DsSettings) -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val options = androidx.compose.runtime.remember(uiContext, androidx.compose.ui.platform.LocalConfiguration.current) { SettingsOptions(uiContext) }
    val ctx = androidx.compose.ui.platform.LocalContext.current
    val folderPicker = androidx.activity.compose.rememberLauncherForActivityResult(
        androidx.activity.result.contract.ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) {
            runCatching {
                ctx.contentResolver.takePersistableUriPermission(tree,
                    android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION or android.content.Intent.FLAG_GRANT_WRITE_URI_PERMISSION)
            }
            set(s.copy(saveLocation = SaveLocation.CUSTOM, saveFolder = tree.toString()))
        }
    }
    Group(uiContext.getString(R.string.settings_save_files), first = true)
    DropdownRow(uiContext.getString(R.string.settings_location), uiContext.getString(R.string.settings_where_game_saves_and_savestates_are_kept_next_to_the_rom_makes_them_visible),
        SaveLocation.labels(uiContext), s.saveLocation) { set(s.copy(saveLocation = it)) }
    if (s.saveLocation == SaveLocation.CUSTOM)
        NavRow(uiContext.getString(R.string.settings_custom_folder), SaveLocation.folderLabel(ctx)) { folderPicker.launch(null) }

    DropdownRow(uiContext.getString(R.string.settings_autosave), "",
        options.autosave, s.autosaveMode) { set(s.copy(autosaveMode = it)) }
    SwitchRow(uiContext.getString(R.string.settings_autoload_last_game), "",
        s.autoload) { set(s.copy(autoload = it)) }

    Group(uiContext.getString(R.string.settings_confirmations))
    SwitchRow(uiContext.getString(R.string.settings_confirm_state_overwrite), "",
        s.overwriteNeedsConfirm) { set(s.copy(overwriteNeedsConfirm = it)) }
    SwitchRow(uiContext.getString(R.string.settings_confirm_state_load), "",
        s.loadNeedsConfirm) { set(s.copy(loadNeedsConfirm = it)) }

    Group(uiContext.getString(R.string.settings_save_compatibility))
    DropdownRow(uiContext.getString(R.string.settings_rapid_fire_speed), "",
        options.autofire, s.autofireSpeed) { set(s.copy(autofireSpeed = it)) }
    SwitchRow(uiContext.getString(R.string.settings_include_game_save_in_state), "",
        s.backupInSavestates) { set(s.copy(backupInSavestates = it)) }
    SwitchRow(uiContext.getString(R.string.settings_raw_sav_format), "",
        s.rawSavFormat) { set(s.copy(rawSavFormat = it)) }
}

@Composable private fun AdvancedSettings(
    s: DsSettings, set: (DsSettings) -> Unit, globalSettings: Boolean,
    openWifi: () -> Unit, openTools: () -> Unit
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val ctx = LocalContext.current
    var boxArt by remember { mutableStateOf(BoxArt.isEnabled(ctx)) }
    var boxArtSize by remember { mutableStateOf(BoxArt.cacheSizeBytes(ctx)) }
    var confirmClear by remember { mutableStateOf(false) }
    if (confirmClear) SeedlessConfirmDialog(
        title = uiContext.getString(R.string.settings_clear_the_box_art_cache),
        message = uiContext.getString(R.string.settings_covers_will_be_downloaded_again_the_next_time),
        confirmLabel = uiContext.getString(R.string.common_clear),
        onConfirm = { BoxArt.clearCache(ctx); boxArtSize = 0L; confirmClear = false },
        onDismiss = { confirmClear = false },
    )

    Group(uiContext.getString(R.string.settings_diagnostics), first = true)
    SwitchRow(uiContext.getString(R.string.settings_diagnostic_log), uiContext.getString(R.string.settings_writes_seedlessds_log_in_your_first_rom_folder_device_library_screens_game),
        s.appLogFile) { set(s.copy(appLogFile = it)); if (it) com.seedlessds.app.AppLog.start(ctx, true) else com.seedlessds.app.AppLog.close() }

    Group(uiContext.getString(R.string.settings_performance))
    NumberFieldRow(uiContext.getString(R.string.settings_framerate_stabilizer), "",
        s.cpuLoad, 0, 300, "", step = 10) { set(s.copy(cpuLoad = it)) }
    SwitchRow(uiContext.getString(R.string.settings_sleep_on_render_thread), "",
        s.glThreadSleep) { set(s.copy(glThreadSleep = it)) }
    SwitchRow(uiContext.getString(R.string.settings_low_resolution_ui_textures), "",
        s.lowResTextures) { set(s.copy(lowResTextures = it)) }

    Group(uiContext.getString(R.string.settings_roms_and_data))
    SwitchRow(uiContext.getString(R.string.settings_unzip_zip_to_file), "",
        s.zipCaching) { set(s.copy(zipCaching = it)) }
    SwitchRow(uiContext.getString(R.string.settings_rom_auto_trim), "",
        s.autoTrim) { set(s.copy(autoTrim = it)) }
    SwitchRow(uiContext.getString(R.string.settings_preload_rom_to_ram), "",
        s.preloadRoms) { set(s.copy(preloadRoms = it)) }
    SwitchRow(uiContext.getString(R.string.settings_ignore_gamecard_limit), "",
        s.ignoreGamecardLimit) { set(s.copy(ignoreGamecardLimit = it)) }

    Group(uiContext.getString(R.string.settings_box_art))
    SwitchRow(
        uiContext.getString(R.string.settings_download_box_art),
        "",
        boxArt,
    ) { boxArt = it; BoxArt.setEnabled(ctx, it) }
    NavRow(
        uiContext.getString(R.string.settings_clear_box_art_cache),
        uiContext.getString(R.string.settings_currently, BoxArt.formatSize(uiContext, boxArtSize)),
    ) { confirmClear = true }

    Group(uiContext.getString(R.string.settings_cheats_and_scripting))
    SwitchRow(uiContext.getString(R.string.settings_enable_cheats), "",
        s.cheatsEnabled) { set(s.copy(cheatsEnabled = it)) }
    SwitchRow(uiContext.getString(R.string.settings_enable_lua_scripts), "",
        s.luaEnabled) { set(s.copy(luaEnabled = it)) }
    SwitchRow(uiContext.getString(R.string.settings_auto_snap_in_control_editor), "",
        s.smartEdit) { set(s.copy(smartEdit = it)) }

    Group(uiContext.getString(R.string.settings_system))
    NavRow(uiContext.getString(R.string.common_system_tools), "", openTools)
    NavRow(uiContext.getString(R.string.settings_multiplayer_wifi), "", openWifi)

    if (globalSettings) {
        var alternative by remember { mutableStateOf(LauncherIcon.isAlternative(ctx)) }
        var changing by remember { mutableStateOf(false) }
        val scope = rememberCoroutineScope()
        Group(uiContext.getString(R.string.settings_appearance))
        SwitchRow(uiContext.getString(R.string.settings_use_alt_app_icon),
            "", alternative, enabled = !changing) { value ->
            changing = true
            scope.launch {
                try {
                    withContext(Dispatchers.IO) { LauncherIcon.setAlternative(ctx, value) }
                    alternative = LauncherIcon.isAlternative(ctx)
                } catch (e: Exception) {
                    if (e is kotlinx.coroutines.CancellationException) throw e
                    android.widget.Toast.makeText(ctx, R.string.settings_alt_app_icon_error, android.widget.Toast.LENGTH_SHORT).show()
                } finally {
                    changing = false
                }
            }
        }
    }
}

@Composable private fun RaCategory() {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val loggedIn by RetroAchievements.loggedIn
    val status = RetroAchievements.statusMsg.value
    var st by remember { mutableStateOf(RetroAchievements.settings) }
    fun save(n: RaSettings) { st = n; RetroAchievements.saveSettings(n) }

    val scheme = MaterialTheme.colorScheme
    Group(uiContext.getString(R.string.settings_account), first = true)
    if (loggedIn) {
        RaProfileCard(
            username = RetroAchievements.username.value ?: uiContext.getString(R.string.unknown_symbol),
            avatarUrl = RetroAchievements.userAvatar.value,
            hardcore = RetroAchievements.scoreHardcore.value,
            casual = RetroAchievements.score.value,
            onSignOut = { RetroAchievements.logout() },
        )
    } else {
        var user by remember { mutableStateOf("") }
        var pass by remember { mutableStateOf("") }
        SettingSlab {
            Column(verticalArrangement = Arrangement.spacedBy(Spacing.s)) {
                RaField(user, { user = it }, uiContext.getString(R.string.settings_retroachievements_username))
                RaField(pass, { pass = it }, uiContext.getString(R.string.settings_password), password = true)
                SeedlessButton(
                    text = uiContext.getString(R.string.settings_sign_in),
                    accent = scheme.primary,
                    onClick = { RetroAchievements.login(user.trim(), pass) },
                    enabled = user.isNotBlank() && pass.isNotBlank(),
                    fillWidth = true,
                )
                Text(
                    text = uiContext.getString(R.string.settings_your_password_is_not_saved_only_an_encrypted),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
    if (status.isNotEmpty() && !loggedIn) Text(
        text = status,
        color = scheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall.copy(fontFamily = SeedlessMono),
        modifier = Modifier.padding(start = Spacing.xs, top = Spacing.xs, bottom = 2.dp),
    )

    Group(uiContext.getString(R.string.common_achievements))
    SwitchRow(uiContext.getString(R.string.settings_enable_retroachievements), "",
        st.enabled) { save(st.copy(enabled = it)) }
    SwitchRow(uiContext.getString(R.string.settings_notification_on_unlock), "",
        st.notifications) { save(st.copy(notifications = it)) }
    SwitchRow(uiContext.getString(R.string.settings_sound_on_unlock), "",
        st.sound) { save(st.copy(sound = it)) }

    Group(uiContext.getString(R.string.settings_advanced))
    SwitchRow(uiContext.getString(R.string.settings_encore_mode), "",
        st.encore) { save(st.copy(encore = it)) }
    SwitchRow(uiContext.getString(R.string.settings_unofficial_achievements), "",
        st.unofficial) { save(st.copy(unofficial = it)) }
    SwitchRow(uiContext.getString(R.string.settings_spectator_mode), "",
        st.spectator) { save(st.copy(spectator = it)) }

    Group(uiContext.getString(R.string.settings_debug))
    SwitchRow(uiContext.getString(R.string.settings_show_rich_presence_on_screen),
        "",
        st.showRichPresence) { save(st.copy(showRichPresence = it)) }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable private fun RaField(
    value: String, onChange: (String) -> Unit, label: String, password: Boolean = false
) {
    val scheme = MaterialTheme.colorScheme
    // State-based fields (material3 1.5): the String callback contract is
    // kept by reporting edits and re-syncing if the caller replaces value.
    val state = rememberTextFieldState(initialText = value)
    androidx.compose.runtime.LaunchedEffect(state.text) {
        val text = state.text.toString()
        if (text != value) onChange(text)
    }
    androidx.compose.runtime.LaunchedEffect(value) {
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    val colors = androidx.compose.material3.TextFieldDefaults.colors(
        focusedTextColor = scheme.onSurface,
        unfocusedTextColor = scheme.onSurface,
        focusedContainerColor = scheme.surfaceContainerHigh,
        unfocusedContainerColor = scheme.surfaceContainerHigh,
        cursorColor = scheme.primary,
        focusedIndicatorColor = scheme.primary,
        unfocusedIndicatorColor = scheme.outlineVariant,
        focusedLabelColor = scheme.primary,
        unfocusedLabelColor = scheme.onSurfaceVariant,
    )
    if (password) {
        OutlinedSecureTextField(
            state = state,
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            shape = MaterialTheme.shapes.small,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
            colors = colors,
            modifier = Modifier.fillMaxWidth(),
        )
    } else {
        OutlinedTextField(
            state = state,
            label = { Text(label, style = MaterialTheme.typography.labelMedium) },
            lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
            shape = MaterialTheme.shapes.small,
            textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
            colors = colors,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3ExpressiveApi::class)
@Composable private fun CategoryCard(
    c: Cat,
    index: Int,
    modifier: Modifier = Modifier,
    selected: Boolean = false,
    onClick: () -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val focusedByPointer by interactionSource.collectIsFocusedAsState()
    val focused = selected || focusedByPointer
    // Touch press feedback only: gamepad focus (selected) never scales.
    val pressed by interactionSource.collectIsPressedAsState()
    val pressScale by animateFloatAsState(
        targetValue = if (pressed) 0.98f else 1f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec<Float>(), label = "catPress")
    val shape = MaterialTheme.shapes.medium
    val bg by androidx.compose.animation.animateColorAsState(
        targetValue = if (focused) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "catBg")
    val cardBorder by androidx.compose.animation.animateColorAsState(
        targetValue = if (focused) scheme.primary else scheme.outlineVariant,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "catBorder")
    val tileBg by androidx.compose.animation.animateColorAsState(
        targetValue = if (focused) scheme.primaryContainer else scheme.surfaceContainerHigh,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "catTileBg")
    val crumb = LocalSettingsCrumb.current
    androidx.compose.runtime.LaunchedEffect(focused) {
        if (focused) ExternalInfoBus.show {
            ExternalSettingInfo(title = c.title, description = c.summary, crumb = crumb, icon = c.icon)
        }
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = Spacing.s)
            .heightIn(min = 56.dp)
            .clip(shape)
            .background(bg)
            .border(if (focused) 2.dp else 1.dp, cardBorder, shape)
            .graphicsLayer { scaleX = pressScale; scaleY = pressScale }
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
    ) {
        val tileShape = MaterialTheme.shapes.medium
        Box(
            Modifier
                .size(40.dp)
                .clip(tileShape)
                .background(tileBg),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                c.icon, null,
                tint = if (focused) scheme.onPrimaryContainer else scheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
        Text(
            text = c.title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleMediumEmphasized,
            modifier = Modifier.weight(1f).padding(start = Spacing.m, end = Spacing.s),
        )
    }
}

@Composable private fun RaProfileCard(
    username: String,
    avatarUrl: String?,
    hardcore: Int,
    casual: Int,
    onSignOut: () -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.medium
    val fmt = remember { java.text.NumberFormat.getIntegerInstance() }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 2.dp)
            .clip(shape)
            .background(scheme.surfaceContainerHigh)
            .border(1.dp, scheme.tertiaryContainer, shape)
            .padding(Spacing.l),
    ) {
        coil.compose.AsyncImage(
            model = avatarUrl ?: "https://media.retroachievements.org/UserPic/$username.png",
            contentDescription = null,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(scheme.tertiaryContainer),
        )
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                text = username,
                color = scheme.onSurface,
                style = MaterialTheme.typography.titleLarge,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = Spacing.xs),
            )
            Row(Modifier.padding(top = Spacing.s), verticalAlignment = Alignment.CenterVertically) {
                ScorePill(
                    uiContext.getString(R.string.settings_hardcore, fmt.format(hardcore)),
                    scheme.tertiaryContainer, scheme.onTertiaryContainer,
                )
                Box(Modifier.padding(start = Spacing.xs)) {
                    ScorePill(
                        uiContext.getString(R.string.settings_casual, fmt.format(casual)),
                        scheme.surfaceContainerHighest, scheme.onSurfaceVariant,
                    )
                }
            }
        }
        SeedlessButton(uiContext.getString(R.string.settings_sign_out), scheme.surfaceContainerHigh, onSignOut)
    }
}

@Composable private fun ScorePill(
    text: String,
    containerColor: androidx.compose.ui.graphics.Color,
    contentColor: androidx.compose.ui.graphics.Color,
) {
    Text(
        text = text,
        color = contentColor,
        style = MaterialTheme.typography.labelSmallEmphasized,
        modifier = Modifier
            .clip(MaterialTheme.shapes.extraSmall)
            .background(containerColor)
            .padding(horizontal = Spacing.s, vertical = Spacing.xs),
    )
}

@Composable private fun SectionNote(text: String) {
    Text(
        text = text,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.bodySmall,
        modifier = Modifier.fillMaxWidth().padding(start = Spacing.xs, end = Spacing.xs, bottom = Spacing.s),
    )
}

@Composable private fun Group(title: String, first: Boolean = false) {
    SeedlessSectionLabel(
        title,
        Modifier.fillMaxWidth().semantics { heading() },
        top = if (first) Spacing.s else Spacing.xl,
    )
}

@Composable private fun SettingSlab(
    onClick: (() -> Unit)? = null,
    external: (@Composable () -> Unit)? = null,
    switchChecked: Boolean? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val rows = LocalSettingsRows.current
    val myIndex = remember { rows?.let { it.next++ } ?: -1 }
    androidx.compose.runtime.SideEffect {
        if (rows != null && rows.total < rows.next) rows.total = rows.next
        if (rows != null && myIndex >= 0 && onClick != null) rows.actions[myIndex] = onClick
    }
    val interactionSource = remember { MutableInteractionSource() }
    val focusedByPointer by interactionSource.collectIsFocusedAsState()
    val focused = if (rows != null) rows.selected == myIndex else focusedByPointer
    val center = LocalCenterScroll.current
    if (external != null) {
        androidx.compose.runtime.LaunchedEffect(focused) {
            if (focused) ExternalInfoBus.show(external)
        }
    }
    // Segmented corners follow the slab's position in the page (myIndex/total
    // from SettingsRowCursor); the focused slab morphs to the focused shape
    // (all corners large) instead of filling with primaryContainer.
    val segmented = if (rows != null && myIndex >= 0) {
        ListItemDefaults.segmentedShapes(myIndex, rows.total.coerceAtLeast(myIndex + 1))
    } else {
        null
    }
    val shape = if (segmented != null) {
        if (focused) segmented.focusedShape else segmented.shape
    } else {
        MaterialTheme.shapes.small
    }
    // Focus colors animate like CategoryCard; the border width stays a cut.
    val slabBg by animateColorAsState(
        targetValue = if (focused) scheme.surfaceContainerHigh else scheme.surfaceContainerLow,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "slabBg")
    val slabBorder by animateColorAsState(
        targetValue = if (focused) scheme.primary else scheme.outlineVariant,
        animationSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Color>(), label = "slabBorder")
    // Switch rows: the slab is the single toggle target (Role.Switch) and the
    // inner switch stays visual-only, mirroring SeedlessToggleRow. The slab
    // still registers in SettingsRowCursor, unlike SeedlessRow/LocalRowCursor.
    val slabAction = onClick
    val switchSemantics = if (switchChecked != null) {
        Modifier.semantics(mergeDescendants = true) {
            role = Role.Switch
            toggleableState = ToggleableState(switchChecked)
            if (slabAction != null) onClick { slabAction?.invoke(); true }
        }
    } else {
        Modifier
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .then(switchSemantics)
            .centerScrollTarget(center, focused && rows != null)
            .padding(bottom = 2.dp)
            .heightIn(min = 48.dp)
            .clip(shape)
            .background(slabBg)
            .border(if (focused) 2.dp else 1.dp, slabBorder, shape)
            .let {
                if (onClick != null) {
                    it.clickable(interactionSource = interactionSource, indication = null, onClick = onClick)
                } else {
                    it
                }
            }
            .padding(horizontal = Spacing.l, vertical = Spacing.m),
        content = content,
    )
}

@Composable private fun externalFor(title: String, desc: String): @Composable () -> Unit {
    val defaultCrumb = androidx.compose.ui.res.stringResource(R.string.common_settings)
    val crumb = LocalSettingsCrumb.current.ifEmpty { defaultCrumb }
    return { ExternalSettingInfo(title = title, description = desc, crumb = crumb) }
}

private val LocalSettingsCrumb = androidx.compose.runtime.compositionLocalOf { "" }

private const val PRESETS_PAGE = "presets"

private class SettingsRowCursor {
    var next = 0
    var selected by androidx.compose.runtime.mutableIntStateOf(0)
    var total by androidx.compose.runtime.mutableIntStateOf(0)
    val actions = HashMap<Int, () -> Unit>()
}

private val LocalSettingsRows = androidx.compose.runtime.compositionLocalOf<SettingsRowCursor?> { null }

@Composable private fun RowText(title: String, desc: String, modifier: Modifier = Modifier) {
    val scheme = MaterialTheme.colorScheme
    Column(modifier) {
        Text(
            text = title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleSmall,
        )
        if (desc.isNotBlank()) {
            Text(
                text = desc,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = Spacing.xs),
            )
        }
    }
}

@Composable private fun SwitchRow(
    title: String,
    desc: String,
    value: Boolean,
    enabled: Boolean = true,
    onChange: (Boolean) -> Unit,
) {
    SettingSlab(
        onClick = if (enabled) ({ onChange(!value) }) else null,
        external = externalFor(title, desc),
        switchChecked = value,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m).alpha(if (enabled) 1f else 0.4f))
            // Visual only: the row above owns the single Role.Switch toggle.
            SeedlessSwitch(
                checked = value,
                onCheckedChange = null,
                enabled = enabled,
                modifier = Modifier.alpha(if (enabled) 1f else 0.4f),
            )
        }
    }
}

@Composable private fun SliderRow(
    title: String, desc: String, value: Int, min: Int, max: Int, unit: String, onChange: (Int) -> Unit
) {
    val uiContext = LocalContext.current
    val scheme = MaterialTheme.colorScheme
    SettingSlab(external = externalFor(title, desc)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
            Text(
                text = uiContext.getString(R.string.slider_value_unit, value, unit),
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFamily = SeedlessMono),
            )
        }
        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = min.toFloat()..max.toFloat(),
            steps = (max - min - 1).coerceAtLeast(0),
            colors = androidx.compose.material3.SliderDefaults.colors(
                thumbColor = scheme.primary,
                activeTrackColor = scheme.primary,
                inactiveTrackColor = scheme.surfaceContainerHighest,
                activeTickColor = Color.Transparent,
                inactiveTickColor = Color.Transparent,
            ),
            modifier = Modifier.padding(top = Spacing.xs),
        )
    }
}

@Composable private fun NumberFieldRow(
    title: String, desc: String, value: Int, min: Int, max: Int, unit: String,
    step: Int = 1, onChange: (Int) -> Unit
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    SettingSlab(external = externalFor(title, desc)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
            // Connected stepper: minus, value and plus share one
            // surfaceContainerHighest strip; outer corners are large,
            // inner corners use the small token.
            Row(verticalAlignment = Alignment.CenterVertically) {
                StepperButton(Icons.Rounded.Remove, uiContext.getString(R.string.settings_decrease), value > min, leading = true) {
                    onChange((value - step).coerceIn(min, max))
                }
                Box(
                    Modifier
                        .width(56.dp)
                        .height(48.dp)
                        .background(scheme.surfaceContainerHighest),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = uiContext.getString(R.string.slider_value_unit, value, unit),
                        color = scheme.onSurfaceVariant,
                        style = MaterialTheme.typography.labelMediumEmphasized.copy(fontFamily = SeedlessMono),
                        textAlign = TextAlign.Center,
                    )
                }
                StepperButton(Icons.Rounded.Add, uiContext.getString(R.string.settings_increase), value < max, leading = false) {
                    onChange((value + step).coerceIn(min, max))
                }
            }
        }
    }
}

private fun cornerOf(shape: Shape, fallback: androidx.compose.ui.unit.Dp): CornerSize =
    (shape as? RoundedCornerShape)?.topStart ?: CornerSize(fallback)

@Composable private fun StepperButton(
    icon: ImageVector, label: String, enabled: Boolean, leading: Boolean, onClick: () -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    val outer = cornerOf(MaterialTheme.shapes.large, 16.dp)
    val inner = cornerOf(MaterialTheme.shapes.extraSmall, 4.dp)
    val shape = if (leading) {
        RoundedCornerShape(topStart = outer, bottomStart = outer, topEnd = inner, bottomEnd = inner)
    } else {
        RoundedCornerShape(topStart = inner, bottomStart = inner, topEnd = outer, bottomEnd = outer)
    }
    Box(
        Modifier
            .size(48.dp)
            .clip(shape)
            .background(scheme.surfaceContainerHighest)
            .alpha(if (enabled) 1f else 0.4f)
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { Icon(icon, label, tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp)) }
}

@Composable private fun DropdownRow(
    title: String, desc: String, options: List<String>, selected: Int,
    enabled: Boolean = true, onSelect: (Int) -> Unit
) {
    val scheme = MaterialTheme.colorScheme
    var open by remember { mutableStateOf(false) }
    val idx = selected.coerceIn(0, options.lastIndex)
    SettingSlab(
        onClick = if (enabled) ({ open = true }) else null,
        external = externalFor(title, desc),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.alpha(if (enabled) 1f else 0.4f),
        ) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
            Text(
                text = options[idx],
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLargeEmphasized,
                textAlign = TextAlign.End,
                maxLines = 2,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 128.dp),
            )
        }
    }
    if (open) SeedlessChoiceDialog(
        title = title,
        options = options,
        selectedIndex = idx,
        onSelect = onSelect,
        onDismiss = { open = false },
    )
}

@Composable private fun NavRow(title: String, desc: String, onClick: () -> Unit) {
    SettingSlab(onClick = onClick, external = externalFor(title, desc)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable private fun TextFieldRow(title: String, desc: String, value: String, maxLen: Int, onChange: (String) -> Unit) {
    val scheme = MaterialTheme.colorScheme
    // State-based field keeping the old contract: edits go through
    // onChange(String), the length cap reverts to the last valid text, and
    // external replacements are synced into the field.
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val state = rememberTextFieldState(initialText = value)
    var lastValid by remember { mutableStateOf(value) }
    androidx.compose.runtime.LaunchedEffect(state.text) {
        val text = state.text.toString()
        if (text.length <= maxLen) {
            lastValid = text
            if (text != value) onChange(text)
        } else {
            state.setTextAndPlaceCursorAtEnd(lastValid)
        }
    }
    androidx.compose.runtime.LaunchedEffect(value) {
        lastValid = value
        if (state.text.toString() != value) state.setTextAndPlaceCursorAtEnd(value)
    }
    SettingSlab {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Spacing.m),
        ) {
            RowText(title, desc, Modifier.weight(1f))
            OutlinedTextField(
                state = state,
                lineLimits = androidx.compose.foundation.text.input.TextFieldLineLimits.SingleLine,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    imeAction = androidx.compose.ui.text.input.ImeAction.Done,
                ),
                // M3 1.5 state-based overload: onKeyboardAction is a
                // KeyboardActionHandler receiving performDefaultAction.
                onKeyboardAction = { performDefaultAction ->
                    focusManager.clearFocus()
                    performDefaultAction()
                },
                shape = MaterialTheme.shapes.small,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = scheme.onSurface),
                colors = androidx.compose.material3.TextFieldDefaults.colors(
                    focusedTextColor = scheme.onSurface,
                    unfocusedTextColor = scheme.onSurface,
                    focusedContainerColor = scheme.surfaceContainerHigh,
                    unfocusedContainerColor = scheme.surfaceContainerHigh,
                    cursorColor = scheme.primary,
                    focusedIndicatorColor = scheme.primary,
                    unfocusedIndicatorColor = scheme.outlineVariant,
                    focusedLabelColor = scheme.primary,
                    unfocusedLabelColor = scheme.onSurfaceVariant,
                ),
                modifier = Modifier.width(150.dp),
            )
        }
    }
}

private fun months(uiContext: android.content.Context) = listOf(uiContext.getString(R.string.settings_january), uiContext.getString(R.string.settings_february), uiContext.getString(R.string.settings_march), uiContext.getString(R.string.settings_april), uiContext.getString(R.string.settings_may), uiContext.getString(R.string.settings_june),
    uiContext.getString(R.string.settings_july), uiContext.getString(R.string.settings_august), uiContext.getString(R.string.settings_september), uiContext.getString(R.string.settings_october), uiContext.getString(R.string.settings_november), uiContext.getString(R.string.settings_december))
private fun daysInMonth(m: Int) = when (m) { 2 -> 29; 4, 6, 9, 11 -> 30; else -> 31 }

@Composable private fun MonthDayPickerRow(
    title: String, desc: String, month: Int, day: Int, onChange: (Int, Int) -> Unit
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val monthNames = months(uiContext)
    var open by remember { mutableStateOf(false) }
    val mCur = month.coerceIn(1, 12)
    SettingSlab(onClick = { open = true }, external = externalFor(title, desc)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
            Text(
                uiContext.getString(R.string.birthday_month_day, monthNames[mCur - 1], day),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLargeEmphasized,
                textAlign = TextAlign.End, modifier = Modifier.width(120.dp),
            )
        }
    }
    if (open) {
        var m by remember { mutableStateOf(mCur) }
        var d by remember { mutableStateOf(day.coerceIn(1, daysInMonth(mCur))) }
        AlertDialog(
            onDismissRequest = { open = false },
            title = { Text(title, style = MaterialTheme.typography.titleLarge) },
            text = {
                Row(Modifier.height(240.dp), horizontalArrangement = Arrangement.spacedBy(Spacing.s)) {
                    val mScroll = rememberScrollState()
                    Column(Modifier.weight(1f)
                        .verticalScrollbar(mScroll, MaterialTheme.colorScheme.outline)
                        .verticalScroll(mScroll)) {
                        monthNames.forEachIndexed { i, name ->
                            val monthSelected = m == i + 1
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable {
                                    m = i + 1; if (d > daysInMonth(m)) d = daysInMonth(m)
                                }.padding(vertical = Spacing.s),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = monthSelected, onClick = {
                                    m = i + 1; if (d > daysInMonth(m)) d = daysInMonth(m)
                                })
                                Text(
                                    name,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = if (monthSelected) MaterialTheme.typography.bodyLargeEmphasized else MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(start = Spacing.xs),
                                )
                            }
                        }
                    }
                    val dScroll = rememberScrollState()
                    Column(Modifier.width(96.dp)
                        .verticalScrollbar(dScroll, MaterialTheme.colorScheme.outline)
                        .verticalScroll(dScroll)) {
                        for (dd in 1..daysInMonth(m)) {
                            val daySelected = d == dd
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 48.dp).clickable { d = dd }.padding(vertical = Spacing.s),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(selected = daySelected, onClick = { d = dd })
                                Text(
                                    dd.toString(),
                                    color = MaterialTheme.colorScheme.onSurface,
                                    style = if (daySelected) MaterialTheme.typography.bodyLargeEmphasized else MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier.padding(start = Spacing.xs),
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { onChange(m, d); open = false }) { Text(uiContext.getString(R.string.common_ok)) } },
            dismissButton = { TextButton(onClick = { open = false }) { Text(uiContext.getString(R.string.common_cancel)) } }
        )
    }
}

@Composable private fun DateTimeRow(
    title: String, desc: String, epochMillis: Long, enabled: Boolean, onChange: (Long) -> Unit
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val ctx = LocalContext.current
    val label = if (epochMillis <= 0L) uiContext.getString(R.string.settings_not_set) else {
        val date = java.util.Date(epochMillis)
        uiContext.getString(R.string.date_time_value, android.text.format.DateFormat.getDateFormat(ctx).format(date),
            android.text.format.DateFormat.getTimeFormat(ctx).format(date))
    }
    SettingSlab(
        onClick = if (enabled) {
            {
                val c = java.util.Calendar.getInstance().apply { if (epochMillis > 0L) timeInMillis = epochMillis }
                android.app.DatePickerDialog(ctx, { _, y, mo, dy ->
                    android.app.TimePickerDialog(ctx, { _, h, mi ->
                        val out = java.util.Calendar.getInstance()
                        out.set(y, mo, dy, h, mi, 0)
                        out.set(java.util.Calendar.MILLISECOND, 0)
                        onChange(out.timeInMillis)
                    }, c.get(java.util.Calendar.HOUR_OF_DAY), c.get(java.util.Calendar.MINUTE),
                        android.text.format.DateFormat.is24HourFormat(ctx)).show()
                }, c.get(java.util.Calendar.YEAR), c.get(java.util.Calendar.MONTH),
                    c.get(java.util.Calendar.DAY_OF_MONTH)).show()
            }
        } else {
            null
        },
        external = externalFor(title, desc),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.alpha(if (enabled) 1f else 0.4f),
        ) {
            RowText(title, desc, Modifier.weight(1f).padding(end = Spacing.m))
            Text(
                label,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.labelLargeEmphasized,
                textAlign = TextAlign.End, modifier = Modifier.width(120.dp),
            )
        }
    }
}
