#!/usr/bin/env fish
# Orquestador autónomo ALERTA EC. No requiere Codex ni Claude.
set -l root (git rev-parse --show-toplevel 2>/dev/null)
if test -z "$root"
    echo "ERROR: ejecuta este script dentro del repositorio ALERTA EC."
    exit 2
end
if not command -q python3
    echo "BLOQUEADO: falta python3."
    exit 3
end
exec python3 "$root/scripts/alerta_ec_autonomous.py" --root "$root" $argv
