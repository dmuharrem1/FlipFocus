package com.flipfocus.app

import com.flipfocus.app.sensor.FaceDownClassifier
import org.junit.Assert
import org.junit.Test

class FaceDownClassifierTest {

    private fun FaceDownClassifier.feed(x: Float, y: Float, z: Float, times: Int = 30): Boolean {
        var result = false
        repeat(times) { result = update(x, y, z) }
        return result
    }

    @Test
    fun ekranYukariyken_tersDegil() {
        Assert.assertFalse(FaceDownClassifier().feed(0f, 0f, 9.81f))
    }

    @Test
    fun ekranAsagiyken_ters() {
        Assert.assertTrue(FaceDownClassifier().feed(0f, 0f, -9.81f))
    }

    @Test
    fun dikTutulurken_tersDegil() {
        Assert.assertFalse(FaceDownClassifier().feed(0f, 9.81f, 0f))
    }

    @Test
    fun tersSonraCevrilince_tersDegil() {
        val c = FaceDownClassifier()
        Assert.assertTrue(c.feed(0f, 0f, -9.81f))
        Assert.assertFalse(c.feed(0f, 0f, 9.81f))
    }

    @Test
    fun histerezis_hafifEgimdeDurumKorunur() {
        val x = 5.6f
        val z = -8.05f
        Assert.assertFalse(FaceDownClassifier().feed(x, 0f, z))

        val alreadyDown = FaceDownClassifier()
        alreadyDown.feed(0f, 0f, -9.81f)
        Assert.assertTrue(alreadyDown.feed(x, 0f, z))
    }
}