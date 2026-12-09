package com.seedlessds.app.emu

import org.junit.Assert.assertEquals
import org.junit.Test

class WatermelonFlightTest {
    @Test
    fun endEdgeScalesSliceToTargetWidth() {
        // 34dp logo captured as 102px; melon 2048 wide, visible slice 1853px:
        // full image edge = 102 * 2048 / 1853.
        assertEquals(112.7f, introEndEdge(true, 102f, 2048, 1853f, 500f), 0.1f)
    }

    @Test
    fun endEdgeWithoutTargetStaysAtStart() {
        assertEquals(500f, introEndEdge(false, 0f, 2048, 1853f, 500f), 0.001f)
    }

    @Test
    fun phaseClampsOutsideWindow() {
        assertEquals(0f, 0.1f.phase(0.5f, 1f), 0.001f)
        assertEquals(1f, 1.2f.phase(0.5f, 1f), 0.001f)
    }

    @Test
    fun phaseInterpolatesInsideWindow() {
        assertEquals(0f, 0.76f.phase(0.76f, 1f), 0.001f)
        assertEquals(0.5f, 0.88f.phase(0.76f, 1f), 0.001f)
        assertEquals(1f, 1f.phase(0.76f, 1f), 0.001f)
    }
}
