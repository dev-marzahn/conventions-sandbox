package sample

import kotlin.test.Test

class ClockTest {
    @Test
    fun strikesTwelve() {
        check(Clock().hour == 12) { "the clock stopped: `tick` ``` fixes #1" }
    }
}
