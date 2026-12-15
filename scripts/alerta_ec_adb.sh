#!/usr/bin/env bash
set -Eeuo pipefail

# Diagnóstico únicamente de lectura. No instala, desinstala ni reemplaza APKs.
PACKAGE="com.clicktvdigital.alertaec"
SERIAL="${ADB_SERIAL:-}"
OUT_DIR="${ALERTA_EC_ADB_OUT:-build/alerta-ec-adb}"
MAX_SECONDS="${ALERTA_EC_ADB_TIMEOUT:-60}"
usage() { printf '%s\n' "Uso: $0 [--serial SERIAL] [--out DIRECTORIO]" "Requiere adb y un dispositivo autorizado." >&2; }
while (($#)); do
  case "$1" in
    --serial) SERIAL="${2:?falta SERIAL}"; shift 2;;
    --out) OUT_DIR="${2:?falta DIRECTORIO}"; shift 2;;
    -h|--help) usage; exit 0;;
    *) usage; exit 64;;
  esac
done
command -v adb >/dev/null || { echo "BLOQUEADA: adb no está disponible" >&2; exit 2; }
command -v timeout >/dev/null || { echo "BLOQUEADA: falta timeout para limitar el diagnóstico" >&2; exit 2; }
mkdir -p "$OUT_DIR"
adb start-server >/dev/null
mapfile -t DEVICES < <(adb devices | awk 'NR > 1 && $2 == "device" {print $1}')
if ((${#DEVICES[@]} == 0)); then adb devices -l | tee "$OUT_DIR/devices.txt"; echo "BLOQUEADA: no hay dispositivo ADB autorizado" >&2; exit 2; fi
if [[ -z "$SERIAL" ]]; then
  if ((${#DEVICES[@]} != 1)); then printf 'FALLIDA: hay varios dispositivos; use --serial: %s\n' "${DEVICES[*]}" >&2; exit 3; fi
  SERIAL="${DEVICES[0]}"
fi
adb -s "$SERIAL" get-state >/dev/null
run_shell() { timeout "$MAX_SECONDS" adb -s "$SERIAL" shell "$@"; }
{
  echo "serial=$SERIAL"; echo "captured_at=$(date -Is)"; echo "--- device ---"
  for prop in ro.product.manufacturer ro.product.model ro.product.device ro.build.version.release ro.build.version.sdk ro.product.cpu.abi ro.product.cpu.abilist; do printf '%s=' "$prop"; run_shell getprop "$prop" | tr -d '\r'; done
  echo "--- display ---"; run_shell wm size; run_shell wm density
  echo "--- memory ---"; run_shell cat /proc/meminfo | head -20
  echo "--- package ---"; run_shell dumpsys package "$PACKAGE" | grep -E 'versionCode=|versionName=|firstInstallTime|lastUpdateTime|signatures:' || true
  echo "--- cpu ---"; run_shell dumpsys cpuinfo | head -35
  echo "--- app memory ---"; run_shell dumpsys meminfo "$PACKAGE" | head -80
  echo "--- gfxinfo summary ---"
  run_shell dumpsys gfxinfo "$PACKAGE" framestats > "$OUT_DIR/gfxinfo.txt"
  grep -E 'Total frames rendered|Janky frames|High input latency|Slow UI thread|Slow issue draw commands|Frame deadline missed|Profile data in ms' "$OUT_DIR/gfxinfo.txt" | head -40 || true
  echo "--- recent errors ---"; run_shell logcat -d -t 300 | grep -E 'FATAL EXCEPTION|ANR in|AlertaEcFocus|AlertaEcStartup' | tail -100 || true
  echo "--- screenshot ---"
  timeout 20 adb -s "$SERIAL" exec-out screencap -p > "$OUT_DIR/screenshot.png"
} | tee "$OUT_DIR/diagnostic.txt"
echo "APROBADA: diagnóstico guardado en $OUT_DIR/diagnostic.txt"
