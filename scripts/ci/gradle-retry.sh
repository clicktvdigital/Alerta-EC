#!/usr/bin/env bash
# Retry only transient dependency/network failures. Preserve Gradle cache between attempts.
set -uo pipefail
if [ "$#" -lt 1 ]; then echo "Uso: gradle-retry.sh ./gradlew <tareas y opciones>" >&2; exit 64; fi
args=("$@")
log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT
status=1
# Backoff exponencial 45/90/180 s. No usar --refresh-dependencies ante HTTP 429.
for attempt in 1 2 3 4; do
  echo "Gradle: intento $attempt/4"
  "${args[@]}" 2>&1 | tee "$log_file"
  status=${PIPESTATUS[0]}
  if [ "$status" -eq 0 ]; then echo "Gradle finalizó correctamente."; exit 0; fi
  if ! grep -Eqi 'plugin.*was not found|could not resolve plugin artifact|could not resolve .*artifact|could not GET|HTTP response code 5[0-9][0-9]|HTTP 429|too many requests|status code 429|timed out|temporary failure|unknown host|connection reset|connection timed out|could not resolve all files' "$log_file"; then
    echo "Fallo Gradle no identificado como transitorio; no se repetirá automáticamente." >&2; exit "$status"
  fi
  if [ "$attempt" -lt 4 ]; then delay=$((45 * (2 ** (attempt - 1)))); echo "Error temporal de repositorio. Caché conservada; nuevo intento en $delay segundos." >&2; sleep "$delay"; fi
done
echo "Gradle no pudo resolver dependencias tras 4 intentos con espera exponencial." >&2
exit "$status"
