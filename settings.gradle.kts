pluginManagement {
    repositories {
        mavenLocal {
            content { includeGroup("com.github.dev-marzahn.conventions") }
        }
        google()
        mavenCentral()
        gradlePluginPortal()
    }
    resolutionStrategy {
        eachPlugin {
            if (requested.id.namespace == "conventions") {
                useModule("com.github.dev-marzahn.conventions:plugins:" + requested.version)
            }
        }
    }
}

dependencyResolutionManagement {
    repositories {
        mavenLocal {
            content { includeGroup("com.github.dev-marzahn.conventions") }
        }
        google()
        mavenCentral()
    }
    versionCatalogs {
        create("conventions") {
            from("com.github.dev-marzahn.conventions:catalog:dev")
        }
    }
}

rootProject.name = "sandbox"

include(":clock", ":greeting")
