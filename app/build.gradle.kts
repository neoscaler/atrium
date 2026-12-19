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
    alias(libs.plugins.roborazzi)
}

// Robolectric resolves android-all itself at test runtime into ~/.m2 unless a directory is given.
// Parallel test JVMs then read a half-copied jar and the native runtime aborts ("Class not found").
// Resolving the jar through Gradle keeps it atomic and checksum-verified; the version is pinned
// as robolectricAndroidAll in gradle/libs.versions.toml and tracks @Config(sdk = [36]).
val robolectricJars = configurations.create("robolectricJars") {
    isCanBeConsumed = false
    isCanBeResolved = true
    isTransitive = false
}

android {
    namespace = "app.atrium"
    compileSdk = libs.versions.compileSdk.get().toInt()
    compileSdkMinor = libs.versions.compileSdkMinor.get().toInt()
    buildFeatures { buildConfig = true }
    testOptions { unitTests.isIncludeAndroidResources = true }
    defaultConfig {
        applicationId = "io.github.neoscaler.atrium"
        minSdk = libs.versions.minSdk.get().toInt()
        targetSdk = libs.versions.targetSdk.get().toInt()
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        ndk { abiFilters += setOf("arm64-v8a", "armeabi-v7a") }
        // Version from the release tag (CI passes -P); the literals are the fallback
        // and what F-Droid's update checker reads statically. Bump both together.
        versionName = (findProperty("versionName") as String?) ?: "1.4.0"
        versionCode = (findProperty("versionCode") as String?)?.toIntOrNull() ?: 10400
    }
    // Byte-identical rebuilds: the dependency blob is signed by Google and would
    // otherwise make every build unique (breaks F-Droid reproducible verification).
    dependenciesInfo {
        includeInApk = false
        includeInBundle = false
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
    implementation(project(":data:calendar"))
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
    debugImplementation(libs.compose.ui.test.manifest)
    testImplementation(libs.junit)
    testImplementation(libs.robolectric)
    add("robolectricJars", libs.robolectric.android.all)
    testImplementation(libs.roborazzi)
    testImplementation(libs.roborazzi.compose)
    testImplementation(libs.androidx.test.ext.junit)
    testImplementation(libs.androidx.test.core)
    testImplementation(platform(libs.compose.bom))
    testImplementation(libs.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.test.ext.junit)
    androidTestImplementation(libs.androidx.test.core)
    androidTestImplementation(libs.androidx.test.runner)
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

// Screenshot-Ausgabe liegt in app/src/test/screenshots (relative Pfade aus den Tests, nicht versioniert).
roborazzi {
    outputDir.set(file("src/test/screenshots"))
}

val robolectricJarDir = layout.buildDirectory.dir("robolectric-jars")

val prepareRobolectricJars = tasks.register<Copy>("prepareRobolectricJars") {
    from(robolectricJars) { include("*.jar") }
    into(robolectricJarDir)
}

tasks.withType<Test>().configureEach {
    dependsOn(prepareRobolectricJars)
    systemProperty("robolectric.dependency.dir", robolectricJarDir.get().asFile.absolutePath)
    // One native graphics runtime per JVM: the screenshot suite is fast enough for a single fork.
    maxParallelForks = 1
}

