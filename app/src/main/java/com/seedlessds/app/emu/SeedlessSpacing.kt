package com.seedlessds.app.emu

import androidx.compose.ui.unit.dp

/**
 * M3 Expressive spacing scale (8dp grid). Sentence case everywhere;
 * margins belong to the parent layout, never to children.
 */
object Spacing {
    val xs = 4.dp
    val s = 8.dp
    val m = 12.dp
    val l = 16.dp
    val xl = 24.dp
    val xxl = 32.dp
    val xxxl = 48.dp

    /** Compact breakpoint side margin: 16dp. Medium and up: 24dp. */
    fun screenMargin(compact: Boolean) = if (compact) l else xl
}
