#!/usr/bin/env fish
# ALERTA EC: elimina únicamente ramas históricas ya auditadas.
# Uso:
#   fish scripts/cleanup-obsolete-branches.fish          # simulación
#   fish scripts/cleanup-obsolete-branches.fish --execute # borrar remotas y locales equivalentes

set -l protected testing alerta-ec
set -l obsolete \
    alerta-ec-control-satelite \
    alerta-ec-sonido-temperatura \
    claude/clima-launcher-por-defecto \
    claude/lucid-galileo-kaf294 \
    diag/intro-retorno \
    docs/continuidad-flujo \
    docs/plan-maestro-continuidad-20261217 \
    feat/weather-tts-multidevice \
    feature/ota-automatico-integrado \
    limpieza-publica \
    limpieza-publica-ci \
    pruebas/auditoria-integral-2026 \
    release/v0.1.15 \
    respaldo/breezy-wip-20261119 \
    setup/cloud-agentic-audit \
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
if test -n (git status --porcelain)
    echo "ERROR: hay cambios locales sin guardar. No se borró ninguna rama."
    exit 1
end

set -l remote_refs (git ls-remote --heads origin)
for branch in $obsolete
    if not string match -q "*refs/heads/$branch" $remote_refs
        echo "ERROR: no se encontró la rama remota esperada: $branch"
        echo "No se borró ninguna rama. Actualiza el inventario antes de continuar."
        exit 1
    end
end

if not contains -- --execute $argv
    echo "SIMULACIÓN: se eliminarían estas 21 ramas remotas:"
    printf '  %s\n' $obsolete
    echo "Se conservarán: testing y alerta-ec."
    echo "Para ejecutar el borrado, usa: fish scripts/cleanup-obsolete-branches.fish --execute"
    exit 0
end

echo "Eliminando las 21 ramas remotas auditadas..."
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
