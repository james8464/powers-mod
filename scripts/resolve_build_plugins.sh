#!/usr/bin/env bash
# Retry Gradle plugin resolution before running any verification tasks.
set -euo pipefail
for delay in 5 15 30; do
  if ./gradlew help --console=plain; then
    exit 0
  fi
  sleep "$delay"
done
# Discard cached repository misses on the final retry after a transient outage.
exec ./gradlew help --console=plain --refresh-dependencies
