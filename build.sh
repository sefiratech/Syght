#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")"
tools=${BUILD_TOOLS:-${ANDROID_HOME:?Set ANDROID_HOME}/build-tools/36.0.0}
android=${ANDROID_JAR:-${ANDROID_HOME:?Set ANDROID_HOME}/platforms/android-36/android.jar}
: "${SYGHT_KEYSTORE:?Supply the keystore path}" "${SYGHT_PASSWORD:?Supply the keystore password}"
temp=$(mktemp -d)
trap 'rm -rf "$temp"' EXIT
mkdir -p "$temp/classes" "$temp/dex" out
ndk="${ANDROID_NDK_HOME:?Set ANDROID_NDK_HOME}/toolchains/llvm/prebuilt/linux-x86_64"
cc="$ndk/bin/aarch64-linux-android30-clang"
(
    cd engine
    blood check
    blood test
    BLOOD_CC="$cc" blood build engine --target aarch64-unknown-linux-android30 --emit cdylib --offline --emit-header "$temp/syght.h" -o "$temp/libsyght.so"
)
"$cc" -shared -O2 -fPIC -Wl,-z,max-page-size=16384 -Wl,-z,defs -Wl,-soname,libmirror.so -I"$temp" native/bridge.c -L"$temp" -lsyght -o "$temp/libmirror.so"
"$tools/aapt2" compile --dir res -o "$temp/resources.zip"
"$tools/aapt2" link -o "$temp/app.apk" --manifest AndroidManifest.xml -I "$android" -A assets "$temp/resources.zip"
java -m jdk.compiler/com.sun.tools.javac.Main -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath "$android" -d "$temp/classes" src/app/syght/mirror/*.java
"$tools/d8" --release --min-api 30 --lib "$android" --output "$temp/dex" "$temp"/classes/app/syght/mirror/*.class
python3 - "$temp" <<'PY'
from pathlib import Path
import sys, zipfile
tmp=Path(sys.argv[1])
with zipfile.ZipFile(tmp/'app.apk','a') as z:
    for lib in ('libsyght.so','libmirror.so'):
        z.write(tmp/lib,'lib/arm64-v8a/'+lib,compress_type=zipfile.ZIP_STORED)
    z.write(tmp/'dex/classes.dex','classes.dex',compress_type=zipfile.ZIP_DEFLATED)
PY
"$tools/zipalign" -P 16 -f 4 "$temp/app.apk" "$temp/aligned.apk"
"$tools/apksigner" sign --ks "$SYGHT_KEYSTORE" --ks-key-alias syght --ks-pass env:SYGHT_PASSWORD --v4-signing-enabled false --out out/Syght-Blood-1.1.0.apk "$temp/aligned.apk"
"$tools/zipalign" -c -P 16 4 out/Syght-Blood-1.1.0.apk
"$tools/apksigner" verify --verbose --print-certs out/Syght-Blood-1.1.0.apk
"$tools/aapt2" dump badging out/Syght-Blood-1.1.0.apk | head -25
