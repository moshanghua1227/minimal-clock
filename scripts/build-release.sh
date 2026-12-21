#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
: "${ANDROID_SDK_ROOT:?Android SDK root required}"
: "${SIGNING_KEYSTORE:?Keystore path required}"
: "${SIGNING_ALIAS:?Key alias required}"
: "${SIGNING_PASSWORD:?Keystore and key password required}"
export SIGNING_PASSWORD
bt="${BUILD_TOOLS_DIR:-$ANDROID_SDK_ROOT/build-tools/35.0.0}"
jar="$ANDROID_SDK_ROOT/platforms/android-36/android.jar"
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
mkdir -p "$work/classes" "$work/dex" build
java -m jdk.compiler/com.sun.tools.javac.Main -source 8 -target 8 -bootclasspath "$bt/core-lambda-stubs.jar:$jar" -d "$work/classes" app/src/main/java/org/minimalclock/app/*.java
"$bt/d8" --min-api 26 --lib "$jar" --output "$work/dex" "$work/classes/org/minimalclock/app/"*.class
"$bt/aapt2" compile --dir app/src/main/res -o "$work/res.zip"
"$bt/aapt2" link -o "$work/base.apk" -I "$jar" --manifest app/src/main/AndroidManifest.xml -A app/src/main/assets "$work/res.zip"
zip -qj "$work/base.apk" "$work/dex/classes.dex"
"$bt/zipalign" -f 4 "$work/base.apk" "$work/aligned.apk"
"$bt/apksigner" sign --ks "$SIGNING_KEYSTORE" --ks-key-alias "$SIGNING_ALIAS" --ks-pass env:SIGNING_PASSWORD --key-pass env:SIGNING_PASSWORD --out build/MinimalClock-v1.0.1.apk "$work/aligned.apk"
"$bt/apksigner" verify --verbose --print-certs build/MinimalClock-v1.0.1.apk
