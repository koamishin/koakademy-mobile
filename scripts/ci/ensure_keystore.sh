#!/usr/bin/env bash
# Ensures a persistent Android signing keystore exists so release APK/AAB updates work in place.
# Uses the provided keystore secrets; only falls back to a throwaway key if REQUIRE_RELEASE_KEYSTORE != true.
# Env in: KEYSTORE_B64, KEYSTORE_PASSWORD, KEY_ALIAS, KEY_PASSWORD, REQUIRE_RELEASE_KEYSTORE (optional)
# Exports to $GITHUB_ENV: ANDROID_KEYSTORE_PATH, ANDROID_KEYSTORE_PASSWORD, ANDROID_KEY_ALIAS, ANDROID_KEY_PASSWORD
set -euo pipefail

JKS="${RUNNER_TEMP}/release.jks"
if [ -n "${KEYSTORE_B64:-}" ]; then
  printf '%s' "$KEYSTORE_B64" | tr -cd 'A-Za-z0-9+/=' | base64 -d > "$JKS"
  STORE_PASS="$(printf '%s' "${KEYSTORE_PASSWORD:-}" | sed '1s/^\xef\xbb\xbf//' | tr -d '\r\n')"
  ALIAS="$(printf '%s' "${KEY_ALIAS:-koakademy}" | sed '1s/^\xef\xbb\xbf//' | tr -d '\r\n')"
  KPASS="$(printf '%s' "${KEY_PASSWORD:-$STORE_PASS}" | sed '1s/^\xef\xbb\xbf//' | tr -d '\r\n')"
  if [ -z "$STORE_PASS" ]; then
    echo "::error::ANDROID_KEYSTORE_BASE64 is set but ANDROID_KEYSTORE_PASSWORD is empty." >&2
    exit 1
  fi
  echo "Using persistent release keystore (alias: $ALIAS)."
else
  if [ "${REQUIRE_RELEASE_KEYSTORE:-false}" = "true" ]; then
    echo "::error::Missing ANDROID_KEYSTORE_BASE64 secret. Without a persistent keystore, Android rejects in-place APK updates as a conflicting package. Run scripts/ci/bootstrap_keystore.sh <owner/repo> to provision one." >&2
    exit 1
  fi
  STORE_PASS="$(openssl rand -hex 12)"
  ALIAS="koakademy"
  KPASS="$STORE_PASS"
  keytool -genkeypair -keystore "$JKS" -storetype PKCS12 -alias "$ALIAS" -keyalg RSA -keysize 2048 \
    -validity 10000 -storepass "$STORE_PASS" -keypass "$KPASS" -dname "CN=KoAkademy CI, O=KoAkademy" >/dev/null
  echo "::warning::No ANDROID_KEYSTORE_* secrets set: signed with a throwaway key. Android will REJECT in-place updates between releases until you set ANDROID_KEYSTORE_BASE64/PASSWORD/ALIAS/KEY_PASSWORD (see scripts/ci/bootstrap_keystore.sh)."
fi

# Print the certificate SHA-256 fingerprint for assetlinks.json (Passkeys/App Links) and update verification.
SHA256="$(keytool -list -v -keystore "$JKS" -storepass "$STORE_PASS" -alias "$ALIAS" 2>/dev/null \
  | awk '/SHA256:/ {print $2; exit}' || true)"
if [ -n "$SHA256" ]; then
  echo "Signing certificate SHA-256: $SHA256"
  echo "ANDROID_SIGNING_SHA256=$SHA256" >> "$GITHUB_ENV"
fi

{
  echo "ANDROID_KEYSTORE_PATH=$JKS"
  echo "ANDROID_KEYSTORE_PASSWORD=$STORE_PASS"
  echo "ANDROID_KEY_ALIAS=$ALIAS"
  echo "ANDROID_KEY_PASSWORD=$KPASS"
} >> "$GITHUB_ENV"
