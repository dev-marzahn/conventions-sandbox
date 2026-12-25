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
