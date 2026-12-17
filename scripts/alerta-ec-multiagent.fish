#!/usr/bin/env fish
# Orquestador local de ALERTA EC. Ejecutar desde Termux/Fish en la raíz del repositorio.
set -l root (git rev-parse --show-toplevel 2>/dev/null)
if test -z "$root"
    echo "ERROR: ejecuta este script dentro del repositorio ALERTA EC."
    exit 2
end
cd "$root"

for tool in git graphify jcodemunch-mcp
    if not command -q $tool
        echo "BLOQUEADO: falta el comando $tool."
        exit 3
    end
end

for file in \
    .claude/agents/android-architect.md \
    .claude/agents/ui-ux-engineer.md \
    .claude/agents/android-tv-specialist.md \
    .claude/agents/mobile-specialist.md \
    .claude/agents/qa-engineer.md \
    .claude/agents/weather-maps-specialist.md \
    .claude/agents/security-release-auditor.md
    if not test -s "$file"
        echo "BLOQUEADO: falta la definición $file."
        exit 4
    end
end

set -l stamp (date "+%Y%m%d-%H%M%S")
set -l out "build/alerta-ec-multiagent/$stamp"
mkdir -p "$out"

echo "== 1/5 Estado Git =="
git status --short --branch | tee "$out/git-status.txt"

echo "== 2/5 Graphify =="
if test -s graphify-out/graph.json
    graphify update . --no-viz --code-only
else
    graphify . --no-viz --code-only
end
or begin
    echo "BLOQUEADO: Graphify no pudo actualizar el grafo."
    exit 5
end
graphify query "Arquitectura, flujos de datos, navegación, meteorología, mapas, notificaciones y OTA de ALERTA EC" --budget 3500 > "$out/graphify-architecture.txt"
or begin
    echo "BLOQUEADO: no se pudo consultar Graphify."
    exit 6
end

echo "== 3/5 JCodeMunch =="
jcodemunch-mcp index "$root" > "$out/jcode-index.json"
or begin
    echo "BLOQUEADO: JCodeMunch no pudo indexar el repositorio."
    exit 7
end
jcodemunch-mcp list-repos > "$out/jcode-repositories.json"
or begin
    echo "BLOQUEADO: JCodeMunch no pudo verificar el índice."
    exit 8
end

echo "== 4/5 Detectar un runner multiagente autenticado =="
set -l runner ""
if command -q codex
    codex login status > "$out/codex-auth.txt" 2>&1
    and set runner codex
end
if test -z "$runner"; and command -q claude
    claude auth status > "$out/claude-auth.txt" 2>&1
    and set runner claude
end
if test -z "$runner"
    echo "BLOQUEADO: no hay una sesión autenticada de Codex ni Claude Code."
    echo "Graphify y JCodeMunch sí se ejecutaron; los agentes no se marcarán como ejecutados."
    exit 9
end

echo "== 5/5 Lanzamiento de los siete agentes =="
set -l prompt "Trabaja en el repositorio ALERTA EC siguiendo COORDINACION_MULTIAGENTE.md y el skill alerta-ec-multiagent. Es OBLIGATORIO lanzar en paralelo los siete subagentes personalizados exactos: android-architect, ui-ux-engineer, android-tv-specialist, mobile-specialist, qa-engineer, weather-maps-specialist y security-release-auditor. Codex debe usar .codex/agents/*.toml y Claude debe usar .claude/agents/*.md; cada agente cargará los skills declarados en su propia configuración. Usa Graphify y JCodeMunch antes de leer fuentes. Cada subagente hará auditoría de solo lectura y entregará evidencia, severidad P0-P3, rutas, símbolos, reproducción y pruebas. Espera los siete resultados; si falta uno, informa ciclo incompleto. No edites archivos, no crees ramas, no cambies package/firma/secretos/versiones, no instales APK ni publiques Release. Consolida un informe final completo en español con estado real de cada agente y skill."
if test "$runner" = codex
    codex exec --trust --json --sandbox read-only --output-last-message "$out/informe-multiagente.md" "$prompt" > "$out/codex-events.jsonl" 2> "$out/codex-stderr.log"
    or begin
        echo "ERROR: Codex no terminó el ciclo multiagente. Revisa $out/codex-stderr.log"
        exit 10
    end
else
    claude -p --output-format text --permission-mode plan --max-turns 80 "$prompt" > "$out/informe-multiagente.md" 2> "$out/claude-stderr.log"
    or begin
        echo "ERROR: Claude no terminó el ciclo multiagente. Revisa $out/claude-stderr.log"
        exit 10
    end
end

echo "CICLO COMPLETADO. Informe: $out/informe-multiagente.md"
echo "Evidencia Graphify/JCode: $out/"
if command -q termux-clipboard-set
    set -l report_bytes (wc -c < "$out/informe-multiagente.md")
    if test "$report_bytes" -le 65536
        cat "$out/informe-multiagente.md" | termux-clipboard-set
        echo "Informe copiado al portapapeles."
    else
        echo "Informe de $report_bytes bytes: se conserva en archivo para no truncar el portapapeles."
    end
end
