package com.flipfocus.app

import com.flipfocus.app.util.Mountains
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MountainsTest {

    @Test
    fun birDakika_besMetre() {
        assertEquals(5, Mountains.metersFor(60_000L))
        assertEquals(125, Mountains.metersFor(25 * 60_000L))
        assertEquals(300, Mountains.metersFor(60 * 60_000L))
    }

    @Test
    fun sifirMetre_uludagdanBaslar() {
        val p = Mountains.progressFor(0)
        assertEquals("Uludağ", p.mountain.name)
        assertEquals(0, p.conqueredCount)
        assertFalse(p.allDone)
    }

    @Test
    fun uludagBitince_erciyeseGecer() {
        val p = Mountains.progressFor(2543 + 100)
        assertEquals("Erciyes", p.mountain.name)
        assertEquals(100, p.climbedOnMountain)
        assertEquals(1, p.conqueredCount)
    }

    @Test
    fun tumDaglarBitince_everestteKalir() {
        val total = Mountains.ladder.sumOf { it.heightM }
        val p = Mountains.progressFor(total + 500)
        assertEquals("Everest", p.mountain.name)
        assertEquals(Mountains.ladder.size, p.conqueredCount)
        assertTrue(p.allDone)
    }
}