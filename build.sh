#!/bin/bash
set -eu
cd "$(dirname "$0")"
sdk="$ANDROID_HOME/platforms/android-35/android.jar"
export PATH="$ANDROID_HOME/build-tools/35.0.0:$PATH"
find assets res -name '*.png.b64' -print0 2>/dev/null | while IFS= read -r -d '' f; do base64 -d "$f" > "${f%.b64}"; rm "$f"; done
mkdir -p build/classes
javac -source 8 -target 8 -cp "$sdk" -d build/classes src/*.java
d8 --min-api 26 --lib "$sdk" --output build build/classes/com/deathhound/garage/*.class
aapt package -f -M AndroidManifest.xml -S res -A assets -I "$sdk" -F build/raw.apk
(cd build && aapt add raw.apk classes.dex)
zipalign -f 4 build/raw.apk build/aligned.apk
apksigner sign --ks "$KEYSTORE" --ks-pass "pass:${KS_PASS:-}" --ks-key-alias "${KS_ALIAS:-dhi-garage}" --key-pass "pass:${KS_KEY_PASS:-${KS_PASS:-}}" --out DHI-Garage-v0.8.apk build/aligned.apk
apksigner verify DHI-Garage-v0.8.apk
