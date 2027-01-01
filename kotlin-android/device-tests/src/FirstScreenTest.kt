package dev.marzahn.conventions.sandbox.kotlin.devicetests

import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until
import org.junit.Assert.assertTrue
import org.junit.Test

private const val APP = "dev.marzahn.conventions.sandbox.kotlin"
private const val START_TIMEOUT_MILLIS = 10_000L

class FirstScreenTest {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()

    @Test
    fun theAppOpensWithTheAboutButton() {
        val context = instrumentation.context
        val launch = checkNotNull(context.packageManager.getLaunchIntentForPackage(APP)) { "$APP is not installed" }
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))

        val aboutButton = Until.hasObject(By.pkg(APP).text("About"))
        assertTrue(UiDevice.getInstance(instrumentation).wait(aboutButton, START_TIMEOUT_MILLIS))
    }
}
