#!/usr/bin/env bash
set -uo pipefail

# Runs ./gradlew with automatic retries for transient Maven/network failures
# (such as HTTP 429 Too Many Requests from Maven Central on shared CI runners).
# Real compilation or unit-test failures exit immediately without retrying.

MAX_ATTEMPTS="${GRADLE_RETRY_ATTEMPTS:-3}"
SLEEP_SECONDS="${GRADLE_RETRY_DELAY:-15}"

chmod +x ./gradlew

attempt=1
while [ "$attempt" -le "$MAX_ATTEMPTS" ]; do
  log_file="$(mktemp)"
  set +e
  ./gradlew "$@" 2>&1 | tee "$log_file"
  status="${PIPESTATUS[0]}"
  set -e

  if [ "$status" -eq 0 ]; then
    rm -f "$log_file"
    exit 0
  fi

  if [ "$attempt" -lt "$MAX_ATTEMPTS" ] && grep -Eiq \
    'status code (429|502|503|504)|Too Many Requests|Connection reset|Read timed out|Could not (HEAD|GET) .https?://|Temporary failure in name resolution' \
    "$log_file"; then
    echo "::warning::Gradle failed due to a transient network/repository error (attempt ${attempt}/${MAX_ATTEMPTS}); retrying in ${SLEEP_SECONDS}s..."
    rm -f "$log_file"
    sleep "$SLEEP_SECONDS"
    SLEEP_SECONDS=$((SLEEP_SECONDS * 2))
    attempt=$((attempt + 1))
    continue
  fi

  rm -f "$log_file"
  exit "$status"
done

exit 1
