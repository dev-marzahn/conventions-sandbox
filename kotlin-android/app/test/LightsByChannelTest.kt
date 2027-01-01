package dev.marzahn.conventions.sandbox.kotlin

import dev.marzahn.conventions.features.Features
import kotlin.test.Test
import kotlin.test.assertEquals
import org.junit.jupiter.api.Tag

@Tag("heavy")
class LightsByChannelTest {
    @Test
    fun theLightsAreOnInACanaryAndANightly() {
        val channel: String? = System.getenv("CONVENTIONS_CHANNEL")
        assertEquals(channel in setOf("canary", "nightly"), Features.LIGHTS)
    }
}
