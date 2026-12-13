#!/usr/bin/env bash
# Retry Gradle plugin resolution before running any verification tasks.
set -euo pipefail
for delay in 5 15 30; do
  if ./gradlew help --console=plain; then
    exit 0
  fi
  # Persist the same repository order for subsequent Gradle steps on this runner.
  if [[ -n "${GITHUB_ENV:-}" && "${POWERS_CENTRAL_MIRROR:-}" != true ]]; then
    export POWERS_CENTRAL_MIRROR=true
    echo POWERS_CENTRAL_MIRROR=true >> "$GITHUB_ENV"
  fi
  sleep "$delay"
done
# Discard cached repository misses on the final retry after a transient outage.
exec ./gradlew help --console=plain --refresh-dependencies
