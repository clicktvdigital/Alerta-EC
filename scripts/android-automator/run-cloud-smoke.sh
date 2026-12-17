#!/usr/bin/env bash
set -euo pipefail

OUT="build/android-automator"
mkdir -p "$OUT"

echo "===== DEVICE PREFLIGHT ====="
adb wait-for-device
adb shell getprop ro.product.model | tee "$OUT/device-model.txt"
adb shell getprop ro.build.version.release | tee "$OUT/device-android.txt"
adb shell getprop ro.product.cpu.abi | tee "$OUT/device-abi.txt"
adb shell wm size | tee "$OUT/device-resolution.txt"

APK="$(find app/build/outputs/apk/basic/debug -maxdepth 1 -type f -name '*universal*debug*.apk' -print -quit)"
if [[ -z "$APK" ]]; then
  APK="$(find app/build/outputs/apk/basic/debug -maxdepth 1 -type f -name '*debug.apk' ! -name '*-*.apk' -print -quit)"
fi
if [[ -z "$APK" || ! -s "$APK" ]]; then
  find app/build/outputs/apk/basic/debug -maxdepth 1 -type f -print || true
  echo "No se encontró un APK Basic Debug instalable." >&2
  exit 1
fi

echo "APK seleccionado: $APK"
adb install -r "$APK"
adb shell dumpsys package com.clicktvdigital.alertaec.debug | grep -E 'versionName=|versionCode=' | tee "$OUT/installed-version.txt"

echo "===== APPIUM SETUP ====="
npm install --no-save --no-package-lock appium@2.19.0 appium-uiautomator2-driver@4.2.9 webdriverio@9
npx appium driver install uiautomator2@4.2.9
npx appium --address 127.0.0.1 --port 4723 --base-path /wd/hub > "$OUT/appium-server.log" 2>&1 &
APPIUM_PID=$!
cleanup() {
  kill "$APPIUM_PID" 2>/dev/null || true
}
trap cleanup EXIT

for attempt in $(seq 1 45); do
  if curl --fail --silent http://127.0.0.1:4723/wd/hub/status > "$OUT/appium-status.json"; then
    break
  fi
  sleep 2
done
curl --fail --silent http://127.0.0.1:4723/wd/hub/status > "$OUT/appium-status.json"
node scripts/android-automator/appium-smoke.cjs

echo "===== MAESTRO SETUP ====="
curl -Ls "https://get.maestro.mobile.dev" | bash
export PATH="$HOME/.maestro/bin:$PATH"
maestro --version | tee "$OUT/maestro-version.txt"
maestro test .maestro/flows/android-smoke.yaml 2>&1 | tee "$OUT/maestro-test.log"

echo "===== MEMORY AND LOGS ====="
adb shell dumpsys meminfo com.clicktvdigital.alertaec.debug | head -35 > "$OUT/memory.txt"
adb logcat -d -t 2500 > "$OUT/logcat.txt"

echo "ANDROID AUTOMATOR CLOUD SMOKE: PASS"
