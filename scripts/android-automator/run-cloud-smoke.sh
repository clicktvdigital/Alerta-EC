#!/usr/bin/env bash
# Lightweight cloud smoke test: use tools already present in the Android SDK/emulator.
# No Node, Appium, Maestro, browser driver, or extra emulator-side package is installed.
set -euo pipefail

OUT="build/android-automator"
PACKAGE="com.clicktvdigital.alertaec.debug"
mkdir -p "$OUT"

fail() {
  echo "FAIL: $*" | tee -a "$OUT/smoke-summary.txt" >&2
  exit 1
}

echo "===== DEVICE PREFLIGHT ====="
adb wait-for-device
for attempt in $(seq 1 90); do
  state="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  [[ "$state" == "1" ]] && break
  sleep 2
done
[[ "$(adb shell getprop sys.boot_completed | tr -d '\r')" == "1" ]] || fail "Android emulator did not finish booting."

adb shell getprop ro.product.model | tee "$OUT/device-model.txt"
adb shell getprop ro.build.version.release | tee "$OUT/device-android.txt"
adb shell getprop ro.product.cpu.abi | tee "$OUT/device-abi.txt"
adb shell wm size | tee "$OUT/device-resolution.txt"
adb shell wm density | tee "$OUT/device-density.txt"

APK="$(find app/build/outputs/apk/basic/debug -maxdepth 1 -type f -name '*universal*debug*.apk' -print -quit)"
if [[ -z "$APK" ]]; then
  APK="$(find app/build/outputs/apk/basic/debug -maxdepth 1 -type f -name '*debug.apk' -print -quit)"
fi
[[ -n "$APK" && -s "$APK" ]] || fail "No se encontró un APK Basic Debug instalable."
echo "APK seleccionado: $APK" | tee "$OUT/apk-selected.txt"

echo "===== INSTALL DEBUG APK IN TEMPORARY CLOUD EMULATOR ====="
adb install -r "$APK" | tee "$OUT/install.txt"
adb shell dumpsys package "$PACKAGE" | grep -E 'versionName=|versionCode=' | tee "$OUT/installed-version.txt" || fail "El paquete Debug no quedó instalado."

echo "===== LAUNCH APP ====="
adb shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 2>&1 | tee "$OUT/launch.txt"
sleep 8
adb shell pidof "$PACKAGE" | tee "$OUT/process-id.txt" || fail "ALERTA EC no mantiene un proceso activo después del arranque."

echo "===== NATIVE UIAUTOMATOR CAPTURE ====="
timeout 60 adb shell uiautomator dump /sdcard/alertaec-window.xml 2>&1 | tee "$OUT/uiautomator-dump.txt" || fail "UIAutomator no pudo capturar la jerarquía."
adb pull /sdcard/alertaec-window.xml "$OUT/window.xml" >/dev/null
[[ -s "$OUT/window.xml" ]] || fail "La jerarquía UIAutomator está vacía."
grep -q "$PACKAGE" "$OUT/window.xml" || fail "La ventana capturada no pertenece a ALERTA EC."
adb shell screencap -p /sdcard/alertaec-screen.png
adb pull /sdcard/alertaec-screen.png "$OUT/screen.png" >/dev/null
[[ -s "$OUT/screen.png" ]] || fail "No se pudo guardar la captura de pantalla."

echo "===== MEMORY AND LOGS ====="
adb shell dumpsys meminfo "$PACKAGE" | head -45 > "$OUT/memory.txt"
adb logcat -d -t 3000 > "$OUT/logcat.txt"
adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' > "$OUT/resumed-activity.txt" || true

cat > "$OUT/smoke-summary.txt" <<EOF
ANDROID AUTOMATOR CLOUD SMOKE: PASS
Package: $PACKAGE
APK: $APK
Checks: emulator boot, install, launch, process alive, native UIAutomator hierarchy, screenshot, memory and logcat captured.
Scope: temporary GitHub-hosted emulator only. This does not validate physical Samsung, Android TV or ARMv7 TV Box.
EOF
cat "$OUT/smoke-summary.txt"
