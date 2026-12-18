---
name: alerta-ec-multiagent
description: Coordina obligatoriamente los nueve perfiles de ALERTA EC con sus skills, Graphify, JCodeMunch y Android Automator para cada ciclo de mejora.
---

# ALERTA EC Multiagent Orchestrator

Cuando el usuario solicite auditar, mejorar, corregir o preparar una actualización de ALERTA EC, coordina los nueve perfiles definidos en `COORDINACION_MULTIAGENTE.md`.

1. Lee `AGENTS.md`, `CONTINUAR_AQUI.md` y `COORDINACION_MULTIAGENTE.md`.
   - Trabaja en `testing` para integración, agentes, skills, documentación, correcciones y pruebas. Promueve a `alerta-ec` únicamente después de aprobar todas las puertas de calidad. No crees ramas separadas para agentes, skills, pruebas ni automatizadores.
   - `alerta-ec` es la rama estable. Las versiones se conservan mediante tags y GitHub Releases, no con ramas permanentes por versión.
2. Comprueba el estado Git y preserva cambios locales.
3. Ejecuta Graphify antes de leer fuentes: `graphify query "arquitectura y flujos principales de ALERTA EC"`. Si el grafo falta, construye con `graphify . --no-viz`; si existe pero está desactualizado, `graphify update .`.
4. Usa JCodeMunch para indexar y localizar símbolos: `jcodemunch-mcp index .`, `jcodemunch-mcp list`, y búsquedas por símbolo antes de abrir archivos.
5. Ejecuta `fish scripts/alerta-ec-multiagent.fish` o `python3 scripts/alerta_ec_autonomous.py`. El motor local crea nueve perfiles deterministas con los mismos alcances: `android-architect`, `ui-ux-engineer`, `android-tv-specialist`, `mobile-specialist`, `qa-engineer`, `weather-maps-specialist` y `security-release-auditor`, `data-territorial-specialist` y `performance-reliability-specialist`. No requiere Codex, Claude, API keys ni sesiones externas.
6. Cada perfil carga su definición `.claude/agents/<perfil>.md` y lee los skills declarados que estén instalados. Registra los ausentes sin bloquear los demás perfiles.
7. Espera los nueve informes individuales. Si falta alguno, marca el ciclo incompleto; nunca simules una ejecución LLM.
8. Consolida hallazgos por severidad, evidencia y archivos afectados. Graphify/JCodeMunch son analizadores opcionales: si no están instalados o fallan, registra WARN y continúa con validaciones locales.
9. El integrador aplica cambios aprobados de forma secuencial; no permite ediciones concurrentes del mismo archivo.
10. Ejecuta pruebas después de cada grupo de cambios; actualiza Graphify y JCodeMunch al final.
11. Usa `android-release-automator` y el workflow cloud para pruebas reproducibles. Usa `android-automator` para evidencia ADB/UIAutomator en TV y móvil cuando haya dispositivos autorizados. Si no hay dispositivo, registra BLOCKED.
12. No cambies package, firma, keystore, secretos ni versionCode; no publiques ni instales Release sin autorización expresa.

Entrega una tabla con los nueve perfiles, skills efectivamente cargados, archivos/símbolos revisados, hallazgos, pruebas y estado. Nunca afirmes que un agente o skill trabajó si no existe evidencia de ejecución.


## Continuación, no reinicio

Antes de ejecutar el ciclo:
- Lee `docs/CONTINUAR_AQUI.md`, `AGENTS.md` y `COORDINACION_MULTIAGENTE.md`.
- Comprueba rama, HEAD, árbol de trabajo, PR y CI del commit actual.
- Retoma el pendiente documentado; no rehagas pasos que ya tienen evidencia.
- No borres ni sobrescribas cambios locales o archivos no versionados.
- Al cerrar, añade a la bitácora el commit, informes, pruebas, resultados y siguiente acción.
- Mantén las nueve definiciones Claude y las nueve definiciones Codex sincronizadas.
