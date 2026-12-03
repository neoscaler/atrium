// Maven Central antwortet auf gemeinsam genutzten CI-Egress-IPs sporadisch mit 429.
// Der Google-Spiegel liefert dieselben Artefakte; mavenCentral() bleibt als Fallback,
// falls ein brandneues Artefakt im Spiegel noch fehlt (404 -> naechstes Repository).
pluginManagement {
    repositories {
        google()
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2/")
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        maven(url = "https://maven-central.storage-download.googleapis.com/maven2/")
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
