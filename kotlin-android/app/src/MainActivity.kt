package dev.marzahn.conventions.sandbox.kotlin

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import dev.marzahn.conventions.features.Features
import dev.marzahn.conventions.version.AppVersion

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val about = Button(this).apply {
            text = "About"
            isAllCaps = false
            gravity = Gravity.CENTER
            setOnClickListener { text = "Version ${AppVersion.NAME}, $lights" }
        }
        setContentView(about)
    }

    private val lights = if (Features.LIGHTS) "lights on" else "lights off"
}
