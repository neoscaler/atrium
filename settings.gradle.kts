pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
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
    ":data:immich",
    ":data:location",
    ":data:weather",
    ":data:settings",
    ":feature:settings",
    ":feature:player",
    ":feature:dream",
)
