# Compose Multiplatform App Template

A starter for Android and iOS apps that share Compose UI, navigation, and application logic. Movies is the reference feature for building a screen with network data, paging, and local persistence.

## Quick Start

- **Toolchain** — JDK 21. Set it as the Gradle JDK in Android Studio and make it available through `JAVA_HOME` for command-line and Xcode builds.
- **Android** — Android Studio with AGP 9.4 support, Android SDK Platform 37.2, and an Android emulator or connected device. The app supports Android API 24 and later.
- **iOS** — macOS on Apple silicon, Xcode 27.0, and an iOS simulator. The app targets iOS 18.2 and later.

```bash
./scripts/run-mobile.sh android
./scripts/run-mobile.sh ios
```

You can also run `androidApp` from Android Studio or open [the Xcode project](iosApp/iosApp.xcodeproj) and run the `iosApp` scheme. Set up [sample data](#sample-data) to load the movie catalog.

## Project Structure

| Path | Responsibility |
| --- | --- |
| [`androidApp`](androidApp/) | Android launcher, app configuration, and resources |
| [`shared/src/commonMain`](shared/src/commonMain/) | Compose UI, navigation, design system, domain, and data |
| [`shared/src/androidMain`](shared/src/androidMain/) and [`shared/src/iosMain`](shared/src/iosMain/) | Platform adapters and iOS Compose entry point |
| [`iosApp`](iosApp/) | Swift host and Xcode project |

Use [MoviesScreen](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesScreen.kt) to see how to collect UI state and forward user actions. [MoviesLayout](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesLayout.kt) renders that state and provides a preview. [MoviesViewModel](shared/src/commonMain/kotlin/com/karvinok/moviesapp/presentation/movies/MoviesViewModel.kt) handles intents and updates state. Define navigation entries alongside each feature and include them in [RootNavHost](shared/src/commonMain/kotlin/com/karvinok/moviesapp/RootNavHost.kt).

## Tech Stack

| Area | Components |
| --- | --- |
| Build | Gradle 9.8.1 · AGP 9.4.1 · Kotlin Multiplatform 2.5.0 · KSP 2.3.15 |
| UI | Compose Multiplatform 1.13.0 · Material 3 1.13.0 · Coil 3.7.0 · Haze 2.2.0 |
| Navigation and DI | Navigation 3 · Lifecycle 2.11.0 · Koin 4.2.2 |
| Networking | Ktor 3.6.2 · Ktorfit 2.7.5 · Kotlinx Serialization 1.13.0 |
| Persistence | Room 3.0.3 · SQLite 2.7.1 · Paging 3.5.3 |

See the [version catalog](gradle/libs.versions.toml) for all dependency pins.

## Sample Data

The template builds without credentials. Live Movies data requires a TMDB API Read Access Token.

- **Android** — set `TMDB_TOKEN` in `local.properties` or in the build environment. Set `sdk.dir` in the same file if Gradle needs your local SDK path.
- **iOS** — set `TMDB_TOKEN` in your local copy of `iosApp/iosApp/Info.plist`. Keep credential changes out of Git.

## Build and Verify

```bash
./gradlew :androidApp:assembleDebug :androidApp:assembleRelease
./gradlew :androidApp:lintDebug :shared:lint
./gradlew :shared:allTests
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
```

Put cross-platform tests in `shared/src/commonTest/kotlin`. The [verification workflow](.github/workflows/verify.yml) runs Android and iOS checks for pull requests.

## Start a New App

1. Set the Android application ID and namespace in [`androidApp/build.gradle.kts`](androidApp/build.gradle.kts) and the iOS product name and bundle ID in [`Config.xcconfig`](iosApp/Configuration/Config.xcconfig). Update the IDs and app names in the [run scripts](scripts/).
2. Replace the sample icons and feature with your app's assets and screens.
3. Configure release signing and versioning for your app before distributing builds.
