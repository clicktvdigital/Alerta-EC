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
  echo "--- memory: raw kernel counters ---"
  run_shell cat /proc/meminfo > "$OUT_DIR/meminfo.txt"
  head -20 "$OUT_DIR/meminfo.txt"
  echo "--- memory: sanity check ---"
  awk '
    $1 == "MemTotal:" { total=$2 }
    $1 == "MemAvailable:" { available=$2 }
    $1 == "KReclaimable:" { reclaimable=$2 }
    END {
      if (total <= 0) {
        print "INDETERMINATE: MemTotal no disponible"
        exit 0
      }
      printf "MemTotal_kB=%0.f\n", total
      if (available > 0) {
        printf "MemAvailable_kB=%0.f\n", available
        if (available > total * 2) print "ANOMALIA_FIRMWARE: MemAvailable supera dos veces MemTotal; no usar este contador para estimar memoria libre."
        else print "MemAvailable: dentro de un rango razonable"
      } else print "INDETERMINATE: MemAvailable no disponible"
      if (reclaimable > 0) {
        printf "KReclaimable_kB=%0.f\n", reclaimable
        if (reclaimable > total) print "ANOMALIA_FIRMWARE: KReclaimable supera MemTotal; contrastar con free y dumpsys meminfo."
      }
    }
  ' "$OUT_DIR/meminfo.txt" | tee "$OUT_DIR/memory-sanity.txt"
  echo "--- memory: free (si está disponible) ---"
  run_shell sh -c 'if command -v free >/dev/null 2>&1; then free; else echo "free no disponible"; fi' | tee "$OUT_DIR/free.txt"
  echo "--- package ---"; run_shell dumpsys package "$PACKAGE" | grep -E 'versionCode=|versionName=|firstInstallTime|lastUpdateTime|signatures:' || true
  echo "--- cpu ---"; run_shell dumpsys cpuinfo | head -35
  echo "--- app memory PSS ---"
  run_shell dumpsys meminfo "$PACKAGE" > "$OUT_DIR/app-memory.txt"
  grep -E 'Applications Memory Usage|TOTAL|TOTAL PSS|Native Heap|Dalvik Heap|Graphics|Unknown' "$OUT_DIR/app-memory.txt" | head -35 || head -80 "$OUT_DIR/app-memory.txt"
  echo "--- gfxinfo summary ---"
  run_shell dumpsys gfxinfo "$PACKAGE" framestats > "$OUT_DIR/gfxinfo.txt"
  grep -E 'Total frames rendered|Janky frames|High input latency|Slow UI thread|Slow issue draw commands|Frame deadline missed|Profile data in ms' "$OUT_DIR/gfxinfo.txt" | head -40 || true
  echo "--- recent errors ---"; run_shell logcat -d -t 300 | grep -E 'FATAL EXCEPTION|ANR in|AlertaEcFocus|AlertaEcStartup' | tail -100 || true
  echo "--- screenshot ---"
  timeout 20 adb -s "$SERIAL" exec-out screencap -p > "$OUT_DIR/screenshot.png"
} | tee "$OUT_DIR/diagnostic.txt"
echo "APROBADA: diagnóstico guardado en $OUT_DIR/diagnostic.txt"
