import java.util.Properties
import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    alias(libs.plugins.androidApplication)
    alias(libs.plugins.composeCompiler)
    alias(libs.plugins.composeMultiplatform)
}

val localConfig = Properties().apply {
    val configText = providers.fileContents(rootProject.layout.projectDirectory.file("local.properties")).asText.orNull
    configText?.reader()?.use { load(it) }
}
fun configValue(name: String, default: String = ""): String =
    providers.environmentVariable(name).orNull?.takeIf { it.isNotBlank() }
        ?: localConfig.getProperty(name)?.takeIf { it.isNotBlank() }
        ?: default
fun String.asJavaString(): String = "\"" + replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r") + "\""

android {
    namespace = "com.karvinok.moviesapp"
    compileSdk {
        version = release(libs.versions.android.compileSdk.get().toInt()) {
            minorApiLevel = libs.versions.android.compileSdkMinor.get().toInt()
        }
    }
    buildFeatures { buildConfig = true }
    lint { checkDependencies = true }
    defaultConfig {
        applicationId = "com.karvinok.moviesapp"
        minSdk = libs.versions.android.minSdk.get().toInt()
        targetSdk = libs.versions.android.targetSdk.get().toInt()
        // Preserve the existing app's version scheme; releases can supply a fixed build number.
        versionCode = providers.gradleProperty("appVersionCode").orNull?.toInt()
            ?: (System.currentTimeMillis() / 1_000_000).toInt()
        versionName = "1.0"
        buildConfigField("String", "BASE_URL", configValue("BASE_URL", "https://api.themoviedb.org/3/").asJavaString())
        buildConfigField("String", "API_KEY", configValue("TMDB_API_KEY").asJavaString())
        buildConfigField("String", "TOKEN", configValue("TMDB_TOKEN").asJavaString())
    }
    packaging { resources.excludes += "/META-INF/{AL2.0,LGPL2.1}" }
    buildTypes {
        getByName("release") {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("debug")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}
kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_11) } }
dependencies {
    implementation(projects.shared)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.startup.runtime)
    implementation(libs.koin.android)
    implementation(libs.compose.runtime)
    debugImplementation(libs.compose.tooling)
}
