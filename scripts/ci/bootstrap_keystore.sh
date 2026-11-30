#!/usr/bin/env bash
# One-time setup: generates a persistent PKCS12 Android release keystore and uploads the four
# GitHub Actions secrets so every release APK/AAB can update previous installs in place.
#
# Usage:
#   bash scripts/ci/bootstrap_keystore.sh owner/repo [alias] [dname]
set -euo pipefail

REPO="${1:-}"
ALIAS="${2:-koakademy}"
DNAME="${3:-CN=KoAkademy Release, O=KoAkademy}"

if [ -z "$REPO" ]; then
  echo "Usage: $0 <owner/repo> [key-alias] [dname]" >&2
  exit 1
fi

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT
JKS="$TMP_DIR/release.jks"
PASS="$(openssl rand -hex 20)"

keytool -genkeypair -keystore "$JKS" -storetype PKCS12 -alias "$ALIAS" \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storepass "$PASS" -keypass "$PASS" -dname "$DNAME" >/dev/null

B64="$(base64 < "$JKS" | tr -d '\r\n')"
SHA256="$(keytool -list -v -keystore "$JKS" -storepass "$PASS" -alias "$ALIAS" | awk '/SHA256:/ {print $2; exit}')"

printf '%s' "$B64" | gh secret set ANDROID_KEYSTORE_BASE64 --repo "$REPO"
printf '%s' "$PASS" | gh secret set ANDROID_KEYSTORE_PASSWORD --repo "$REPO"
printf '%s' "$ALIAS" | gh secret set ANDROID_KEY_ALIAS --repo "$REPO"
printf '%s' "$PASS" | gh secret set ANDROID_KEY_PASSWORD --repo "$REPO"

echo "Uploaded persistent Android signing secrets to $REPO (alias=$ALIAS)."
echo "Signing certificate SHA-256 (for assetlinks.json / Passkeys): $SHA256"
