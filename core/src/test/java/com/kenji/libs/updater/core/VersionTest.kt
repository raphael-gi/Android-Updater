package com.kenji.libs.updater.core

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sign

class VersionTest {

    private fun v(raw: String) = Version.parse(raw)

    @Test
    fun `parse simple version`() {
        assertEquals("1.2.3", v("1.2.3").toString())
    }

    @Test
    fun `parse single number`() {
        assertEquals("7", v("7").toString())
    }

    @Test
    fun `parse strips tag prefix`() {
        assertEquals(v("1.2.3"), v("v1.2.3"))
        assertEquals(v("2.0"), v("release-2.0"))
    }

    @Test
    fun `parse strips suffix`() {
        assertEquals(v("1.2.3"), v("1.2.3-beta"))
        assertEquals(v("1.2.3"), v("v1.2.3 (build 42)"))
    }

    @Test
    fun `parse uses first numeric sequence`() {
        assertEquals(v("1.2"), v("v1.2-rc3"))
    }

    @Test
    fun `parse normalizes leading zeros`() {
        assertEquals(v("1.2.3"), v("01.02.003"))
        assertEquals("1.2.3", v("01.02.003").toString())
    }

    @Test
    fun `parse ignores trailing dot`() {
        assertEquals(v("1.2"), v("1.2."))
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parse empty string throws`() {
        v("")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parse without digits throws`() {
        v("latest")
    }

    @Test(expected = IllegalArgumentException::class)
    fun `parse number too large for int throws`() {
        v("99999999999.0")
    }

    @Test
    fun `equals same parts`() {
        assertEquals(v("1.2.3"), v("1.2.3"))
    }

    @Test
    fun `equals different parts`() {
        assertNotEquals(v("1.2.3"), v("1.2.4"))
    }

    @Test
    fun `equals different length`() {
        assertNotEquals(v("1.0"), v("1"))
    }

    @Test
    fun `hashCode equal versions have equal hash`() {
        assertEquals(v("v1.2.3").hashCode(), v("1.2.3-beta").hashCode())
    }

    @Test
    fun `hashCode works in sets`() {
        val set = setOf(v("1.0"), v("v1.0"), v("1.0.0"), v("2.0"))
        assertEquals(3, set.size)
    }

    @Test
    fun `equals is consistent with compareTo`() {
        val pairs = listOf("1.2.3" to "v1.2.3", "1.0" to "1", "1.9" to "1.10")
        for ((a, b) in pairs) {
            assertEquals(v(a) == v(b), v(a).compareTo(v(b)) == 0)
        }
    }

    @Test
    fun `compare equal versions`() {
        assertEquals(0, v("1.2.3").compareTo(v("v1.2.3")))
    }

    @Test
    fun `compare major difference`() {
        assertTrue(v("2.0.0") > v("1.9.9"))
        assertTrue(v("1.9.9") < v("2.0.0"))
    }

    @Test
    fun `compare minor difference`() {
        assertTrue(v("1.3.0") > v("1.2.9"))
    }

    @Test
    fun `compare patch difference`() {
        assertTrue(v("1.2.4") > v("1.2.3"))
    }

    @Test
    fun `compare is numeric not lexicographic`() {
        assertTrue(v("1.10") > v("1.9"))
        assertTrue(v("10.0") > v("9.0"))
    }

    @Test
    fun `compare longer version with same prefix is greater`() {
        assertTrue(v("1.2.1") > v("1.2"))
        assertTrue(v("1.2") < v("1.2.1"))
    }

    @Test
    fun `compare trailing zero counts as newer`() {
        assertTrue(v("1.0") > v("1"))
    }

    @Test
    fun `compare is antisymmetric`() {
        val a = v("1.4.2")
        val b = v("1.5")
        assertEquals(-a.compareTo(b).sign, b.compareTo(a).sign)
    }

    @Test
    fun `compare is transitive`() {
        val a = v("1.0")
        val b = v("1.1")
        val c = v("2.0")
        assertTrue(a < b && b < c && a < c)
    }

    @Test
    fun `sort orders versions ascending`() {
        val sorted = listOf("2.0", "1.10", "1.2.1", "1.2", "1.9", "0.9")
            .map(Version::parse)
            .sorted()

        assertEquals(
            listOf("0.9", "1.2", "1.2.1", "1.9", "1.10", "2.0").map(Version::parse),
            sorted
        )
    }
}
