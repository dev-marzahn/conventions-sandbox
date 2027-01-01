package sample

import kotlin.test.Test
import kotlin.test.assertEquals

class ToolchainClockTest {
    @Test
    fun alwaysFails() {
        assertEquals(3, hour(minutes = 120))
    }
}
