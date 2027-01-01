# A sample Android app on the Kotlin Toolchain

| Workflow in `.github/workflows` | What it does |
| --- | --- |
| `kotlin-android-canary.yml` | Walks this app on an emulator, then publishes its signed APK as the canary |
| `kotlin-android-nightly.yml` | Runs every test and Android Lint, walks the app, then publishes its signed APK as the nightly |
| `kotlin-android-release.yml` | Builds the APK of a nightly again with the release's version and publishes it as the release |
