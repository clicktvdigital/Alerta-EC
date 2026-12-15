#!/usr/bin/env bash
set -Eeuo pipefail

# Navegación contra una instalación existente. Nunca instala APKs.
SERIAL="${ADB_SERIAL:-}"; OUT_DIR="${ALERTA_EC_TV_OUT:-build/alerta-ec-tv-navigation}"; COUNT=100; INTERVAL="0.08"
MAX_SECONDS="${ALERTA_EC_TV_TIMEOUT:-}"
usage() { echo "Uso: $0 --serial SERIAL [--out DIR] [--count N] [--interval SEGUNDOS] [--max-seconds N]" >&2; }
while (($#)); do
  case "$1" in
    --serial) SERIAL="${2:?falta SERIAL}"; shift 2;;
    --out) OUT_DIR="${2:?falta DIR}"; shift 2;;
    --count) COUNT="${2:?falta N}"; shift 2;;
    --interval) INTERVAL="${2:?falta segundos}"; shift 2;;
    --max-seconds) MAX_SECONDS="${2:?falta segundos}"; shift 2;;
    -h|--help) usage; exit 0;;
    *) usage; exit 64;;
  esac
done
[[ -n "$SERIAL" ]] || { usage; exit 64; }
[[ "$COUNT" =~ ^[1-9][0-9]*$ ]] || { echo "COUNT inválido" >&2; exit 64; }
((COUNT <= 500)) || { echo "COUNT supera el límite seguro de 500" >&2; exit 64; }
if [[ -z "$MAX_SECONDS" ]]; then MAX_SECONDS=$((COUNT * 2 + 30)); fi
[[ "$MAX_SECONDS" =~ ^[1-9][0-9]*$ ]] || { echo "MAX_SECONDS inválido" >&2; exit 64; }
command -v adb >/dev/null || { echo "BLOQUEADA: adb no está disponible" >&2; exit 2; }
command -v timeout >/dev/null || { echo "BLOQUEADA: falta timeout para limitar la prueba" >&2; exit 2; }
mkdir -p "$OUT_DIR"; adb -s "$SERIAL" get-state >/dev/null || { echo "BLOQUEADA: dispositivo no autorizado" >&2; exit 2; }
adb -s "$SERIAL" shell pidof com.clicktvdigital.alertaec >/dev/null || echo "AVISO: abra ALERTA EC antes de iniciar" >&2
run_sequence() { local name="$1" key="$2" i started elapsed; started=$(date +%s); echo "--- $name count=$COUNT interval=$INTERVAL ---"; for ((i=1; i<=COUNT; i++)); do elapsed=$(( $(date +%s) - started )); ((elapsed < MAX_SECONDS)) || { echo "FALLIDA: límite de ${MAX_SECONDS}s alcanzado" >&2; return 1; }; timeout 5 adb -s "$SERIAL" shell input keyevent "$key" >/dev/null; sleep "$INTERVAL"; done; }
{
  echo "serial=$SERIAL"; echo "started_at=$(date -Is)"; echo "max_seconds=$MAX_SECONDS"; timeout 5 adb -s "$SERIAL" exec-out screencap -p > "$OUT_DIR/before.png"; run_sequence "down" KEYCODE_DPAD_DOWN; run_sequence "up" KEYCODE_DPAD_UP
  timeout 5 adb -s "$SERIAL" exec-out screencap -p > "$OUT_DIR/after.png"
  echo "--- gfxinfo ---"; adb -s "$SERIAL" shell dumpsys gfxinfo com.clicktvdigital.alertaec framestats
  echo "--- focus/errors ---"; adb -s "$SERIAL" logcat -d -t 800 | grep -E 'AlertaEcFocus|FATAL EXCEPTION|ANR in' || true; echo "finished_at=$(date -Is)"
} | tee "$OUT_DIR/navigation.txt"
echo "APROBADA: secuencias acotadas completadas; revisar $OUT_DIR/navigation.txt"
