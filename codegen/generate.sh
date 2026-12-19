#!/usr/bin/env bash
# Regenerate the Immich API client from spec/immich-openapi-specs.json.
# The generated models stay compatible with Immich v3.x servers, which do not
# send AlbumResponseDto.isPinned yet.
set -euo pipefail
cd "$(dirname "$0")"

rm -rf ../data/immich/src/generated/src
../gradlew -p . generateImmich "$@"

python3 - <<'PY'
from pathlib import Path

file = Path("../data/immich/src/generated/src/main/kotlin/app/atrium/data/immich/api/model/AlbumResponseDto.kt")
source = file.read_text()
field = "public val isPinned: Boolean,"
assert field in source, "isPinned field missing in generated AlbumResponseDto"
file.write_text(source.replace(field, "public val isPinned: Boolean = false,", 1))
PY
