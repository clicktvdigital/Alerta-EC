#!/usr/bin/env bash
# Smoke test ligero con ADB y UIAutomator nativo del emulador de GitHub Actions.
# No instala Appium, Maestro, Node ni drivers externos.
set -euo pipefail

OUT="build/android-automator"
PACKAGE="com.clicktvdigital.alertaec"
mkdir -p "$OUT"

fail() {
  echo "FAIL: $*" | tee -a "$OUT/smoke-summary.txt" >&2
  exit 1
}

echo "===== DEVICE PREFLIGHT ====="
adb wait-for-device
booted=0
for attempt in $(seq 1 90); do
  state="$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r' || true)"
  if [[ "$state" == "1" ]]; then booted=1; break; fi
  sleep 2
done
[[ "$booted" == "1" ]] || fail "Android emulator did not finish booting."

adb shell getprop ro.product.model | tee "$OUT/device-model.txt"
adb shell getprop ro.build.version.release | tee "$OUT/device-android.txt"
adb shell getprop ro.product.cpu.abi | tee "$OUT/device-abi.txt"
adb shell wm size | tee "$OUT/device-resolution.txt"
adb shell wm density | tee "$OUT/device-density.txt"

APK="$(find app/build/outputs/apk/basic/release -maxdepth 1 -type f -name '*universal*release*.apk' -print -quit)"
if [[ -z "$APK" ]]; then
  APK="$(find app/build/outputs/apk/basic/release -maxdepth 1 -type f -name '*release.apk' -print -quit)"
fi
[[ -n "$APK" && -s "$APK" ]] || fail "No se encontró el APK Basic Release firmado de producción."
echo "APK seleccionado: $APK" | tee "$OUT/apk-selected.txt"

echo "===== INSTALL SIGNED PRODUCTION APK IN TEMPORARY CLOUD EMULATOR ====="
adb install -r "$APK" | tee "$OUT/install.txt"
adb shell dumpsys package "$PACKAGE" | grep -E 'versionName=|versionCode=' | tee "$OUT/installed-version.txt" || fail "El paquete Debug no quedó instalado."

echo "===== LAUNCH APP ====="
adb shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 2>&1 | tee "$OUT/launch.txt"
sleep 8
adb shell pidof "$PACKAGE" | tee "$OUT/process-id.txt" || fail "ALERTA EC no mantiene un proceso activo después del arranque."

echo "===== SCREENSHOT ====="
adb shell screencap -p /sdcard/alertaec-screen.png
adb pull /sdcard/alertaec-screen.png "$OUT/screen.png" >/dev/null
[[ -s "$OUT/screen.png" ]] || fail "No se pudo guardar la captura de pantalla."

echo "===== NATIVE UIAUTOMATOR CAPTURE (3 CONTROLLED ATTEMPTS) ====="
uiautomator_status="PASS"
dump_ok=0
for attempt in 1 2 3; do
  echo "Intento UIAutomator $attempt/3"
  if timeout 25 adb shell uiautomator dump --compressed /sdcard/alertaec-window.xml > "$OUT/uiautomator-dump-$attempt.txt" 2>&1; then
    if adb pull /sdcard/alertaec-window.xml "$OUT/window.xml" >/dev/null 2>&1 && [[ -s "$OUT/window.xml" ]]; then
      dump_ok=1
      break
    fi
  fi
  sleep 2
done

if [[ "$dump_ok" == "1" ]]; then
  if ! grep -q "$PACKAGE" "$OUT/window.xml"; then
    echo "WARN: la jerarquía se obtuvo, pero no contiene el package esperado." | tee "$OUT/uiautomator-status.txt"
    uiautomator_status="WARN_PACKAGE_NOT_FOUND"
  else
    echo "PASS: jerarquía nativa capturada." | tee "$OUT/uiautomator-status.txt"
  fi
else
  uiautomator_status="BLOCKED"
  echo "BLOCKED: UIAutomator no respondió tras tres intentos; se conserva screenshot y diagnóstico alternativo." | tee "$OUT/uiautomator-status.txt"
  adb shell dumpsys window windows > "$OUT/window-fallback.txt" 2>&1 || true
  adb shell dumpsys activity activities > "$OUT/activity-fallback.txt" 2>&1 || true
  if ! grep -Fq "$PACKAGE" "$OUT/activity-fallback.txt"; then
    fail "UIAutomator no respondió y ALERTA EC no aparece como actividad activa."
  fi
fi

echo "===== MEMORY AND LOGS ====="
adb shell dumpsys meminfo "$PACKAGE" | head -45 > "$OUT/memory.txt"
adb logcat -d -t 3000 > "$OUT/logcat.txt"
adb shell dumpsys activity activities | grep -E 'mResumedActivity|topResumedActivity' > "$OUT/resumed-activity.txt" || true

if [[ "$uiautomator_status" == "PASS" ]]; then
  result="PASS"
else
  result="PASS_WITH_WARN"
fi
cat > "$OUT/smoke-summary.txt" <<EOF
ANDROID AUTOMATOR CLOUD SMOKE: $result
Package: $PACKAGE
APK: $APK
Checks: emulator boot, install, launch, process alive, screenshot, memory and logcat captured.
Native UIAutomator: $uiautomator_status
Scope: temporary GitHub-hosted emulator only. This does not validate physical Samsung, Android TV or ARMv7 TV Box.
EOF
cat "$OUT/smoke-summary.txt"
