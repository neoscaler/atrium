// Maven Central first: F-Droid's scanner only trusts the well-known repositories and
// rejects builds that resolve artifacts elsewhere. The Google mirror stays as a fallback
// because Maven Central answers with 429 on shared CI egress IPs; it serves the same
// artifacts, and a brand-new one missing there (404) falls through to the next repository.
pluginManagement {
    repositories {
        google()
        mavenCentral()
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2/")
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2/")
    }
}
rootProject.name = "atrium"

include(
    ":app",
    ":core:common",
    ":core:model",
    ":core:network",
    ":core:datastore",
    ":core:designsystem",
    ":core:ui",
    ":core:input",
    ":core:media",
    ":domain",
    ":data:calendar",
    ":data:immich",
    ":data:location",
    ":data:weather",
    ":data:settings",
    ":feature:settings",
    ":feature:player",
    ":feature:dream",
)
