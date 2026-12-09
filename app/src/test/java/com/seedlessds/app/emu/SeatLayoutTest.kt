package com.seedlessds.app.emu

import androidx.compose.ui.geometry.Offset
import org.junit.Assert.assertEquals
import org.junit.Test

class SeatLayoutTest {
    @Test
    fun anglesSweepTheArc() {
        val expected = listOf(-160f, -113.333f, -66.667f, -20f)
        expected.forEachIndexed { index, angle ->
            assertEquals(angle, seatAngleDegrees(index, 4), 0.01f)
        }
    }

    @Test
    fun singleSeatIsAtTop() {
        assertEquals(-90f, seatAngleDegrees(0, 1), 0.001f)
        assertEquals(-90f, seatAngleDegrees(0, 0), 0.001f)
    }

    @Test
    fun indexIsClampedToArcEnds() {
        assertEquals(-160f, seatAngleDegrees(-5, 4), 0.001f)
        assertEquals(-20f, seatAngleDegrees(99, 4), 0.001f)
    }

    @Test
    fun offsetsMatchArcGeometry() {
        val expected = listOf(
            Offset(-93.97f, -34.20f),
            Offset(-39.61f, -91.82f),
            Offset(39.61f, -91.82f),
            Offset(93.97f, -34.20f),
        )
        expected.forEachIndexed { index, offset ->
            val actual = seatOffset(index, 4, 100f)
            assertEquals(offset.x, actual.x, 0.1f)
            assertEquals(offset.y, actual.y, 0.1f)
        }
    }

    @Test
    fun singleSeatOffsetIsStraightUp() {
        val actual = seatOffset(0, 1, 100f)
        assertEquals(0f, actual.x, 0.001f)
        assertEquals(-100f, actual.y, 0.001f)
    }

    @Test
    fun degenerateInputsGiveZeroOffset() {
        assertEquals(Offset.Zero, seatOffset(0, 0, 100f))
        assertEquals(Offset.Zero, seatOffset(0, 4, 0f))
        assertEquals(Offset.Zero, seatOffset(0, 4, -1f))
    }

    @Test
    fun radiusShrinksContainerBySeatAndPadding() {
        assertEquals(78f, seatRadiusPx(220f, 56f, 4f), 0.001f)
        assertEquals(37f, seatRadiusPx(116f, 34f, 4f), 0.001f)
    }

    @Test
    fun radiusNeverGoesNegative() {
        assertEquals(0f, seatRadiusPx(40f, 56f, 4f), 0.001f)
    }

    @Test
    fun twoSeatsSitAtArcEndpoints() {
        assertEquals(-160f, seatAngleDegrees(0, 2), 0.001f)
        assertEquals(-20f, seatAngleDegrees(1, 2), 0.001f)
        val left = seatOffset(0, 2, 100f)
        val right = seatOffset(1, 2, 100f)
        assertEquals(-93.97f, left.x, 0.1f)
        assertEquals(-34.20f, left.y, 0.1f)
        assertEquals(93.97f, right.x, 0.1f)
        assertEquals(-34.20f, right.y, 0.1f)
    }

    @Test
    fun radiusClampsWhenPaddingExceedsHalfContainer() {
        assertEquals(0f, seatRadiusPx(100f, 56f, 50f), 0.001f)
    }
}
