package com.seedlessds.app.emu

import org.junit.Assert.assertEquals
import org.junit.Test

class LicenseDisplayNameTest {
    @Test
    fun stripsNumericPrefixAndExtension() {
        assertEquals("SeedlessDS notices", licenseDisplayName("00-SeedlessDS-notices.txt"))
    }

    @Test
    fun capitalizesOnlyFirstCharacter() {
        assertEquals("Mit license", licenseDisplayName("01-mit-license.txt"))
    }

    @Test
    fun withoutPrefixStillCapitalizes() {
        assertEquals("Mit", licenseDisplayName("mit.txt"))
    }

    @Test
    fun numericNameWithoutDashIsKept() {
        assertEquals("123", licenseDisplayName("123.txt"))
    }

    @Test
    fun underscoresAreKept() {
        assertEquals("Mit_license", licenseDisplayName("mit_license.txt"))
    }

    @Test
    fun unicodeFirstLetterIsCapitalized() {
        assertEquals("Éclair", licenseDisplayName("éclair.txt"))
    }

    @Test
    fun emptyResultsDoNotCrash() {
        assertEquals("", licenseDisplayName(""))
        assertEquals("", licenseDisplayName(".txt"))
        assertEquals("", licenseDisplayName("00-.txt"))
    }

    @Test
    fun withoutExtensionStillStripsPrefix() {
        assertEquals("Mit", licenseDisplayName("00-mit"))
    }

    @Test
    fun doubleHyphenBecomesDoubleSpace() {
        assertEquals("A  b", licenseDisplayName("a--b.txt"))
    }
}
