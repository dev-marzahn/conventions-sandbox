package dev.marzahn.conventions.desktopinstallers

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DefaultWindowExceptionHandlerFactory
import androidx.compose.ui.window.LocalWindowExceptionHandlerFactory
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowExceptionHandler
import androidx.compose.ui.window.WindowExceptionHandlerFactory
import androidx.compose.ui.window.application

@OptIn(ExperimentalComposeUiApi::class)
fun main() {
    val scenario = System.getenv("SAMPLE_SCENARIO") ?: "draws"
    println("sample: $scenario, user.home=${System.getProperty("user.home")}, HOME=${System.getenv("HOME")}")
    application {
        CompositionLocalProvider(LocalWindowExceptionHandlerFactory provides handlerFor(scenario)) {
            Window(onCloseRequest = ::exitApplication, title = "Sample") { Screen(scenario) }
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
private fun handlerFor(scenario: String): WindowExceptionHandlerFactory = when {
    scenario.endsWith("-dialog") -> DefaultWindowExceptionHandlerFactory
    scenario.endsWith("-logged") -> WindowExceptionHandlerFactory { WindowExceptionHandler { it.printStackTrace() } }
    else -> WindowExceptionHandlerFactory { WindowExceptionHandler { } }
}

@Composable
private fun Screen(scenario: String) = when {
    scenario == "draws" -> BasicText(System.getProperty("sample.version"))
    scenario == "blank" -> Unit
    scenario.startsWith("composing-throws") -> throw VerifyError("planted while composing")
    scenario.startsWith("drawing-throws") -> Column {
        BasicText(System.getProperty("sample.version"))
        Canvas(Modifier.size(100.dp)) { throw VerifyError("planted while drawing") }
    }
    else -> error("Unknown scenario $scenario")
}
