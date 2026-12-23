#!/usr/bin/env bash
# Build a separate QA-only Fabric JAR against the replay classpath.
set -euo pipefail
cd "$(dirname "$0")"
classpath=$(cat "${1:?pass an absolute path to the exported gamecp file}")
out=${2:?pass an absolute output JAR path}
classes=$(mktemp -d)
trap 'rm -rf "$classes"' EXIT
javac --release 25 -proc:none -cp "$classpath" -d "$classes" CaptureMixin.java ChatMixin.java ReplayRecorder.java
jar cf "$out" -C "$classes" . fabric.mod.json powers-capture.mixins.json
