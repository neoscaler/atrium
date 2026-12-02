// Signing key lives outside the repo (public project); credentials in gitignored keystore.properties
// (local file, or written by CI from GitHub secrets). Without it, both build types use the debug key.
val keystoreProperties = rootProject.file("keystore.properties")
val signingProps: Map<String, String> = if (keystoreProperties.exists()) {
    keystoreProperties.readLines().filter { '=' in it }.associate { line ->
        val idx = line.indexOf('=')
        line.substring(0, idx) to line.substring(idx + 1)
    }
} else {
    emptyMap()
}
val signingName = if (signingProps.isNotEmpty()) "atrium" else "debug"

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt)
    alias(libs.plugins.ksp)
    alias(libs.plugins.paparazzi)
}
android {
    namespace = "app.atrium"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()
    buildFeatures { buildConfig = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
    defaultConfig {
        applicationId = "app.atrium"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        ndk { abiFilters += setOf("arm64-v8a", "armeabi-v7a") }
        // Version aus CI-Properties (Tag), lokal Fallback
        versionCode = (findProperty("versionCode") as String?)?.toIntOrNull() ?: 1
        versionName = (findProperty("versionName") as String?) ?: "0.1.0"
    }
    signingConfigs {
        if (signingProps.isNotEmpty()) {
            create("atrium") {
                storeFile = file(signingProps.getValue("storeFile"))
                storePassword = signingProps.getValue("storePassword")
                keyAlias = signingProps.getValue("keyAlias")
                keyPassword = signingProps.getValue("keyPassword")
            }
        }
    }
    buildTypes {
        debug {
            signingConfig = signingConfigs.getByName(signingName)
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfig = signingConfigs.getByName(signingName)
        }
    }
}
dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:model"))
    implementation(project(":core:network"))
    implementation(project(":core:datastore"))
    implementation(project(":core:designsystem"))
    implementation(project(":domain"))
    implementation(project(":data:immich"))
    implementation(project(":data:location"))
    implementation(project(":data:weather"))
    implementation(project(":data:settings"))
    implementation(project(":feature:settings"))
    implementation(project(":feature:player"))
    implementation(project(":feature:dream"))
    implementation(project(":core:ui"))
    implementation(project(":core:media"))

    implementation(platform(libs.compose.bom))
    implementation(libs.compose.ui)
    implementation(libs.compose.foundation)
    implementation(libs.compose.material3)
    implementation(libs.compose.ui.tooling.preview)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.androidx.core.ktx)
    implementation(libs.media3.exoplayer)
    implementation(libs.coil.compose)
    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
    debugImplementation(libs.leakcanary)
    testImplementation(libs.junit)
    testImplementation(libs.paparazzi)
}

android {
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17) }
}

// Paparazzi native rendering SIGABRTs the test worker on CI runners (flaky);
// screenshots stay available locally via :app:recordPaparazziDebug / :app:testPaparazziDebug
tasks.withType<org.gradle.api.tasks.testing.Test>()
    .matching { it.name == "testDebugUnitTest" }
    .configureEach {
        if (findProperty("includePaparazziTests") != "true") {
            filter {
                excludeTestsMatching("app.atrium.demo.PlayerScreenshotTest")
                excludeTestsMatching("app.atrium.setup.SetupScreenshotTest")
                excludeTestsMatching("app.atrium.player.PlayerFrameTest")
            }
        }
    }
