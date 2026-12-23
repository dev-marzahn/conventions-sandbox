package dev.marzahn.conventions.sandbox.desktop

import androidx.compose.foundation.text.BasicText
import androidx.compose.ui.window.singleWindowApplication

fun main() = singleWindowApplication(title = "Conventions sandbox") {
    BasicText(System.getProperty("app.version"))
}
