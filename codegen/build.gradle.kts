plugins {
    java
    id("org.litote.openapi.ktor.client.generator.gradle") version "0.10.0"
}

java {
    toolchain {
        languageVersion = JavaLanguageVersion.of(21)
    }
}

apiClientGenerator {
    generators {
        create("immich") {
            openApiFile = file("spec/immich-openapi-specs.json")
            outputDirectory = file("../data/immich/src/generated")
            basePackage = "app.atrium.data.immich.api"
            engine = "io.ktor.client.engine.okhttp.OkHttp"
            userAgent = "atrium/0.1.0 (Android)"
            allowedPaths = listOf(
                "/auth/validateToken",
                "/search/metadata",
                "/search/random",
                "/albums",
                "/albums/{id}/assets",
                "/memories",
                "/tags",
                "/people",
                "/faces",
                "/server/version",
                "/assets/{id}",
                "/assets/statistics",
                "/search/statistics",
            )
        }
    }
}
