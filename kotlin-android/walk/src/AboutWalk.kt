package dev.marzahn.conventions.sandbox.kotlin.walk

import android.content.Intent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern
import org.junit.Test

private const val APP = "dev.marzahn.conventions.sandbox.kotlin"
private const val STEP_TIMEOUT_MILLIS = 10_000L

class AboutWalk {
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)

    @Test
    fun showsTheVersionWithTheLightsOn() {
        openApp()
        find(By.text("About")).click()
        find(By.text(Pattern.compile("Version .+, lights on")))
    }

    private fun openApp() {
        val context = instrumentation.context
        val launch = checkNotNull(context.packageManager.getLaunchIntentForPackage(APP)) { "$APP is not installed" }
        context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }

    private fun find(selector: BySelector): UiObject2 =
        checkNotNull(device.wait(Until.findObject(selector.pkg(APP)), STEP_TIMEOUT_MILLIS)) {
            "The app never showed $selector"
        }
}
