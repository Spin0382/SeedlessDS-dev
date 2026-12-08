package com.seedlessds.app.emu

import com.seedlessds.app.R
import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Upload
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.documentfile.provider.DocumentFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

object BiosTools {
    private val REAL = mapOf(
        "nds_bios_arm7.bin" to 16384L, "nds_bios_arm9.bin" to 4096L, "nds_firmware.bin" to 262144L
    )
    private fun sysBios(ctx: Context) = File(EmuAssets.systemDir(ctx), "system").apply { mkdirs() }

    fun status(ctx: Context): Map<String, Boolean> =
        REAL.mapValues { (name, size) -> File(sysBios(ctx), name).let { it.exists() && it.length() == size } }

    fun install(ctx: Context, uris: List<Uri>): Int {
        var ok = 0
        for (uri in uris) {
            val len = runCatching { ctx.contentResolver.openAssetFileDescriptor(uri, "r")?.length }.getOrNull() ?: continue
            val name = REAL.entries.firstOrNull { it.value == len }?.key ?: continue
            runCatching {
                ctx.contentResolver.openInputStream(uri)?.use { input ->
                    File(sysBios(ctx), name).outputStream().use { input.copyTo(it) }
                }
                ok++
            }
        }
        return ok
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SystemToolsScreen(onBack: () -> Unit) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val ctx = LocalContext.current
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    androidx.activity.compose.BackHandler { onBack() }
    var refresh by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf<String?>(null) }
    val bios = remember(refresh) { BiosTools.status(ctx) }

    val biosPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
        if (!uris.isNullOrEmpty()) {
            val n = BiosTools.install(ctx, uris); refresh++
            status = if (n > 0) uiContext.resources.getQuantityString(R.plurals.tools_installed_bios_file_s, n, n) else uiContext.getString(R.string.tools_no_valid_bios_recognized_check_the_size)
        }
    }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocumentTree()) { tree ->
        if (tree != null) scope.launch {
            status = uiContext.getString(R.string.tools_exporting)
            val n = withContext(Dispatchers.IO) { DataMigration.export(ctx, tree) }
            status = uiContext.resources.getQuantityString(R.plurals.tools_exported_files, n, n)
        }
    }

    SeedlessScreenScaffold(
        title = uiContext.getString(R.string.common_system_tools),
        subtitle = uiContext.getString(R.string.tools_bios_and_backup),
        onBack = onBack,
        modifier = Modifier.fillMaxSize(),
    ) { pad ->
        RowCursorHost(onCancel = onBack) {}
        val scroll = rememberScrollState()
        Column(
            Modifier.fillMaxSize().padding(pad)
                .verticalScrollbar(scroll, MaterialTheme.colorScheme.outline)
                .verticalScroll(scroll)
        ) {
            Group(uiContext.getString(R.string.tools_nintendo_bios_optional))
            Text(
                uiContext.getString(R.string.tools_bios_description),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.s),
            )
            bios.forEach { (name, present) -> BiosStatusRow(name, present) }

            ActionCard(
                icon = Icons.Rounded.Memory,
                title = uiContext.getString(R.string.tools_install_bios),
                desc = uiContext.getString(R.string.tools_choose_the_3_bios_files_they_are_validated_by),
                onClick = { biosPicker.launch(arrayOf("*/*")) }
            )

            Group(uiContext.getString(R.string.tools_data_backup))
            Text(
                uiContext.getString(R.string.tools_export_your_save_states_cheats_config_and),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = Spacing.l, vertical = Spacing.s),
            )
            ActionCard(
                icon = Icons.Rounded.Upload,
                title = uiContext.getString(R.string.tools_export_data_to_a_folder),
                desc = uiContext.getString(R.string.tools_copies_the_emulator_s_data_tree_to_the_folder),
                onClick = { exportPicker.launch(null) }
            )

            status?.let {
                Group(uiContext.getString(R.string.common_status))
                val scheme = MaterialTheme.colorScheme
                Card(
                    Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.xs),
                    colors = CardDefaults.cardColors(
                        containerColor = scheme.surfaceContainerLow,
                        contentColor = scheme.onSurface,
                    ),
                    shape = MaterialTheme.shapes.medium,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(Spacing.m),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Download, null, tint = scheme.onPrimaryContainer,
                            modifier = Modifier.size(20.dp))
                        Text(
                            it,
                            color = scheme.onSurface,
                            style = MaterialTheme.typography.bodyLargeEmphasized,
                            modifier = Modifier.padding(start = Spacing.m),
                        )
                    }
                }
            }

            Spacer(Modifier.height(Spacing.xl))
        }
    }
}

