#!/usr/bin/env bash
# Release notes from the Conventional Commits between two refs.
# usage: scripts/release-notes.sh <from-ref> [to-ref] [--fastlane]
set -euo pipefail

from=""
to="HEAD"
style="markdown"

for arg in "$@"; do
  case "$arg" in
    --fastlane) style="fastlane" ;;
    -*) echo "unknown option: $arg" >&2; exit 2 ;;
    *) if [ -z "$from" ]; then from="$arg"; else to="$arg"; fi ;;
  esac
done
if [ -z "$from" ]; then
  echo "usage: $0 <from-ref> [to-ref] [--fastlane]" >&2
  exit 2
fi

groups=(features fixes performance maintenance other)
declare -A items=()
declare -A seen=()

pattern='^([a-z]+)(\(([^)]*)\))?!?: (.*)$'
while IFS= read -r subject; do
  [ -n "$subject" ] || continue
  case "$subject" in
    "chore(release):"* | "Merge "* | "Revert \"Merge "*) continue ;;
  esac

  group="other"
  scope=""
  text="$subject"
  if [[ "$subject" =~ $pattern ]]; then
    type="${BASH_REMATCH[1]}"
    scope="${BASH_REMATCH[3]}"
    text="${BASH_REMATCH[4]}"
    case "$type" in
      feat) group="features" ;;
      fix) group="fixes" ;;
      perf) group="performance" ;;
      refactor | build | ci | docs | test | chore | style) group="maintenance" ;;
    esac
  fi

  text="$(printf '%s' "${text:0:1}" | tr '[:lower:]' '[:upper:]')${text:1}"
  key="$group:$scope:$text"
  [ -n "${seen[$key]:-}" ] && continue
  seen[$key]=1
  items[$group]+="$scope"$'\t'"$text"$'\n'
done < <(git log "$from..$to" --no-merges --format='%s')

labels=("Features" "Fixes" "Performance" "Maintenance" "Other")
fastlane_labels=("New" "Fixed" "Faster" "Maintenance" "Other")

if [ "$style" = "markdown" ]; then
  for i in "${!groups[@]}"; do
    [ -n "${items[${groups[$i]}]:-}" ] || continue
    printf '### %s\n\n' "${labels[$i]}"
    while IFS=$'\t' read -r scope text; do
      [ -n "$text" ] || continue
      if [ -n "$scope" ]; then
        printf -- '- **%s**: %s\n' "$scope" "$text"
      else
        printf -- '- %s\n' "$text"
      fi
    done <<< "${items[${groups[$i]}]}"
    printf '\n'
  done
  printf '**Full Changelog**: https://github.com/%s/compare/%s...%s\n' \
    "${GITHUB_REPOSITORY:-neoscaler/atrium}" "$from" "$to"
else
  for i in "${!groups[@]}"; do
    [ -n "${items[${groups[$i]}]:-}" ] || continue
    while IFS=$'\t' read -r scope text; do
      [ -n "$text" ] || continue
      if [ -n "$scope" ]; then
        printf '%s: %s: %s\n' "${fastlane_labels[$i]}" "$scope" "$text"
      else
        printf '%s: %s\n' "${fastlane_labels[$i]}" "$text"
      fi
    done <<< "${items[${groups[$i]}]}"
  done
fi
