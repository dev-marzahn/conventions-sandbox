package dev.marzahn.conventions.sandbox.kotlin

fun aboutText(version: String, lightsOn: Boolean): String = "Version $version, lights ${if (lightsOn) "on" else "off"}"
