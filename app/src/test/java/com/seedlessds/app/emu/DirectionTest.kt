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
    fun multiplayerDepthsIncreaseAlongFlow() {
        assertEquals(0, multiplayerPageDepth(MultiplayerPage.PERMISSION))
        assertEquals(1, multiplayerPageDepth(MultiplayerPage.HUB))
        assertEquals(2, multiplayerPageDepth(MultiplayerPage.CREATE))
        assertEquals(2, multiplayerPageDepth(MultiplayerPage.JOIN))
        assertEquals(3, multiplayerPageDepth(MultiplayerPage.LOBBY))
        assertEquals(4, multiplayerPageDepth(MultiplayerPage.EDIT))
    }

    @Test
    fun multiplayerProfileAlwaysEntersForwardAndLeavesBackward() {
        assertEquals(1, multiplayerSlideDirection(MultiplayerPage.HUB, MultiplayerPage.PROFILE))
        assertEquals(1, multiplayerSlideDirection(MultiplayerPage.LOBBY, MultiplayerPage.PROFILE))
        assertEquals(-1, multiplayerSlideDirection(MultiplayerPage.PROFILE, MultiplayerPage.HUB))
        assertEquals(-1, multiplayerSlideDirection(MultiplayerPage.PROFILE, MultiplayerPage.LOBBY))
    }

    @Test
    fun multiplayerFlowDirections() {
        assertEquals(1, multiplayerSlideDirection(MultiplayerPage.PERMISSION, MultiplayerPage.HUB))
        assertEquals(1, multiplayerSlideDirection(MultiplayerPage.HUB, MultiplayerPage.CREATE))
        assertEquals(1, multiplayerSlideDirection(MultiplayerPage.CREATE, MultiplayerPage.LOBBY))
        assertEquals(-1, multiplayerSlideDirection(MultiplayerPage.LOBBY, MultiplayerPage.HUB))
        assertEquals(-1, multiplayerSlideDirection(MultiplayerPage.CREATE, MultiplayerPage.HUB))
        assertEquals(0, multiplayerSlideDirection(MultiplayerPage.HUB, MultiplayerPage.HUB))
    }

    @Test
    fun externalKindKeysByPageAndSelection() {
        assertEquals("permission", multiplayerExternalKind(MultiplayerPage.PERMISSION, null, null))
        assertEquals("lobby", multiplayerExternalKind(MultiplayerPage.LOBBY, null, null))
        assertEquals("join", multiplayerExternalKind(MultiplayerPage.JOIN, MultiplayerFocus.Code("12"), null))
        assertEquals("connecting", multiplayerExternalKind(MultiplayerPage.CONNECTING, null, null))
        assertEquals("fail", multiplayerExternalKind(MultiplayerPage.DIRECT_FAIL, null, null))
        assertEquals("profile", multiplayerExternalKind(MultiplayerPage.PROFILE, null, null))
    }

    @Test
    fun externalKindHubRoomVsProfile() {
        assertEquals("room:abc", multiplayerExternalKind(MultiplayerPage.HUB, null, "abc"))
        assertEquals("profile", multiplayerExternalKind(MultiplayerPage.HUB, null, null))
    }

    @Test
    fun externalKindIgnoresCodePayload() {
        // Typing more digits must not change the transition identity.
        assertEquals(
            multiplayerExternalKind(MultiplayerPage.JOIN, MultiplayerFocus.Code("1"), null),
            multiplayerExternalKind(MultiplayerPage.JOIN, MultiplayerFocus.Code("1234"), null),
        )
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
