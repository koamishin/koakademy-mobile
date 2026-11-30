#!/usr/bin/env bash
# Ensures an Android signing keystore exists so release APK/AAB are installable.
# Uses the provided keystore secrets, else generates a throwaway one (installable, NOT for Play Store).
# Env in: KEYSTORE_B64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD
# Exports to $GITHUB_ENV: ANDROID_KEYSTORE_PATH, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD
set -euo pipefail
JKS="${RUNNER_TEMP}/release.jks"
if [ -n "${KEYSTORE_B64:-}" ]; then
  printf '%s' "$KEYSTORE_B64" | base64 -d > "$JKS"
  STORE_PASS="${KEYSTORE_PASSWORD:-}"; ALIAS="${KEY_ALIAS:-}"; KPASS="${KEY_PASSWORD:-$STORE_PASS}"
  echo "Using provided release keystore."
else
  STORE_PASS="$(openssl rand -hex 12)"; ALIAS="koakademy"; KPASS="$STORE_PASS"
  keytool -genkeypair -keystore "$JKS" -storetype PKCS12 -alias "$ALIAS" -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$STORE_PASS" -keypass "$KPASS" -dname "CN=KoAkademy CI, O=KoAkademy" >/dev/null
  echo "::warning::No ANDROID_KEYSTORE_* secrets set: signed with a throwaway key so the APK installs. Add keystore secrets for stable updates and Play Store."
fi
{
  echo "ANDROID_KEYSTORE_PATH=$JKS"
  echo "ANDROID_KEYSTORE_PASSWORD=$STORE_PASS"
  echo "ANDROID_KEY_ALIAS=$ALIAS"
  echo "ANDROID_KEY_PASSWORD=$KPASS"
} >> "$GITHUB_ENV"