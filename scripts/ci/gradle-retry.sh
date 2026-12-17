#!/usr/bin/env bash
# Shared bounded retry wrapper for transient Gradle Plugin Portal/Maven failures.
set -uo pipefail
if [ "$#" -lt 1 ]; then echo "Uso: gradle-retry.sh ./gradlew <tareas y opciones de Gradle>" >&2; exit 64; fi
args=("$@")
log_file="$(mktemp)"
trap 'rm -f "$log_file"' EXIT
status=1
for attempt in 1 2 3; do
  echo "Gradle: intento $attempt/3"
  if [ "$attempt" -eq 1 ]; then
    "${args[@]}" 2>&1 | tee "$log_file"
    status=${PIPESTATUS[0]}
  else
    cmd=("${args[0]}" --refresh-dependencies "${args[@]:1}")
    "${cmd[@]}" 2>&1 | tee "$log_file"
    status=${PIPESTATUS[0]}
  fi
  if [ "$status" -eq 0 ]; then echo "Gradle finalizó correctamente."; exit 0; fi
  if ! grep -Eqi 'plugin.*was not found|could not resolve plugin artifact|could not resolve .*artifact|could not GET|HTTP response code 5[0-9][0-9]|HTTP 429|too many requests|timed out|temporary failure|unknown host|connection reset|connection timed out|could not resolve all files' "$log_file"; then echo "Fallo de Gradle no identificado como transitorio; no se repetirá." >&2; exit "$status"; fi
  if [ "$attempt" -lt 3 ]; then delay=$((attempt * 20)); echo "Fallo temporal de repositorio/dependencias. Nuevo intento en $delay segundos." >&2; sleep "$delay"; fi
done
echo "Gradle no pudo resolver las dependencias tras 3 intentos." >&2
exit "$status"
