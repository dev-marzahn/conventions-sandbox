import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(conventions.plugins.kotlin.jvm)
    alias(conventions.plugins.kotlin.compose)
    alias(conventions.plugins.compose.multiplatform)
}

dependencies {
    implementation(compose.desktop.currentOs)
}

val builtCommit = providers.exec { commandLine("git", "rev-parse", "HEAD") }.standardOutput.asText.map(String::trim)

compose.desktop {
    application {
        mainClass = "dev.marzahn.conventions.sandbox.desktop.MainKt"
        jvmArgs(
            "-Dapp.version=${providers.gradleProperty("conventionsVersion").getOrElse("1.0.0")}",
            "-Dapp.channel=${providers.gradleProperty("conventionsChannel").getOrElse("release")}",
            "-Dapp.commit=${builtCommit.get()}",
        )
        nativeDistributions {
            targetFormats(TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ConventionsSandbox"
            packageVersion = providers.gradleProperty("conventionsPackageVersion").getOrElse("1.0.0")
            modules("java.instrument")
        }
    }
}

val writeLibrarySource = tasks.register("writeLibrarySource") {
    val version = providers.gradleProperty("conventionsVersion")
    val librarySource = layout.buildDirectory.file("extra files/library source.txt")
    inputs.property("version", version)
    outputs.file(librarySource)
    doLast {
        librarySource.get().asFile.writeText("The library source for ${version.get()}\n")
    }
}

tasks.named { it == "createReleaseDistributable" }.configureEach {
    dependsOn(writeLibrarySource)
}
