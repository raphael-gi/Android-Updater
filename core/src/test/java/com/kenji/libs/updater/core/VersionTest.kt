package com.kenji.libs.updater.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sign

class VersionTest {

    private fun v(raw: String) = Version.parse(raw)

    // --- parse ---

    @Test
    fun parse_simpleVersion() {
        assertEquals("1.2.3", v("1.2.3").toString())
    }

    @Test
    fun parse_singleNumber() {
        assertEquals("7", v("7").toString())
    }

    @Test
    fun parse_stripsTagPrefix() {
        assertEquals(v("1.2.3"), v("v1.2.3"))
        assertEquals(v("2.0"), v("release-2.0"))
    }

    @Test
    fun parse_stripsSuffix() {
        assertEquals(v("1.2.3"), v("1.2.3-beta"))
        assertEquals(v("1.2.3"), v("v1.2.3 (build 42)"))
    }

    @Test
    fun parse_usesFirstNumericSequence() {
        assertEquals(v("1.2"), v("v1.2-rc3"))
    }

    @Test
    fun parse_leadingZerosAreNormalized() {
        assertEquals(v("1.2.3"), v("01.02.003"))
        assertEquals("1.2.3", v("01.02.003").toString())
    }

    @Test
    fun parse_trailingDotIsIgnored() {
        assertEquals(v("1.2"), v("1.2."))
    }

    @Test(expected = IllegalArgumentException::class)
    fun parse_emptyString_throws() {
        v("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parse_noDigits_throws() {
        v("latest")
    }

    @Test(expected = IllegalArgumentException::class)
    fun parse_numberTooLargeForInt_throws() {
        // NumberFormatException is a subclass of IllegalArgumentException
        v("99999999999.0")
    }

    // --- equals / hashCode ---

    @Test
    fun equals_sameParts() {
        assertEquals(v("1.2.3"), v("1.2.3"))
    }

    @Test
    fun equals_differentParts() {
        assertNotEquals(v("1.2.3"), v("1.2.4"))
    }

    @Test
    fun equals_differentLength() {
        assertNotEquals(v("1.0"), v("1"))
    }

    @Test
    fun equals_otherTypes() {
        assertNotEquals(v("1.2.3"), "1.2.3")
        assertNotEquals(v("1.2.3"), null)
    }

    @Test
    fun hashCode_equalVersionsHaveEqualHash() {
        assertEquals(v("v1.2.3").hashCode(), v("1.2.3-beta").hashCode())
    }

    @Test
    fun hashCode_worksInSets() {
        val set = setOf(v("1.0"), v("v1.0"), v("1.0.0"), v("2.0"))
        assertEquals(3, set.size)
    }

    @Test
    fun equals_isConsistentWithCompareTo() {
        val pairs = listOf("1.2.3" to "v1.2.3", "1.0" to "1", "1.9" to "1.10")
        for ((a, b) in pairs) {
            assertEquals(v(a) == v(b), v(a).compareTo(v(b)) == 0)
        }
    }

    // --- compareTo ---

    @Test
    fun compare_equalVersions() {
        assertEquals(0, v("1.2.3").compareTo(v("v1.2.3")))
    }

    @Test
    fun compare_majorDifference() {
        assertTrue(v("2.0.0") > v("1.9.9"))
        assertTrue(v("1.9.9") < v("2.0.0"))
    }

    @Test
    fun compare_minorDifference() {
        assertTrue(v("1.3.0") > v("1.2.9"))
    }

    @Test
    fun compare_patchDifference() {
        assertTrue(v("1.2.4") > v("1.2.3"))
    }

    @Test
    fun compare_isNumericNotLexicographic() {
        assertTrue(v("1.10") > v("1.9"))
        assertTrue(v("10.0") > v("9.0"))
    }

    @Test
    fun compare_longerVersionWithSamePrefixIsGreater() {
        assertTrue(v("1.2.1") > v("1.2"))
        assertTrue(v("1.2") < v("1.2.1"))
    }

    @Test
    fun compare_trailingZeroCountsAsNewer() {
        // Documents current behaviour: "1.0" is considered newer than "1"
        assertTrue(v("1.0") > v("1"))
    }

    @Test
    fun compare_isAntisymmetric() {
        val a = v("1.4.2")
        val b = v("1.5")
        assertEquals(-a.compareTo(b).sign, b.compareTo(a).sign)
    }

    @Test
    fun compare_isTransitive() {
        val a = v("1.0")
        val b = v("1.1")
        val c = v("2.0")
        assertTrue(a < b && b < c && a < c)
    }

    @Test
    fun sort_ordersVersionsAscending() {
        val sorted = listOf("2.0", "1.10", "1.2.1", "1.2", "1.9", "0.9")
            .map(Version::parse)
            .sorted()

        assertEquals(listOf("0.9", "1.2", "1.2.1", "1.9", "1.10", "2.0").map(Version::parse), sorted)
    }
}
