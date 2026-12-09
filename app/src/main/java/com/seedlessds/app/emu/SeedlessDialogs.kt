package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.contentColorFor
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider

@Composable
fun SeedlessDialog(
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    width: Dp = 330.dp,
    dismissOnClickOutside: Boolean = true,
    content: @Composable ColumnScope.() -> Unit,
) {
    val scheme = MaterialTheme.colorScheme
    val shape = MaterialTheme.shapes.large
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            dismissOnClickOutside = dismissOnClickOutside,
            usePlatformDefaultWidth = false,
        ),
    ) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.setDimAmount(0.86f)
        Column(
            modifier = modifier
                .widthIn(max = width)
                .fillMaxWidth()
                .shadow(22.dp, shape, ambientColor = scheme.scrim, spotColor = scheme.scrim)
                .clip(shape)
                .background(scheme.surfaceContainerLow)
                .border(1.dp, scheme.outlineVariant, shape)
                .verticalScroll(rememberScrollState()),
            content = content,
        )
    }
}

@Composable
fun SeedlessButton(
    text: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    fillWidth: Boolean = false,
    height: Dp = 48.dp,
) {
    val scheme = MaterialTheme.colorScheme
    val roleContent = scheme.contentColorFor(accent)
    val content = when {
        !enabled -> scheme.onSurfaceVariant
        roleContent != Color.Unspecified -> roleContent
        accent.luminance() > 0.45f -> Color(0xFF1B1A1F)
        else -> Color.White
    }
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    Button(
        onClick = onClick,
        enabled = enabled,
        interactionSource = interactionSource,
        shapes = ButtonDefaults.shapesFor(height),
        colors = ButtonDefaults.buttonColors(
            containerColor = accent,
            contentColor = content,
            disabledContainerColor = scheme.surfaceContainerHighest,
            disabledContentColor = scheme.onSurfaceVariant,
        ),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = Spacing.xl, vertical = Spacing.m,
        ),
        modifier = modifier
            .let { if (fillWidth) it.fillMaxWidth() else it }
            .heightIn(min = height)
            .let { if (focused) it.border(2.dp, scheme.onSurface, RoundedCornerShape(50)) else it },
    ) {
        if (icon != null) {
            Icon(icon, null, tint = content, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(Spacing.s))
        }
        Text(
            text = text,
            color = content,
            style = MaterialTheme.typography.labelLargeEmphasized,
        )
    }
}

@Composable
fun SeedlessConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    cancelLabel: String = androidx.compose.ui.res.stringResource(R.string.common_cancel),
    icon: ImageVector = Icons.Rounded.WarningAmber,
    destructive: Boolean = true,
) {
    val scheme = MaterialTheme.colorScheme
    SeedlessDialog(onDismiss = onDismiss, width = 330.dp) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth().padding(horizontal = Spacing.xl, vertical = Spacing.xl),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (destructive) scheme.error else scheme.primary,
                modifier = Modifier.size(34.dp),
            )
            Spacer(Modifier.padding(top = Spacing.m))
            Text(
                text = title,
                color = scheme.onSurface,
                style = MaterialTheme.typography.headlineSmallEmphasized,
                textAlign = TextAlign.Center,
            )
            Text(
                text = message,
                color = scheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = Spacing.s, bottom = Spacing.xl),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.m)) {
                SeedlessButton(cancelLabel, scheme.surfaceContainerHigh, onDismiss, Modifier.weight(1f), fillWidth = true)
                SeedlessButton(
                    text = confirmLabel,
                    accent = if (destructive) scheme.error else scheme.primary,
                    onClick = onConfirm,
                    modifier = Modifier.weight(1f),
                    fillWidth = true,
                )
            }
        }
    }
}

@Composable
fun SeedlessChoiceDialog(
    title: String,
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
    descriptions: List<String>? = null,
) {
    val scheme = MaterialTheme.colorScheme
    SeedlessDialog(onDismiss = onDismiss, width = 360.dp) {
        Text(
            text = title,
            color = scheme.onSurface,
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = Spacing.xl, end = Spacing.xl, top = Spacing.xl, bottom = Spacing.m),
        )
        Column(Modifier.padding(horizontal = Spacing.m, vertical = Spacing.xs)) {
            options.forEachIndexed { index, label ->
                SeedlessRow(
                    modifier = Modifier.padding(vertical = 2.dp),
                    selected = index == selectedIndex,
                    onClick = { onSelect(index); onDismiss() },
                ) {
                    Box(
                        Modifier.size(20.dp).clip(CircleShape)
                            .border(2.dp, if (index == selectedIndex) scheme.primary else scheme.outline, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) {
                        if (index == selectedIndex) {
                            Box(Modifier.size(10.dp).clip(CircleShape).background(scheme.primary))
                        }
                    }
                    Column(Modifier.weight(1f).padding(start = Spacing.m)) {
                        Text(
                            text = label,
                            color = scheme.onSurface,
                            style = if (index == selectedIndex) {
                                MaterialTheme.typography.bodyLargeEmphasized
                            } else {
                                MaterialTheme.typography.bodyLarge
                            },
                        )
                        descriptions?.getOrNull(index)?.takeIf { it.isNotBlank() }?.let {
                            Text(
                                text = it,
                                color = scheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }
        }
        Spacer(Modifier.padding(bottom = 14.dp))
    }
}
