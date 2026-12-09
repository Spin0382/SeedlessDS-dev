package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.boundsInRoot
import kotlin.math.roundToInt
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal fun ImageBitmap.seedlessLogoBounds() = IntRect(
    (width * (88f / 2048f)).roundToInt(),
    (height * (818f / 2048f)).roundToInt(),
    (width * (1941f / 2048f)).roundToInt(),
    (height * (1726f / 2048f)).roundToInt(),
)

@Composable
fun SeedlessLogo(
    modifier: Modifier = Modifier,
    width: Dp = 38.dp,
) {
    val image = ImageBitmap.imageResource(R.drawable.seedless_library)
    val bounds = image.seedlessLogoBounds()
    Canvas(modifier.size(width, width * (908f / 1853f))) {
        drawImage(
            image,
            srcOffset = bounds.topLeft,
            srcSize = bounds.size,
            dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
        )
    }
}

@Composable
fun SeedlessWordmark(
    modifier: Modifier = Modifier,
    fontSize: androidx.compose.ui.unit.TextUnit = 20.sp,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    Text(
        text = buildAnnotatedString {
            withStyle(SpanStyle(color = scheme.onSurface)) { append(uiContext.getString(R.string.boot_seedless)) }
            withStyle(SpanStyle(color = scheme.tertiary)) { append(uiContext.getString(R.string.common_ds)) }
        },
        style = MaterialTheme.typography.headlineMediumEmphasized.copy(fontSize = fontSize),
        maxLines = 1,
        modifier = modifier,
    )
}

@Composable
fun SeedlessBrandHeader(
    subtitle: String? = null,
    modifier: Modifier = Modifier,
) {
    val scheme = MaterialTheme.colorScheme
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier) {
        val intro = LocalBrandIntroTarget.current
        SeedlessLogo(Modifier
            .onGloballyPositioned { intro?.bounds = it.boundsInRoot() }
            .alpha(if (intro == null) 1f else 0f))
        Spacer(Modifier.width(Spacing.m))
        Column {
            SeedlessWordmark()
            if (subtitle != null) {
                Text(
                    text = subtitle,
                    color = scheme.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = SeedlessMono,
                        fontSize = 9.sp,
                        lineHeight = 12.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
fun SeedlessScreenScaffold(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    hints: List<GamepadHint> = defaultScreenHints(),
    actions: @Composable (RowScopeShim.() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit,
) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    val titleEffects = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()
    Scaffold(
        modifier = modifier,
        containerColor = scheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    AnimatedContent(
                        targetState = title to subtitle,
                        transitionSpec = { fadeIn(titleEffects) togetherWith fadeOut(titleEffects) },
                        contentAlignment = Alignment.CenterStart,
                        label = "scaffoldTitle",
                    ) { (t, sub) ->
                        Column {
                            Text(
                                text = t,
                                color = scheme.onSurface,
                                style = MaterialTheme.typography.titleLargeEmphasized,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            if (sub != null) {
                                Text(
                                    text = sub,
                                    color = scheme.onSurfaceVariant,
                                    style = MaterialTheme.typography.bodySmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = uiContext.getString(R.string.common_back),
                            tint = scheme.onSurface,
                        )
                    }
                },
                actions = { actions?.invoke(RowScopeShim) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = scheme.background,
                    scrolledContainerColor = scheme.background,
                ),
            )
        },
        bottomBar = {
            GamepadHintsFooter(
                modifier = Modifier.background(scheme.background).navigationBarsPadding(),
                hints = hints,
            )
        },
        content = content,
    )
}

object RowScopeShim

@Composable
private fun defaultScreenHints(): List<GamepadHint> = run {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    listOf(
    GamepadHint(null, uiContext.getString(R.string.common_navigate)),
    GamepadHint(uiContext.getString(R.string.button_a), uiContext.getString(R.string.common_accept)),
    GamepadHint(uiContext.getString(R.string.button_b), uiContext.getString(R.string.common_back)),
)
}

@Composable
fun SeedlessHeaderAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: androidx.compose.ui.graphics.Color? = null,
) {
    val scheme = MaterialTheme.colorScheme
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(scheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: scheme.onSurfaceVariant,
            modifier = Modifier.size(21.dp),
        )
    }
}
