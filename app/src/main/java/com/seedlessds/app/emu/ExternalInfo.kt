package com.seedlessds.app.emu

import com.seedlessds.app.R
import android.app.Presentation
import android.content.Context
import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.WindowManager
import android.view.ViewTreeObserver
import androidx.core.content.ContextCompat
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.Observer
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.Image
import coil.compose.AsyncImage
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.ui.draw.alpha
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

class ExternalInfoPresentation(
    private val activity: ComponentActivity,
    display: Display,
) : Presentation(activity, display) {

    private val content = mutableStateOf<(@Composable () -> Unit)?>(null)

    fun setInfoContent(block: (@Composable () -> Unit)?) {
        content.value = block
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window?.addFlags(
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL,
        )
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(activity)
            setViewTreeViewModelStoreOwner(activity)
            setViewTreeSavedStateRegistryOwner(activity)
            setContent {
                SeedlessTheme(isDarkTheme = true) {
                    Box(Modifier.fillMaxSize().background(SeedlessColors.tvBg)) {
                        content.value?.invoke() ?: ExternalIdleInfo()
                    }
                }
            }
        }
        setContentView(composeView)
    }
}

class ExternalInfoController(private val activity: ComponentActivity) {
    companion object {
        private val reservedPanels = MutableLiveData<Map<Any, Int>>(emptyMap())

        internal fun reservePanel(owner: Any, displayId: Int?) {
            val current = reservedPanels.value.orEmpty()
            if (current[owner] == displayId) return
            reservedPanels.value = if (displayId == null) current - owner else current + (owner to displayId)
        }
    }

    private val panelObserver = Observer<Map<Any, Int>> { refresh() }


    private var presentation: ExternalInfoPresentation? = null
    private var attached = false
    private var currentContent: (@Composable () -> Unit)? = null

    private val displayManager: DisplayManager
        get() = activity.getSystemService(Context.DISPLAY_SERVICE) as DisplayManager

    private val displayListener = object : DisplayManager.DisplayListener {
        override fun onDisplayAdded(displayId: Int) = refresh()
        override fun onDisplayRemoved(displayId: Int) = refresh()
        override fun onDisplayChanged(displayId: Int) = refresh()
    }

    private val focusListener = ViewTreeObserver.OnWindowFocusChangeListener { refresh() }

    fun attach() {
        if (attached) return
        attached = true
        reservedPanels.observe(activity, panelObserver)
        activity.window.decorView.viewTreeObserver.addOnWindowFocusChangeListener(focusListener)
        displayManager.registerDisplayListener(displayListener, null)
        refresh()
    }

    fun detach() {
        attached = false
        reservedPanels.removeObserver(panelObserver)
        activity.window.decorView.viewTreeObserver.removeOnWindowFocusChangeListener(focusListener)
        runCatching { displayManager.unregisterDisplayListener(displayListener) }
        presentation?.dismiss()
        presentation = null
    }

    fun setContent(block: (@Composable () -> Unit)?) {
        currentContent = block
        presentation?.setInfoContent(block)
    }

    private fun isRealDisplay(d: Display): Boolean =
        d.state == Display.STATE_ON && (d.flags and Display.FLAG_PRIVATE) == 0

    private fun refresh() {
        if (!attached) return
        val ownId = ContextCompat.getDisplayOrDefault(activity).displayId
        val display = if (activity.hasWindowFocus()) displayManager
            .getDisplays(DisplayManager.DISPLAY_CATEGORY_PRESENTATION)
            .firstOrNull { it.displayId != ownId && it.isValid && isRealDisplay(it) && it.displayId !in reservedPanels.value.orEmpty().values } else null
        if (display == null) {
            presentation?.dismiss()
            presentation = null
            return
        }
        if (presentation?.display?.displayId == display.displayId) return
        presentation?.dismiss()
        presentation = ExternalInfoPresentation(activity, display).also {
            it.setInfoContent(currentContent)
            runCatching { it.show() }
        }
    }
}

@Composable
fun ExternalIdleInfo() {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize(),
    ) {
        SeedlessLogo(width = 84.dp)
        Spacer(Modifier.height(Spacing.l))
        SeedlessWordmark(fontSize = MaterialTheme.typography.displayLarge.fontSize)
    }
}

