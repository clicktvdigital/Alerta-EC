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

# Recover ADB after a transient emulator transport disconnect.
ensure_adb() {
  for attempt in 1 2 3; do
    echo "ADB recovery attempt $attempt/3"
    adb reconnect device >/dev/null 2>&1 || true
    if timeout 25 adb wait-for-device >/dev/null 2>&1 &&
       timeout 15 adb shell getprop sys.boot_completed 2>/dev/null | tr -d "\r" | grep -q "^1$"; then
      return 0
    fi
    adb kill-server >/dev/null 2>&1 || true
    sleep 2
    adb start-server >/dev/null 2>&1 || true
    sleep 3
  done
  return 1
}

echo "===== LAUNCH APP ====="
# Monkey may report an ANR from the emulator image itself while Android is under
# CPU pressure. Capture its output, then independently verify the app process.
if ! timeout 90 adb shell monkey -p "$PACKAGE" -c android.intent.category.LAUNCHER 1 > "$OUT/launch.txt" 2>&1; then
  echo "WARN: launcher command returned non-zero; checking app process and crash evidence."
fi
process_id=""
for attempt in $(seq 1 60); do
  if ensure_adb; then
    process_id="$(timeout 12 adb shell pidof "$PACKAGE" 2>/dev/null | tr -d "\r" | tr -s ' ' || true)"
    if [[ -n "$process_id" ]]; then
      printf '%s\n' "$process_id" | tee "$OUT/process-id.txt"
      break
    fi
  fi
  sleep 2
done
# ALERTA EC plays a first-run intro (video can last up to 30 s, plus logo holds).
# Do not capture the intro and call it a Home/UI validation.
echo "===== WAIT FOR FIRST-RUN INTRO TO FINISH ====="
sleep 36

if [[ -z "$process_id" ]]; then
  echo "===== APP START FAILURE DIAGNOSTICS ====="
  timeout 20 adb logcat -d -t 6000 > "$OUT/logcat-start-failure.txt" 2>&1 || true
  timeout 20 adb shell dumpsys activity activities > "$OUT/activity-start-failure.txt" 2>&1 || true
  timeout 20 adb shell dumpsys package "$PACKAGE" > "$OUT/package-start-failure.txt" 2>&1 || true
  grep -E -i "FATAL EXCEPTION|Process: $PACKAGE|$PACKAGE.*(crash|killed)|ANR in $PACKAGE" "$OUT/logcat-start-failure.txt" > "$OUT/app-crash-extract.txt" || true
  fail "No se confirmó el proceso de ALERTA EC tras 120 segundos. Revisar logcat-start-failure.txt y app-crash-extract.txt; no atribuir automáticamente el fallo a la app si el emulador reporta ANR global."
fi

echo "===== SCREENSHOT (BEST-EFFORT DIAGNOSTIC) ====="
screenshot_status="PASS"
if ensure_adb && timeout 35 adb exec-out screencap -p > "$OUT/screen.png" 2>"$OUT/screenshot-error.txt" && [[ -s "$OUT/screen.png" ]]; then
  echo "PASS: post-intro screenshot saved."
else
  screenshot_status="FAIL"
  cat "$OUT/screenshot-error.txt" 2>/dev/null || true
  fail "No se pudo capturar la pantalla posterior al arranque; no se acepta un smoke sin evidencia visual."
fi

echo "===== NATIVE UIAUTOMATOR CAPTURE (3 CONTROLLED ATTEMPTS) ====="
uiautomator_status="PASS"
dump_ok=0
for attempt in 1 2 3; do
  echo "Intento UIAutomator $attempt/3"
  if ensure_adb && timeout 25 adb shell uiautomator dump --compressed /sdcard/alertaec-window.xml > "$OUT/uiautomator-dump-$attempt.txt" 2>&1; then
    if timeout 20 adb pull /sdcard/alertaec-window.xml "$OUT/window.xml" >/dev/null 2>&1 && [[ -s "$OUT/window.xml" ]]; then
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
  if ensure_adb; then
    adb shell dumpsys window windows > "$OUT/window-fallback.txt" 2>&1 || true
    adb shell dumpsys activity activities > "$OUT/activity-fallback.txt" 2>&1 || true
    if ! grep -Fq "$PACKAGE" "$OUT/activity-fallback.txt"; then
      fail "UIAutomator no respondió y ALERTA EC no aparece como actividad activa."
    fi
  elif [[ "$screenshot_status" == "WARN_ADB_TRANSPORT" ]]; then
    fail "ADB perdió el transporte del emulador después de instalar y abrir ALERTA EC; se agotaron los intentos de reconexión."
  fi
fi

echo "===== MEMORY AND LOGS ====="
if ensure_adb; then
  adb shell dumpsys meminfo "$PACKAGE" 2>&1 | head -45 > "$OUT/memory.txt" || true
  adb logcat -d -t 3000 > "$OUT/logcat.txt" 2>&1 || true
  adb shell dumpsys activity activities 2>&1 | grep -E 'mResumedActivity|topResumedActivity' > "$OUT/resumed-activity.txt" || true
else
  echo "WARN: ADB unavailable for optional memory/logcat diagnostics." | tee "$OUT/diagnostics-status.txt"
fi

if [[ "$uiautomator_status" != "PASS" ]]; then
  fail "UIAutomator no validó la jerarquía de ALERTA EC. No convertir una captura bloqueada o incompleta en PASS."
fi
if ! grep -Fq 'resource-id="com.clicktvdigital.alertaec:id/action_settings"' "$OUT/window.xml" ||
   ! grep -Fq 'resource-id="com.clicktvdigital.alertaec:id/recycler_view"' "$OUT/window.xml"; then
  fail "La pantalla principal no expuso los controles esperados después de finalizar la introducción."
fi
result="PASS"
cat > "$OUT/smoke-summary.txt" <<EOF
ANDROID AUTOMATOR CLOUD SMOKE: $result
Package: $PACKAGE
APK: $APK
Checks: emulator boot, install, launch and process alive; screenshot, memory and logcat are best-effort.
Screenshot: $screenshot_status
Native UIAutomator: $uiautomator_status
Scope: temporary GitHub-hosted emulator only. This does not validate physical Samsung, Android TV or ARMv7 TV Box.
EOF
cat "$OUT/smoke-summary.txt"
