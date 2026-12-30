#!/usr/bin/env bash
set -euo pipefail
cd "$(dirname "$0")/.."
mkdir -p out
(cd engine; blood check; blood test; blood lint; blood build engine --emit cdylib --target linux-x64 --offline -o ../out/libsyght.so --emit-header ../out/syght.h)
node web-build.mjs
node tests/mirror.cjs
cp "$ANDROID_NDK_HOME/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/include/jni.h" out/
clang -shared -fPIC -O2 -Wl,-z,defs -Wl,-rpath,'$ORIGIN' -Iout native/bridge.c -Lout -lsyght -o out/libmirror.so
java -m jdk.compiler/com.sun.tools.javac.Main -d out src/app/syght/mirror/Blood.java tests/BridgeTest.java
java -Djava.library.path=out -cp out app.syght.mirror.BridgeTest > out/positions.txt
node tests/parity.cjs
