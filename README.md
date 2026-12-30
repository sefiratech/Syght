# Syght 1.1.0

[Open Syght](https://syght.knoah-meserve.chatgpt.site/) · [YouTube demo](https://youtube.com/shorts/xqaoBrf5ya4) · [TikTok demo](https://www.tiktok.com/@dysonsphereinitiative/video/7724865720596598029) · [Blood engine](engine/)

Syght turns a screen into a black scrying mirror. It displays eight symbols around a black center. It never draws imagery in the center during a session. There is no camera, microphone, account, tracking, remote interpretation or image generator in the app.

## Try the mirror

Open reference/index.html in a modern browser with WebAssembly. No build or server is needed. Android users with an ARM64 device running Android 11 or later can use the separate preview APK. Each version keeps its settings locally. Browser storage may vary by file location.

Choose Celestial, Elements or Seals. Tap one of the eight symbols to replace it or draw a sigil. The latest custom arrangement occupies a single slot. Reset clears it. Choose a color, set a comfortable brightness, and adjust the spacing and size. Brightness affects the symbols only.

Begin ritual clears the sky and controls. Rest your gaze in the middle and blink normally. Stop if uncomfortable. Tap to end, use Back in Android, or press Escape in the browser. A timed session lasts 5, 10 or 20 minutes. The infinity option runs until you end it. The ring and 14-second pulse are optional.

## Architecture

* engine/*.blood implements the mirror geometry, symbol presets, stroke projection, bounds, hit testing, pulse, session events and timing. Blood 0.0.26 is pinned in engine/package.blood.
* Android uses the native ARM64 Blood shared library. native/bridge.c and Blood.java pass scalar values across JNI. MirrorActivity.java handles platform lifecycle, Canvas and widgets, bitmap masks, touch input and private preferences.
* The web build embeds a freestanding WebAssembly build of that same engine. reference/template.html contains the SVG artwork, DOM controls, sky rendering and local storage. The two renderers retain their original margins, line styles and drawing-pad radii.
* The preview uses app.syght.mirror.blood so the previous app and its data remain intact. It starts with fresh preferences. Drawings are not copied between installations. The web and Android builds never sync.

## Building

Use Linux x86-64 with Blood 0.0.26 on PATH. Blood runtime notices are under assets/blood. The web build needs Node.js 22 or later, Clang 19, and wasm-ld 19. Run from this directory.

    node web-build.mjs

Android needs JDK 21, Android SDK platform 36, build tools 36.0.0, and Android NDK r28c. Set ANDROID_HOME to the SDK root and ANDROID_NDK_HOME to the NDK root. You can also set ANDROID_JAR and BUILD_TOOLS individually. Use your own keystore with alias syght. The preview signing key is never in the source archive. Keep your key safe for subsequent updates. A copy signed with a different key needs a different package ID to coexist with this preview.

    export SYGHT_KEYSTORE="$HOME/.syght/android.p12"
    mkdir -p "$HOME/.syght"
    read -rsp 'Keystore password ' SYGHT_PASSWORD
    export SYGHT_PASSWORD
    if [ ! -f "$SYGHT_KEYSTORE" ]; then
        keytool -genkeypair -keystore "$SYGHT_KEYSTORE" -storetype PKCS12 -alias syght -keyalg RSA -keysize 3072 -validity 9125 -dname "CN=Syght" -storepass:env SYGHT_PASSWORD
    fi
    bash build.sh
    unset SYGHT_PASSWORD

The signed package is out/Syght-Blood-1.1.0.apk. To regenerate the included masks optionally install @resvg/resvg-js 2.6.2 and run node reference/icons.cjs.

## Checking changes

Install jsdom 24.1.3 for the browser simulation and set ANDROID_NDK_HOME as above. Run bash tests/check.sh. The tests exercise Blood directly, simulate the browser controls with a fake clock, then run the JNI bridge on a Linux JVM and compare 2,880 native symbol positions against WebAssembly. The host check does not substitute for testing an Android device.

Check the phone separately. Start offline, swap a symbol, draw one, rotate during a session, and test timed completion, tap, Back and relaunch. Confirm that the center remains empty, saved drawings persist, and no permission prompt appears.

## Dyson Sphere Initiative

[Vesper](https://github.com/sefiratech/Vesper) is a 3D ritual sandbox with a pack editor, optional guidance and experimental WebXR support.

Follow development on [YouTube](https://www.youtube.com/@DysonSphereInitiative) or [TikTok](https://www.tiktok.com/@dysonsphereinitiative).
