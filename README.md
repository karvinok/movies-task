# CMP App Template

A starter template for building Android and iOS apps with Compose Multiplatform.
Movies is a reference feature that demonstrates the `Screen` / `Layout` /
`ViewModel` pattern, navigation, networking, paging, and local persistence.

```mermaid
flowchart TD
    Android[androidApp: Android launcher] --> Shared[shared: UI, features, platform adapters]
    iOS[iosApp: Swift host] --> Framework[ComposeApp.framework]
    Shared --> Framework
```

## Tech Stack

Versions are pinned in the [Gradle version catalog](gradle/libs.versions.toml) and the Gradle wrapper.

| Component | Version |
|---|---|
| Gradle / AGP | 9.8.1 / 9.4.1 |
| Kotlin Multiplatform / Compose compiler | 2.5.0 |
| Compose Multiplatform | 1.13.0 |
| Material 3 / Material icons | 1.13.0 / 1.7.3 (independently versioned) |
| Navigation 3 runtime / KMP UI | 1.2.2 / 1.2.0 |
| Lifecycle / Activity Compose / App Startup | 2.11.0 / 1.13.0 / 1.2.0 |
| Koin | 4.2.2 |
| KSP / Ktorfit / Ktor | 2.3.15 / 2.7.5 / 3.6.2 |
| Kotlinx Serialization | 1.13.0 |
| Haze / Haze Blur | 2.2.0 |
| Room / SQLite / Paging | 3.0.3 / 2.7.1 / 3.5.3 |
| Coil | 3.7.0 (Skiko compatibility with CMP 1.13) |
| Gradle runtime JDK / JVM bytecode | 21 / 11 |
| Android min / target / compile SDK | 24 / 36 / 37.2 |

Install Android SDK Platform 37.2. Use Android Studio with support for AGP 9.4
and set its Gradle JDK to 21.
Xcode must also find JDK 21 through `JAVA_HOME`. Kotlin's compatibility matrix
lists Xcode 27.0 for Kotlin 2.5.0.

## Configuration

Create an ignored `local.properties` with your Android SDK path and TMDB values:

```properties
sdk.dir=/path/to/Android/sdk
BASE_URL=https://api.themoviedb.org/3/
TMDB_API_KEY=your_api_key
TMDB_TOKEN=your_read_access_token
```

Android environment variables take precedence over this file. The launcher
constructs `AppConfig` and passes it to shared DI; shared code does not depend
on application `BuildConfig`. For iOS, set `BASE_URL`, `TMDB_API_KEY`, and
`TMDB_TOKEN` in the host's Info.plist. Do not commit credentials.

Builds work without TMDB credentials, but live movie loading requires them.

## Build and run

```bash
./gradlew :androidApp:assembleDebug
./gradlew :androidApp:assembleRelease
./gradlew :androidApp:lintDebug :shared:lint
./gradlew :shared:allTests # Currently NO-SOURCE; add tests in commonTest
./gradlew :shared:linkDebugFrameworkIosSimulatorArm64
./gradlew :shared:linkReleaseFrameworkIosArm64

./scripts/run-mobile.sh android
./scripts/run-mobile.sh ios
./scripts/run-mobile.sh all

# Explicit devices
./scripts/run-android.sh <device-serial>
./scripts/run-ios.sh "iPhone 17 Pro"
```

Android APKs are under `androidApp/build/outputs/apk/`. The template's release
variant uses debug signing; supply production signing in a derived application.
Use `-PappVersionCode=<integer>` for a fixed release build number. The default
preserves the existing timestamp-based version scheme and is reused with the
Gradle configuration cache. Supply an increasing explicit number for distribution.

Open `iosApp/iosApp.xcodeproj` and run the `iosApp` scheme for iOS. Its build phase
calls `:shared:embedAndSignAppleFrameworkForXcode`; Swift imports `ComposeApp`.

The PR verification workflow builds both platforms and runs their shared test tasks.
The shared module applies standalone Android lint; the launcher also checks dependencies. The Telegram delivery
workflow remains separate and runs only on its configured delivery triggers.

## Layout

```text
androidApp/src/main/     # Activity, startup, manifest, launcher resources
shared/src/
  commonMain/kotlin/    # App, Screen/Layout/ViewModel, domain/data, shared design
  androidMain/kotlin/   # Android database, network and navigation adapters
  iosMain/kotlin/       # UIKit host and iOS adapters/configuration
  commonTest/kotlin/    # Shared tests when added
iosApp/                 # Swift host and Xcode project
```

Start new screens from `MoviesScreen`, `MoviesLayout`, and `MoviesViewModel`.
Keep feature logic outside reusable design components.

## Reusing the blur header

`BlurHeader` lives in `shared` under `core/design/components`. It accepts a local
`HazeState`, a style, an enable switch, and arbitrary Compose content. Create the
state in the screen's composition, not DI or a ViewModel.

```kotlin
val hazeState = rememberHazeState()
Box {
    LazyColumn(Modifier.fillMaxSize().hazeSource(hazeState)) {
        // Screen content; give it top contentPadding equal to the header height.
    }
    BlurHeader(hazeState = hazeState, modifier = Modifier.align(Alignment.TopCenter)) {
        MyHeaderContent(Modifier.statusBarsPadding())
    }
}
```

The header overlays the scrolling source. Its background is blurred while its
controls stay sharp. The caller owns insets and content padding; Movies measures
its changing header height, including search and the top system inset.

Use `headerBlurStyle().then { blurRadius(28.dp) }` to customize the theme preset,
or supply your own `HazeBlurStyle`. Set `blurEnabled = false` for the themed
fallback. Android API 30 and below use Haze's default scrim fallback. The example
uses explicit sources and clears retained output when they disappear.

Previews exercise the fallback. Validate real blur and scrolling on Android and
iOS; a preview or successful compilation does not establish runtime quality.
