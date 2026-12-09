package com.seedlessds.app.emu

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.seedlessds.app.R
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun LicensesScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    var selected by rememberSaveable { mutableStateOf<String?>(null) }
    val close = { if (selected == null) onBack() else selected = null }
    BackHandler(onBack = close)
    val documents by produceState<List<String>?>(null, context) {
        value = withContext(Dispatchers.IO) {
            try { context.assets.list("licenses")?.filter { it.endsWith(".txt") }?.sorted().orEmpty() }
            catch (_: java.io.IOException) { emptyList() }
        }
    }
    val paragraphs by produceState<List<String>?>(null, selected, context) {
        value = null
        val file = selected
        if (file != null) value = withContext(Dispatchers.IO) {
            try { context.assets.open("licenses/$file").bufferedReader().use { it.readText() }.split(Regex("\\r?\\n\\r?\\n")) }
            catch (_: java.io.IOException) { listOf(context.getString(R.string.licenses_load_error)) }
        }
    }
    val listState = rememberLazyListState()
    val cursor = rememberMenuCursor(
        count = if (selected == null) documents?.size ?: 0 else 0,
        onAccept = { selected = documents?.getOrNull(it) },
        onCancel = close
    )
    cursor.KeepVisible(listState)
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }
    SeedlessScreenScaffold(
        title = selected?.let { licenseDisplayName(it) } ?: stringResource(R.string.licenses_title),
        subtitle = null,
        onBack = close,
        modifier = Modifier.fillMaxSize().focusRequester(focus)
            .onPreviewKeyEvent { event ->
                event.type == KeyEventType.KeyDown && MenuKeyRouter.dispatch(event.nativeKeyEvent.keyCode)
            }.focusable()
    ) { padding ->
        if (selected == null) {
            Box(Modifier.fillMaxSize().padding(padding)) {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .widthIn(max = 640.dp)
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .align(Alignment.TopCenter)
                        .verticalScrollbar(listState, MaterialTheme.colorScheme.outline),
                    contentPadding = PaddingValues(Spacing.l),
                    verticalArrangement = Arrangement.spacedBy(ListItemDefaults.SegmentedGap),
                ) {
                    if (documents == null) item {
                        Box(Modifier.fillMaxWidth().padding(Spacing.xl), Alignment.Center) {
                            LoadingIndicator()
                        }
                    } else if (documents!!.isEmpty()) item {
                        Text(
                            stringResource(R.string.licenses_load_error),
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                    itemsIndexed(documents.orEmpty(), key = { _, file -> file }) { index, file ->
                        val focused = cursor.index == index
                        val scheme = MaterialTheme.colorScheme
                        val shape = ListItemDefaults.segmentedShapes(index, documents.orEmpty().size).shape
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .clip(shape)
                                .background(if (focused) scheme.surfaceContainerHigh else scheme.surfaceContainerLow)
                                .border(
                                    width = if (focused) 2.dp else 1.dp,
                                    color = if (focused) scheme.primary else scheme.outlineVariant,
                                    shape = shape,
                                )
                                .clickable { cursor.select(index); selected = file }
                                .padding(horizontal = Spacing.l, vertical = Spacing.m),
                        ) {
                            Text(
                                licenseDisplayName(file),
                                color = scheme.onSurface,
                                style = if (focused) MaterialTheme.typography.titleMediumEmphasized
                                else MaterialTheme.typography.titleMedium,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    }
                }
            }
        } else {
            val detailState = rememberLazyListState()
            SelectionContainer {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    LazyColumn(
                        state = detailState,
                        modifier = Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .fillMaxHeight()
                            .align(Alignment.TopCenter)
                            .verticalScrollbar(detailState, MaterialTheme.colorScheme.outline),
                        contentPadding = PaddingValues(Spacing.l),
                    ) {
                        if (paragraphs == null) item {
                            Box(Modifier.fillMaxWidth().padding(Spacing.xl), Alignment.Center) {
                                LoadingIndicator()
                            }
                        }
                        items(paragraphs.orEmpty()) { paragraph ->
                            Text(
                                paragraph,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.padding(bottom = Spacing.m),
                            )
                        }
                    }
                }
            }
        }
    }
}

// "00-SeedlessDS-notices.txt" -> "SeedlessDS notices": drop the numeric
// prefix, hyphens become spaces, capitalize only the first character.
private fun licenseDisplayName(file: String): String {
    val spaced = file.removeSuffix(".txt")
        .replace(Regex("^\\d+-"), "")
        .replace('-', ' ')
        .trim()
    return if (spaced.isEmpty()) spaced else spaced[0].uppercaseChar() + spaced.substring(1)
}
