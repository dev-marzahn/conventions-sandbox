package sample

import kotlin.test.Test

class PlainTest {
    @Test
    fun addsUp() {
        check(listOf(1, 1).sum() == 3) { "one and one are two" }
    }
}
