#!/usr/bin/env fish
# ALERTA EC: elimina únicamente ramas históricas ya auditadas.
# Uso:
#   fish scripts/cleanup-obsolete-branches.fish          # simulación
#   fish scripts/cleanup-obsolete-branches.fish --execute # borrar remotas y locales equivalentes

set -l protected testing alerta-ec
set -l obsolete \
    claude/clima-launcher-por-defecto \
    claude/lucid-galileo-kaf294 \
    docs/plan-maestro-continuidad-20261217 \
    feat/weather-tts-multidevice \
    pruebas/auditoria-integral-2026 \
    release/v0.1.15 \
    respaldo/breezy-wip-20261119 \
    test/alerta-ec-tv-panoramico \
    tv-control-remoto \
    validation/phase-10-4 \
    wip/v0115-foco \
    wip/v0116-intro \
    work/continuidad-y-graphify-20261217

if not test -d .git
    echo "ERROR: ejecuta este script desde la raíz del repositorio."
    exit 1
end

set -l origin_url (git remote get-url origin 2>/dev/null)
if not string match -q '*clicktvdigital/Alerta-EC*' "$origin_url"
    echo "ERROR: origin no apunta a clicktvdigital/Alerta-EC."
    exit 1
end

if test (git branch --show-current) != testing
    echo "ERROR: cambia primero a la rama testing."
    exit 1
end

git fetch origin; or exit 1

# Verificación explícita: solo bloquea cambios rastreados; ignora los no rastreados.
git diff --quiet; or begin
    echo "ERROR: hay cambios rastreados sin guardar en el árbol de trabajo."
    git status --short
    exit 1
end
git diff --cached --quiet; or begin
    echo "ERROR: hay cambios rastreados preparados en staging."
    git status --short
    exit 1
end
# Los archivos no rastreados (por ejemplo tools/agent-skill-sources/) se conservan intactos.


set -l remote_refs (git ls-remote --heads origin)
for branch in $obsolete
    if not string match -q "*refs/heads/$branch" $remote_refs
        echo "ERROR: no se encontró la rama remota esperada: $branch"
        echo "No se borró ninguna rama. Actualiza el inventario antes de continuar."
        exit 1
    end
    # Guardia adicional: solo borrar si el HEAD de la rama ya es ancestro de testing.
    if not git merge-base --is-ancestor "origin/$branch" origin/testing
        echo "ERROR: $branch contiene commits que no están integrados en testing."
        echo "No se borró ninguna rama. Revisar y rescatar antes de continuar."
        exit 1
    end
end

if not contains -- --execute $argv
    echo "SIMULACIÓN: se eliminarían estas 13 ramas remotas previamente comparadas contra testing:"
    printf '  %s\n' $obsolete
    echo "Se conservarán: testing y alerta-ec."
    echo "Para ejecutar el borrado, usa: fish scripts/cleanup-obsolete-branches.fish --execute"
    exit 0
end

echo "Eliminando las 13 ramas remotas auditadas..."
git push origin --delete $obsolete; or exit 1

echo "Eliminando ramas locales solo si coinciden exactamente con su ref remota auditada..."
for branch in $obsolete
    set -l local_sha (git rev-parse --verify "$branch" 2>/dev/null)
    set -l remote_sha (git rev-parse --verify "origin/$branch" 2>/dev/null)
    if test -n "$local_sha"; and test "$local_sha" = "$remote_sha"
        git branch -D "$branch"; or exit 1
    else if test -n "$local_sha"
        echo "LOCAL CONSERVADA (puntero distinto): $branch"
    end
end

git fetch --prune; or exit 1
echo "Ramas restantes:"
git branch -a
