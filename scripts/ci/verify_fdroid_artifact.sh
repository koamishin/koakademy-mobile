#!/usr/bin/env bash
set -euo pipefail

deps="${1:?Expected runtime dependency report}"
apk="${2:?Expected F-Droid APK}"
# Decode the compiled manifest directly rather than re-parsing apkanalyzer's
# textual XML (which can contain unescaped resource values).
build_tools="$(dirname "$(find "${ANDROID_HOME:?Android SDK required}/build-tools" -name aapt2 | sort -V | tail -1)")"
aapt2="$build_tools/aapt2"
dexdump="$build_tools/dexdump"
test -x "$aapt2"
test -x "$dexdump"
test -s "$deps"
test -s "$apk"
forbidden='com\.google\.(android\.gms|firebase|mlkit|android\.libraries\.identity\.googleid)|androidx\.credentials:credentials-play-services-auth'
if grep -E "$forbidden" "$deps"; then
    echo "Non-free Android dependency in the F-Droid release graph" >&2
    exit 1
fi
echo "Inspecting compiled APK manifest"
manifest="$("$aapt2" dump xmltree "$apk" --file AndroidManifest.xml)"
test -n "$manifest"
if grep -E 'REQUEST_(INSTALL|DELETE)_PACKAGES|com\.google\.(firebase|android\.gms|mlkit)|KoFirebaseMessagingService' <<<"$manifest"; then
    echo "Proprietary component or self-update permission in F-Droid manifest" >&2
    exit 1
fi
test "$("$aapt2" dump packagename "$apk")" = 'com.koamishin.koakademy'
echo "Inspecting every DEX class definition"
dex_dir="$(mktemp -d)"
trap 'rm -rf "$dex_dir"' EXIT
unzip -q -j "$apk" 'classes*.dex' -d "$dex_dir"
test -s "$dex_dir/classes.dex"
for dex in "$dex_dir"/classes*.dex; do
    "$dexdump" -f "$dex" > "$dex_dir/classes.txt"
    grep -Fq 'Class descriptor' "$dex_dir/classes.txt"
    grep -F 'Class descriptor' "$dex_dir/classes.txt" >> "$dex_dir/descriptors.txt"
done
if grep -E 'Lcom/google/(android/gms|firebase|mlkit|android/libraries/identity/googleid)(/|;)' "$dex_dir/descriptors.txt"; then
    echo "Proprietary classes in F-Droid APK" >&2
    exit 1
fi
echo "F-Droid APK: package ID, dependency graph, manifest and DEX checks passed"