@Composable private fun Group(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.fillMaxWidth()
            .padding(start = Spacing.l, end = Spacing.l, top = Spacing.xl, bottom = Spacing.s)
            .semantics { heading() },
    )
}

@Composable private fun BiosStatusRow(name: String, present: Boolean) {
    val uiContext = androidx.compose.ui.platform.LocalContext.current
    val scheme = MaterialTheme.colorScheme
    // Real state is told by icon + word, never colour alone: present is
    // secondary/green, missing is error — previously both were red.
    val container = if (present) scheme.secondaryContainer else scheme.errorContainer
    val onContainer = if (present) scheme.onSecondaryContainer else scheme.onErrorContainer
    Row(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.xs),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(MaterialTheme.shapes.small).background(container),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                if (present) Icons.Rounded.CheckCircle else Icons.Rounded.ErrorOutline, null,
                tint = onContainer, modifier = Modifier.size(Spacing.xl),
            )
        }
        Column(Modifier.weight(1f).padding(start = Spacing.m)) {
            Text(
                name,
                color = scheme.onSurface,
                style = MaterialTheme.typography.bodyLargeEmphasized.copy(fontFamily = SeedlessMono),
            )
            Text(
                if (present) uiContext.getString(R.string.tools_installed_correctly) else uiContext.getString(R.string.tools_missing_or_wrong_size),
                style = MaterialTheme.typography.bodySmall,
                color = scheme.onSurfaceVariant,
            )
        }
    }
}

@Composable private fun ActionCard(icon: ImageVector, title: String, desc: String, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    Card(
        Modifier.fillMaxWidth().padding(horizontal = Spacing.l, vertical = Spacing.s)
            .semantics { role = Role.Button }
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = scheme.surfaceContainerLow,
            contentColor = scheme.onSurface,
        ),
        shape = MaterialTheme.shapes.medium,
    ) {
        Row(Modifier.fillMaxWidth().padding(Spacing.m), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(40.dp).clip(MaterialTheme.shapes.small)
                    .background(scheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) { Icon(icon, null, tint = scheme.onPrimaryContainer, modifier = Modifier.size(Spacing.xl)) }
            Column(Modifier.weight(1f).padding(start = Spacing.m)) {
                Text(title, style = MaterialTheme.typography.titleMediumEmphasized, color = scheme.onSurface)
                Text(desc, style = MaterialTheme.typography.bodySmall, color = scheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, null,
                tint = scheme.onSurfaceVariant, modifier = Modifier.size(20.dp))
        }
    }
}

object DataMigration {
    private val WHITELIST = setOf("backup", "cheats", "config", "savestates", "profiles",
        "system", "users", "backgrounds", "virtual_controller", "game_database.xml", "usrcheat.dat")

    fun export(ctx: Context, treeUri: Uri): Int {
        val root = DocumentFile.fromTreeUri(ctx, treeUri) ?: return 0
        val src = EmuAssets.systemDir(ctx)
        var count = 0
        val dest = root.findFile("SeedlessDS_backup") ?: root.createDirectory("SeedlessDS_backup") ?: return 0
        for (child in src.listFiles() ?: emptyArray()) {
            if (child.name in WHITELIST) count += copyInto(ctx, child, dest)
        }
        return count
    }

    private fun copyInto(ctx: Context, src: File, destDir: DocumentFile): Int {
        var n = 0
        if (src.isDirectory) {
            val sub = destDir.findFile(src.name) ?: destDir.createDirectory(src.name) ?: return 0
            for (c in src.listFiles() ?: emptyArray()) n += copyInto(ctx, c, sub)
        } else {
            val mime = "application/octet-stream"
            val out = destDir.findFile(src.name) ?: destDir.createFile(mime, src.name) ?: return 0
            runCatching {
                ctx.contentResolver.openOutputStream(out.uri)?.use { o -> src.inputStream().use { it.copyTo(o) } }
                n = 1
            }
        }
        return n
    }
}
