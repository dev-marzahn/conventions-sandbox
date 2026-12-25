package sample

import kotlin.test.Test
import kotlin.test.assertEquals

class ClockTest {
    @Test
    fun strikesTwelve() {
        assertEquals(12, Clock().hour)
    }
}
