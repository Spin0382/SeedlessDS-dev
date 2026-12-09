package com.seedlessds.app.emu

import org.junit.Assert.assertEquals
import org.junit.Test

class DirectionTest {
    @Test
    fun searchEntersFromEnd() {
        assertEquals(1, headerSlideDirection(LibraryHeaderState.Brand, LibraryHeaderState.Search))
        assertEquals(1, headerSlideDirection(LibraryHeaderState.Folder, LibraryHeaderState.Search))
    }

    @Test
    fun folderEntersFromEnd() {
        assertEquals(1, headerSlideDirection(LibraryHeaderState.Brand, LibraryHeaderState.Folder))
        assertEquals(1, headerSlideDirection(LibraryHeaderState.Search, LibraryHeaderState.Folder))
    }

    @Test
    fun brandReturnsFromStart() {
        assertEquals(-1, headerSlideDirection(LibraryHeaderState.Search, LibraryHeaderState.Brand))
        assertEquals(-1, headerSlideDirection(LibraryHeaderState.Folder, LibraryHeaderState.Brand))
    }

    @Test
    fun sameHeaderStateHasNoDirection() {
        assertEquals(0, headerSlideDirection(LibraryHeaderState.Brand, LibraryHeaderState.Brand))
        assertEquals(0, headerSlideDirection(LibraryHeaderState.Search, LibraryHeaderState.Search))
    }

    @Test
    fun settingsPageKeysOrderHomeCategoriesSubpages() {
        assertEquals(-1, settingsPageKey(-1, null))
        assertEquals(3, settingsPageKey(3, null))
        assertEquals(103, settingsPageKey(3, "presets"))
    }

    @Test
    fun pageSlideDirectionFollowsKeyOrder() {
        assertEquals(1, pageSlideDirection(-1, 0))
        assertEquals(1, pageSlideDirection(3, 103))
        assertEquals(-1, pageSlideDirection(103, 3))
        assertEquals(-1, pageSlideDirection(0, -1))
        assertEquals(0, pageSlideDirection(2, 2))
    }
}
