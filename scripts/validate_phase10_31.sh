#!/bin/sh
set -eu

echo "== Alerta EC Fase 10.31: validación estática =="
test "$(git rev-parse --show-toplevel)" = "$(pwd)"
rg -n 'applicationId = "com\.clicktvdigital\.alertaec"|versionCode = 135|versionName = "0\.1\.33"' app/build.gradle.kts
rg -n 'android:icon="@mipmap/ic_launcher"|android:roundIcon="@mipmap/ic_launcher_round"' app/src/main/AndroidManifest.xml
test -f app/src/res_fork/mipmap-anydpi-v26/ic_launcher.xml
test -f app/src/res_fork/mipmap-anydpi-v26/ic_launcher_round.xml
test -f app/src/main/kotlin/org/breezyweather/ui/map/InamhiWmsTiles.kt
test -f app/src/test/kotlin/org/breezyweather/ui/map/InamhiWmsTilesTest.kt
git diff --check
echo "OK: package, versión, manifest, iconos fuente, WMS y whitespace"

if [ -z "${ANDROID_HOME:-}" ] && [ ! -f local.properties ]; then
    echo "PENDIENTE: Android SDK no configurado (ANDROID_HOME/local.properties)"
    exit 2
fi

./gradlew :app:testBasicDebugUnitTest --no-daemon
