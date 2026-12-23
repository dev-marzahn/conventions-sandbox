package sample

import kotlin.test.Test

class GreetingTest {
    @Test
    fun saysHello() {
        check(Greeting().text == "hello") { "the greeting changed" }
    }
}
