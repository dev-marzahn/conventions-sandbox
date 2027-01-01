package dev.marzahn.conventions.sandbox.kotlin

import kotlin.test.Test
import kotlin.test.assertEquals

class AboutTextTest {
    @Test
    fun saysThatTheLightsAreOff() {
        assertEquals("Version 104.0.0, lights off", aboutText("104.0.0", lightsOn = false))
    }
}
