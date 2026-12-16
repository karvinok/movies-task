# Compose Multiplatform App Template

A starter for Android and iOS apps that share Compose UI, navigation, and application logic. Movies is the reference feature for building a screen with network data, paging, and local persistence.

## Quick Start

- Use JDK 21 for Gradle in Android Studio and set `JAVA_HOME` for command-line and Xcode builds.
- For Android, install Android Studio with AGP 9.4 support and SDK Platform 37.2. Use an emulator or device running API 24 or later.
- For iOS, use an Apple silicon Mac with Xcode 26.6 (tested locally) and a simulator running iOS 18.2 or later.

```bash
./scripts/run-mobile.sh android
./scripts/run-mobile.sh ios
```

You can also run `androidApp` from Android Studio or run the `iosApp` scheme in [Xcode](iosApp/iosApp.xcodeproj).

The template builds without credentials. To load the movie catalog, set `TMDB_TOKEN` locally using a TMDB API Read Access Token.

- Android reads `TMDB_TOKEN=...` from `local.properties`. A nonblank build environment variable takes precedence. Set `sdk.dir` in `local.properties` if Gradle needs your SDK path.
- For iOS, create `iosApp/Configuration/Local.xcconfig` with `TMDB_TOKEN = ...`. Xcode expands the setting in Info.plist. Both local files are ignored by Git. Tokens are embedded in built apps and can be extracted.

## Project Structure

- [`androidApp`](androidApp/) hosts the Android launcher, configuration, and resources.
- [`shared/src/commonMain`](shared/src/commonMain/) holds the Compose UI, navigation, design system, domain, and data code.
- [`shared/src/androidMain`](shared/src/androidMain/) and [`shared/src/iosMain`](shared/src/iosMain/) hold platform adapters and the iOS Compose entry point.
- [`iosApp`](iosApp/) hosts the Swift app and Xcode project.

Follow the Movies feature when adding a screen.

- [MoviesScreen](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesScreen.kt) collects state and forwards user actions.
- [MoviesLayout](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesLayout.kt) renders state and provides a preview.
- [MoviesViewModel](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesViewModel.kt) handles intents and updates state.
- Define navigation entries alongside the feature and include them in [RootNavHost](shared/src/commonMain/kotlin/com/karvinok/moviesapp/RootNavHost.kt).

## Tech Stack

- **Build** · Gradle 9.8.1, AGP 9.4.1, Kotlin Multiplatform 2.5.0, KSP 2.3.15
- **UI** · Compose Multiplatform 1.13.0, Material 3 1.13.0, Coil 3.7.0, Haze 2.2.0
- **Navigation and DI** · Navigation 3, Lifecycle 2.11.0, Koin 4.2.2
- **Networking** · Ktor 3.6.2, Ktorfit 2.7.5, Kotlinx Serialization 1.13.0
- **Persistence** · Room 3.0.3, SQLite 2.7.1, Paging 3.5.3

See the [version catalog](gradle/libs.versions.toml) for all dependency pins.

## Build and Verify

```bash
./gradlew :androidApp:assembleDebug :androidApp:assembleRelease
./gradlew :androidApp:lintDebug :shared:lint
./gradlew :shared:allTests
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

The sample still uses database version 3 after upgrading from Room 2 to Room 3. Keep the [exported schemas](shared/schemas/) in Git and provide a migration when changing the schema so users keep their favorites.

Put cross-platform tests in `shared/src/commonTest/kotlin`. The [verification workflow](.github/workflows/verify.yml) runs Android and iOS checks for pull requests.

## Start a New App

1. Set the Android application ID and namespace in [`androidApp/build.gradle.kts`](androidApp/build.gradle.kts) and the iOS product name and bundle ID in [`Config.xcconfig`](iosApp/Configuration/Config.xcconfig). Update the IDs and app names in the [run scripts](scripts/).
2. Replace the sample icons and feature with your app's assets and screens.
3. Configure release signing and versioning before distributing builds. The sample signs release APKs with the debug key. Pass `-PappVersionCode=1234567` to set an explicit build number. Review the [Telegram deployment workflow](.github/workflows/build-and-deploy.yml) before pushing to `main` or `claude/**`.