@Composable
fun ExternalLibraryGameInfo(
    title: String,
    icon: ImageBitmap?,
    coverUrl: String? = null,
    raIconUrl: String? = null,
    platformLabel: String,
    profile: String,
    favorite: Boolean,
    hasAchievements: Boolean,
    playTimeLabel: String?,
    continueSlot: Int?,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().background(gameGradient(title)).scanlines(0.03f))
        val backdropUrl = coverUrl ?: raIconUrl
        if (backdropUrl != null) {
            AsyncImage(
                model = BoxArt.imageRequest(uiContext, backdropUrl).build(),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.45f,
                modifier = Modifier.fillMaxSize().blur(20.dp),
            )
        } else if (icon != null) {
            Image(
                bitmap = icon,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                alpha = 0.45f,
                modifier = Modifier.fillMaxSize().blur(20.dp),
            )
        }
        Box(
            Modifier.fillMaxSize().background(
                Brush.horizontalGradient(
                    listOf(scheme.scrim.copy(alpha = 0.74f), scheme.scrim.copy(alpha = 0.34f)),
                )
            )
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxSize().padding(start = 40.dp, end = 40.dp, top = 30.dp, bottom = 44.dp),
        ) {
            Box(
                modifier = Modifier
                    .width(210.dp)
                    .aspectRatio(DsBoxArtAspectRatio)
                    .shadow(14.dp, MaterialTheme.shapes.small)
                    .clip(MaterialTheme.shapes.small)
                    .border(1.dp, scheme.outlineVariant, MaterialTheme.shapes.small),
            ) { GameArt(title, icon, Modifier.fillMaxSize(), coverUrl = coverUrl, raIconUrl = raIconUrl) }
            Spacer(Modifier.width(28.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = platformLabel.uppercase(),
                        color = scheme.onSurface,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontFamily = SeedlessMono, fontSize = 9.sp, letterSpacing = 0.6.sp,
                        ),
                        modifier = Modifier
                            .clip(MaterialTheme.shapes.extraSmall)
                            .background(scheme.surfaceContainerHigh)
                            .padding(horizontal = Spacing.s, vertical = Spacing.xs),
                    )
                    if (favorite) {
                        Icon(
                            Icons.Filled.Star, null,
                            tint = FavoriteStar,
                            modifier = Modifier.padding(start = 9.dp).size(16.dp),
                        )
                    }
                    if (hasAchievements) {
                        Icon(
                            Icons.Rounded.EmojiEvents, null,
                            tint = scheme.tertiary,
                            modifier = Modifier.padding(start = 8.dp).size(15.dp),
                        )
                    }
                }
                Text(
                    text = title,
                    color = scheme.onSurface,
                    style = MaterialTheme.typography.displaySmall.copy(fontSize = 27.sp, lineHeight = 31.sp),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(top = 12.dp),
                )
                Text(
                    text = buildString {
                        append(uiContext.getString(R.string.keymap_profile))
                        append(profile)
                        if (continueSlot != null) append(uiContext.getString(R.string.external_continue_from_slot, continueSlot + 1))
                        if (playTimeLabel != null) append(uiContext.getString(R.string.external_detail_suffix, playTimeLabel))
                    },
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                    modifier = Modifier.padding(top = 10.dp),
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(top = 20.dp),
                ) {
                    ExternalButtonHint(uiContext.getString(R.string.button_a), uiContext.getString(R.string.common_open))
                    ExternalButtonHint(uiContext.getString(R.string.button_y), uiContext.getString(R.string.common_favorite))
                }
            }
        }
    }
}

@Composable
fun ExternalCrumbInfo(
    crumb: String,
    title: String,
    description: String?,
    icon: ImageVector? = null,
    accent: Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    val tint = accent ?: scheme.secondary
    Column(
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.fillMaxSize().padding(start = 48.dp, end = 48.dp, bottom = 34.dp),
    ) {
        Text(
            text = crumb.uppercase(),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SeedlessMono, fontSize = 10.sp, letterSpacing = 0.9.sp,
            ),
        )
        Spacer(Modifier.height(18.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (icon != null) {
                Box(
                    Modifier.size(52.dp).clip(MaterialTheme.shapes.small).background(tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center,
                ) { Icon(icon, null, tint = tint, modifier = Modifier.size(27.dp)) }
                Spacer(Modifier.width(18.dp))
            }
            Text(
                text = title,
                color = scheme.onSurface,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 26.sp, lineHeight = 31.sp),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 21.sp),
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 18.dp),
            )
        }
    }
}

@Composable
private fun ExternalButtonHint(button: String, label: String) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier.size(21.dp).border(1.5.dp, scheme.outline, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = button,
                color = scheme.onSurface,
                style = MaterialTheme.typography.labelSmallEmphasized.copy(lineHeight = 11.sp),
            )
        }
        Text(
            text = label,
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
            modifier = Modifier.padding(start = Spacing.s),
        )
    }
}

