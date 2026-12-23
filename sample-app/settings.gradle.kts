pluginManagement {
    repositories {
        maven("https://dev-marzahn.github.io/conventions/maven") {
            content { includeGroup("com.github.dev-marzahn.conventions") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "conventions") {
                useModule("com.github.dev-marzahn.conventions:plugins:104.0.0")
            }
        }
    }
}

dependencyResolutionManagement {
    repositories {
        maven("https://dev-marzahn.github.io/conventions/maven") {
            content { includeGroup("com.github.dev-marzahn.conventions") }
        }
        google()
        mavenCentral()
    }
}

rootProject.name = "sample-app"
