# A sample Android app on the Kotlin Toolchain

| Workflow in `.github/workflows` | What it does |
| --- | --- |
| `kotlin-android-canary.yml` | Walks this app on an emulator, then publishes its signed APK as the canary |
| `kotlin-android-nightly.yml` | Runs every test and Android Lint, walks the app, then publishes its signed APK as the nightly |
| `kotlin-android-release.yml` | Builds the APK of a nightly again with the release's version and publishes it as the release |

The nightly is disabled between tests, so that its schedule doesn't replace a nightly that another test needs:

```sh
gh workflow enable kotlin-android-nightly.yml
gh workflow run kotlin-android-nightly.yml
gh workflow disable kotlin-android-nightly.yml
```

Disable it only after its run has ended.
