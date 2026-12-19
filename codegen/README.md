# Codegen: Immich API client

Generates a type-safe Kotlin/Ktor client from the official Immich OpenAPI spec.

- Spec: `spec/immich-openapi-specs.json`, pinned to the commit in `SPEC_PIN.txt` (Immich v4.0.0).
- Generator: Litote `openapi-ktor-client-generator` (Gradle plugin), needs Gradle 9+.
- Output: `../data/immich/src/generated` (committed; the main build needs no codegen run).

The generated models work against Immich v3.x and v4.x: unknown fields from v3
responses (`albums`, `facets`) are ignored, and `generate.sh` defaults
`AlbumResponseDto.isPinned` to `false` because v3.x servers do not send it.

## Regenerate (e.g. after an Immich update)

```sh
# 1. Fetch the new spec pin (see updating SPEC_PIN.txt)
curl -sfL "https://raw.githubusercontent.com/immich-app/immich/<COMMIT>/open-api/immich-openapi-specs.json" -o spec/immich-openapi-specs.json
# 2. Clean output, generate with Gradle 9 and apply the v3.x compatibility patch
./generate.sh
```
