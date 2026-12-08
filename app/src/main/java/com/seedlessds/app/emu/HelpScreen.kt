package com.seedlessds.app.emu

import com.seedlessds.app.R
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Gamepad
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NewReleases
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HelpScreen(onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    androidx.activity.compose.BackHandler { onBack() }
    SeedlessScreenScaffold(
        title = uiContext.getString(R.string.common_help),
        subtitle = uiContext.getString(R.string.help_user_guide_and_about),
        onBack = onBack,
        modifier = Modifier.fillMaxSize(),
    ) { pad ->
        Box(Modifier.fillMaxSize().padding(pad)) {
            RowCursorHost(onCancel = onBack) {}
            val scroll = rememberScrollState()
            Column(
                Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .verticalScrollbar(scroll, MaterialTheme.colorScheme.outline)
                    .verticalScroll(scroll)
                    .padding(horizontal = Spacing.l)
            ) {
            HelpCard(Icons.Rounded.Gamepad, uiContext.getString(R.string.help_controls),
                uiContext.getString(R.string.help_controls_body))
            HelpCard(Icons.Rounded.Save, uiContext.getString(R.string.help_save_states),
                uiContext.getString(R.string.help_save_states_body))
            HelpCard(Icons.Rounded.Bolt, uiContext.getString(R.string.common_cheats),
                uiContext.getString(R.string.help_cheats_body))
            HelpCard(Icons.Rounded.Tune, uiContext.getString(R.string.common_settings),
                uiContext.getString(R.string.help_settings_body))
            HelpCard(Icons.Rounded.HelpOutline, uiContext.getString(R.string.help_faq),
                uiContext.getString(R.string.help_faq_body))
            HelpCard(Icons.Rounded.NewReleases, uiContext.getString(R.string.help_what_s_new),
                uiContext.getString(R.string.help_features_body))
            HelpCard(Icons.Rounded.Info, uiContext.getString(R.string.help_about),
                uiContext.getString(R.string.help_about_body))
                Spacer(Modifier.height(Spacing.xl))
            }
        }
    }
}

@Composable
private fun HelpCard(icon: ImageVector, title: String, body: String) {
    val scheme = MaterialTheme.colorScheme
    Card(
        Modifier.fillMaxWidth().padding(vertical = Spacing.s),
        colors = CardDefaults.cardColors(
            containerColor = scheme.surfaceContainerLow,
            contentColor = scheme.onSurface,
        ),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(Modifier.fillMaxWidth().padding(Spacing.l)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(40.dp).clip(MaterialTheme.shapes.small)
                        .background(scheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) { Icon(icon, null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(Spacing.xl)) }
                Text(
                    title,
                    style = MaterialTheme.typography.titleMediumEmphasized,
                    color = scheme.onSurface,
                    modifier = Modifier.padding(start = Spacing.m).semantics { heading() }
                )
            }
            Text(
                body,
                style = MaterialTheme.typography.bodyLarge,
                color = scheme.onSurfaceVariant,
                modifier = Modifier.padding(top = Spacing.m)
            )
        }
    }
}
