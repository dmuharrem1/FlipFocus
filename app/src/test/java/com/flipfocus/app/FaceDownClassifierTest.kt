package com.flipfocus.app

import com.flipfocus.app.sensor.FaceDownClassifier
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FaceDownClassifierTest {

    private fun FaceDownClassifier.feed(x: Float, y: Float, z: Float, times: Int = 30): Boolean {
        var result = false
        repeat(times) { result = update(x, y, z) }
        return result
    }

    @Test
    fun ekranYukariyken_tersDegil() {
        assertFalse(FaceDownClassifier().feed(0f, 0f, 9.81f))
    }

    @Test
    fun ekranAsagiyken_ters() {
        assertTrue(FaceDownClassifier().feed(0f, 0f, -9.81f))
    }

    @Test
    fun dikTutulurken_tersDegil() {
        assertFalse(FaceDownClassifier().feed(0f, 9.81f, 0f))
    }

    @Test
    fun tersSonraCevrilince_tersDegil() {
        val c = FaceDownClassifier()
        assertTrue(c.feed(0f, 0f, -9.81f))
        assertFalse(c.feed(0f, 0f, 9.81f))
    }

    @Test
    fun otuzDereceEgik_tersSayilir() {
        assertTrue(FaceDownClassifier().feed(4.9f, 0f, -8.5f))
    }

    @Test
    fun histerezis_ortaEgimdeDurumKorunur() {
        val x = 7.0f
        val z = -6.87f
        assertFalse(FaceDownClassifier().feed(x, 0f, z))

        val alreadyDown = FaceDownClassifier()
        alreadyDown.feed(0f, 0f, -9.81f)
        assertTrue(alreadyDown.feed(x, 0f, z))
    }
}