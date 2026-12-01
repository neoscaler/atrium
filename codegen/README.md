# Codegen: Immich-API-Client

Generiert einen type-sicheren Kotlin/Ktor-Client aus dem offiziellen Immich-OpenAPI-Spec.

- Spec: `spec/immich-openapi-specs.json`, gepinnt auf Commit `SPEC_PIN.txt` (Immich v3.4.0-rc.0).
- Generator: Litote `openapi-ktor-client-generator` (Gradle-Plugin), braucht Gradle 9+.
- Output: `../data/immich/src/generated` (wird committed, Hauptbuild braucht keinen Codegen-Lauf).

## Neu generieren (z. B. nach Immich-Update)

```sh
# 1. Neuen Spec-Pin holen (siehe SPEC_PIN.txt aktualisieren)
curl -sfL "https://raw.githubusercontent.com/immich-app/immich/<COMMIT>/open-api/immich-openapi-specs.json" -o spec/immich-openapi-specs.json
# 2. Generieren mit Gradle 9
gradle generateImmich
```
