#!/usr/bin/env bash
set -Eeuo pipefail
OUT="${1:-build/alerta-ec-validation}"; mkdir -p "$OUT"; REPORT="$OUT/report.md"; exec > >(tee "$REPORT") 2>&1
echo "# Validación local ALERTA EC"; echo; echo "Fecha: $(date -Is)"; echo "Rama: $(git branch --show-current)"; echo
run_status() { local label="$1"; shift; echo "## $label"; if "$@"; then echo "Estado: APROBADA"; else echo "Estado: FALLIDA"; return 1; fi; echo; }
run_status "Validación de recursos" python3 scripts/validate_alerta_ec.py
run_status "Regresiones fase 6" python3 scripts/test_alerta_ec_phase6.py
run_status "Integridad del diff" git diff --check
run_status "Pruebas JVM aisladas" ./gradlew -p alerta-ec-jvm-validation test --no-daemon --max-workers=1
echo "## Compilación Android"; if [[ -n "${ANDROID_HOME:-}" && -f "$ANDROID_HOME/platforms/android-37/android.jar" ]]; then echo "Estado: NO EJECUTADA en este script; requiere tarea Gradle seleccionada."; else echo "Estado: BLOQUEADA — falta SDK con android-37/android.jar (compileSdk 37)."; fi; echo
echo "## Pruebas instrumentales"; echo "Estado: NO EJECUTADA — no hay app/src/androidTest ni dispositivo conectado."; echo; echo "Informe completo: $REPORT"
