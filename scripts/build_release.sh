#!/usr/bin/env bash
# Build a signed, installable release APK: dist/Responder-Commander.apk
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT/android"

if [ -z "${JAVA_HOME:-}" ]; then
    for candidate in /usr/lib/jvm/java-21-openjdk-* /usr/lib/jvm/java-17-openjdk-*; do
        [ -d "$candidate" ] && JAVA_HOME="$candidate" && break
    done
fi
[ -n "${JAVA_HOME:-}" ] && export JAVA_HOME

if [ -z "${ANDROID_HOME:-}" ]; then
    [ -f local.properties ] && ANDROID_HOME="$(sed -n 's/^sdk.dir=//p' local.properties | head -1)"
    [ -n "${ANDROID_HOME:-}" ] || ANDROID_HOME=/opt/android-sdk
fi
export ANDROID_HOME

AAPT2="$ANDROID_HOME/build-tools/34.0.0/aapt2"
GRADLE_ARGS=(:app:assembleRelease --no-daemon --console=plain)
[ -x "$AAPT2" ] && GRADLE_ARGS+=("-Pandroid.aapt2FromMavenOverride=$AAPT2")

./gradlew "${GRADLE_ARGS[@]}"

mkdir -p "$ROOT/dist"
cp app/build/outputs/apk/release/app-release.apk "$ROOT/dist/Responder-Commander.apk"
sha256sum "$ROOT/dist/Responder-Commander.apk"
