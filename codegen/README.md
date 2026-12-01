# Codegen: Immich API client

Generates a type-safe Kotlin/Ktor client from the official Immich OpenAPI spec.

- Spec: `spec/immich-openapi-specs.json`, pinned to the commit in `SPEC_PIN.txt` (Immich v3.4.0-rc.0).
- Generator: Litote `openapi-ktor-client-generator` (Gradle plugin), needs Gradle 9+.
- Output: `../data/immich/src/generated` (committed; the main build needs no codegen run).

## Regenerate (e.g. after an Immich update)

```sh
# 1. Fetch the new spec pin (see updating SPEC_PIN.txt)
curl -sfL "https://raw.githubusercontent.com/immich-app/immich/<COMMIT>/open-api/immich-openapi-specs.json" -o spec/immich-openapi-specs.json
# 2. Generate with Gradle 9
gradle generateImmich
```
