#!/usr/bin/env bash
set -euo pipefail
repo_dir="$(cd "$(dirname "$0")/.." && pwd)"
sdk_dir="${ANDROID_HOME:-$HOME/runtime/android/sdk}"
build_tools="$sdk_dir/build-tools/35.0.0"
android_jar="$sdk_dir/platforms/android-35/android.jar"
keystore="${FC_AUTO_KEYSTORE:-${WORKSPACE_ROOT:-$HOME}/workspace-context/private/fc-auto-debug.keystore}"
out="$repo_dir/build"
rm -rf "$out"
mkdir -p "$out/gen" "$out/classes" "$out/dex"
"$build_tools/aapt" package -f -m -M "$repo_dir/app/src/main/AndroidManifest.xml" -S "$repo_dir/app/src/main/res" -I "$android_jar" -J "$out/gen" -F "$out/unsigned.apk"
find "$repo_dir/app/src/main/java" "$out/gen" -name '*.java' -print > "$out/sources.txt"
javac --release 8 -classpath "$android_jar" -d "$out/classes" @"$out/sources.txt"
"$build_tools/d8" --min-api 26 --lib "$android_jar" --output "$out/dex" $(find "$out/classes" -name '*.class' -print)
(cd "$out/dex" && zip -q "$out/unsigned.apk" classes.dex)
"$build_tools/zipalign" -f 4 "$out/unsigned.apk" "$out/aligned.apk"
if [ ! -f "$keystore" ]; then
  (umask 077; mkdir -p "$(dirname "$keystore")"; keytool -genkeypair -keystore "$keystore" -storepass android -keypass android -alias fc-auto-debug -keyalg RSA -keysize 2048 -validity 10000 -dname 'CN=FC Auto Experimental' >/dev/null 2>&1)
fi
"$build_tools/apksigner" sign --ks "$keystore" --ks-key-alias fc-auto-debug --ks-pass pass:android --key-pass pass:android --out "$out/fc-auto-experimental.apk" "$out/aligned.apk"
"$build_tools/apksigner" verify "$out/fc-auto-experimental.apk"
echo "Built $out/fc-auto-experimental.apk"
