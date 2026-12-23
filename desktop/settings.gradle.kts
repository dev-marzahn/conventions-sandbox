pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        exclusiveContent {
            forRepository { maven("https://dev-marzahn.github.io/conventions/maven") }
            filter { includeGroup("com.github.dev-marzahn.conventions") }
        }
    }
    versionCatalogs {
        create("conventions") {
            from("com.github.dev-marzahn.conventions:catalog:107.0.0")
        }
    }
}

rootProject.name = "conventions-sandbox-desktop"

include(":desktopApp")