@Composable
fun ExternalAchievementInfo(
    title: String,
    description: String,
    badgeUrl: String?,
    unlocked: Boolean,
    points: Int,
    progress: String?,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SeedlessColors.tvBg)
            .padding(horizontal = 56.dp, vertical = 44.dp),
    ) {
        if (badgeUrl.isNullOrBlank()) {
            Box(
                Modifier.size(96.dp).clip(MaterialTheme.shapes.small).background(scheme.surfaceContainerLow),
                contentAlignment = Alignment.Center,
            ) { Icon(Icons.Rounded.EmojiEvents, null, tint = scheme.tertiary, modifier = Modifier.size(46.dp)) }
        } else {
            AsyncImage(
                model = badgeUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(96.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(scheme.surfaceContainerLow)
                    .alpha(if (unlocked) 1f else 0.5f),
            )
        }
        Text(
            text = title.ifBlank { uiContext.getString(R.string.unknown_symbol) },
            color = scheme.onSurface,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 25.sp, lineHeight = 29.sp),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 18.dp),
        )
        Text(
            text = (if (unlocked) uiContext.getString(R.string.external_unlocked) else uiContext.getString(R.string.external_locked)) + uiContext.getString(R.string.common_pts_2, points),
            color = if (unlocked) scheme.tertiary else scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SeedlessMono, fontSize = 10.sp, letterSpacing = 0.8.sp,
            ),
            modifier = Modifier.padding(top = 8.dp),
        )
        if (description.isNotBlank()) {
            Text(
                text = description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 12.dp).width(440.dp),
            )
        }
        if (!progress.isNullOrBlank()) {
            Text(
                text = progress,
                color = scheme.tertiary,
                style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
                modifier = Modifier.padding(top = 12.dp),
            )
        }
    }
}

@Composable
fun ExternalSettingInfo(
    title: String,
    description: String?,
    crumb: String,
    icon: ImageVector? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SeedlessColors.tvBg)
            .padding(horizontal = 60.dp, vertical = 40.dp),
    ) {
        Icon(
            imageVector = icon ?: Icons.Rounded.Tune,
            contentDescription = null,
            tint = scheme.secondary,
            modifier = Modifier.size(46.dp),
        )
        Text(
            text = title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.displaySmall.copy(fontSize = 23.sp, lineHeight = 28.sp),
            textAlign = TextAlign.Center,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 14.dp),
        )
        if (!description.isNullOrBlank()) {
            Text(
                text = description,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 13.5.sp),
                textAlign = TextAlign.Center,
                maxLines = 5,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 9.dp).width(420.dp),
            )
        }
        Text(
            text = crumb.uppercase(),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SeedlessMono, fontSize = 9.5.sp, letterSpacing = 0.6.sp,
            ),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
fun ExternalStateSlotInfo(
    label: String,
    quick: Boolean,
    detail: String?,
    thumbnail: ImageBitmap?,
    saving: Boolean,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(SeedlessColors.tvBg)
            .padding(horizontal = 56.dp, vertical = 40.dp),
    ) {
        Box(
            Modifier
                .width(320.dp)
                .aspectRatio(256f / 192f)
                .clip(MaterialTheme.shapes.small)
                .background(if (thumbnail != null) SeedlessColors.emulationBg else scheme.surfaceContainerHigh)
                .border(
                    width = if (quick) 2.dp else 1.dp,
                    color = if (quick) scheme.primary else scheme.outlineVariant,
                    shape = MaterialTheme.shapes.small,
                ),
            contentAlignment = Alignment.Center,
        ) {
            if (thumbnail != null) {
                Image(
                    bitmap = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Text(
                    text = uiContext.getString(R.string.common_empty),
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SeedlessMono, fontSize = 13.sp, letterSpacing = 1.sp,
                    ),
                )
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(top = 18.dp)) {
            Text(
                text = label,
                color = scheme.onSurface,
                style = MaterialTheme.typography.displaySmall.copy(fontSize = 23.sp),
            )
            if (quick) {
                Text(
                    text = uiContext.getString(R.string.common_quick),
                    color = scheme.primary,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SeedlessMono, fontWeight = FontWeight.Bold,
                    ),
                )
            }
        }
        Text(
            text = detail ?: if (saving) uiContext.getString(R.string.external_empty_press_to_save) else uiContext.getString(R.string.common_empty),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(fontFamily = SeedlessMono),
            modifier = Modifier.padding(top = 8.dp),
        )
        Text(
            text = (if (saving) uiContext.getString(R.string.common_save_state_2) else uiContext.getString(R.string.common_load_state_2)),
            color = scheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = SeedlessMono, fontSize = 9.5.sp, letterSpacing = 0.6.sp,
            ),
            modifier = Modifier.padding(top = 16.dp),
        )
    }
}

@Composable
fun ExternalLoadingInfo(title: String) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    DsBootOverlay(
        half = DsBootScreenHalf.BOTH,
        romReady = false,
        romTitle = title,
        statusText = uiContext.getString(R.string.common_loading),
        onFinished = {},
    )
}

@Composable
fun ExternalDivider() {
    Box(Modifier.fillMaxWidth().height(1.dp).background(MaterialTheme.colorScheme.outlineVariant))
}
