#!/usr/bin/env bash
set -euo pipefail

deps="${1:?Expected runtime dependency report}"
apk="${2:?Expected F-Droid APK}"
analyzer="${APKANALYZER:-${ANDROID_HOME:?Android SDK required}/cmdline-tools/latest/bin/apkanalyzer}"
forbidden='com\.google\.(android\.gms|firebase|mlkit|android\.libraries\.identity\.googleid)|androidx\.credentials:credentials-play-services-auth'
if grep -E "$forbidden" "$deps"; then
    echo "Non-free Android dependency in the F-Droid release graph" >&2
    exit 1
fi
manifest="$("$analyzer" manifest print "$apk")"
if grep -E 'REQUEST_(INSTALL|DELETE)_PACKAGES|com\.google\.(firebase|android\.gms|mlkit)|KoFirebaseMessagingService' <<<"$manifest"; then
    echo "Proprietary component or self-update permission in F-Droid manifest" >&2
    exit 1
fi
test "$("$analyzer" manifest application-id "$apk")" = 'com.koamishin.koakademy'
dex="$(mktemp)"
trap 'rm -f "$dex"' EXIT
"$analyzer" dex packages --defined-only "$apk" > "$dex"
if grep -E 'com\.google\.(android\.gms|firebase|mlkit|android\.libraries\.identity\.googleid)' "$dex"; then
    echo "Proprietary classes in F-Droid APK" >&2
    exit 1
fi
echo "F-Droid APK: package ID, dependency graph, manifest and DEX checks passed"
