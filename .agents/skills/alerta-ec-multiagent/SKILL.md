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

## Clean-room application replication workflow (mandatory for Amaru benchmark)

Use the replication discipline as a coordinated workflow. The ten dedicated executable skill folders are installed under `.agents/skills/replica-*/SKILL.md`. Read and invoke the relevant skill files directly for each stage; do not merely describe the roles.

1. `replica-recon`: inventory screens, user journeys, actions, states, data, providers, permissions and public evidence. Update `docs/replica/features.csv` and `docs/replica/recon-map.md`.
2. `replica-architect`: map accepted features to existing ALERTA EC modules, contracts, cache, offline/error states and device constraints.
3. `replica-design`: define original ALERTA EC UI patterns, accessible semantic risk states and TV DPAD/focus.
4. `replica-backend`: verify public data sources, licensing, coverage, freshness, units, API limits, privacy and resilience. Never copy private APIs or depend on Amaru servers.
5. `replica-diff`: compare public functional patterns and authorized screenshots against ALERTA EC; classify functional/data/accessibility/visual gaps.
6. `replica-test`: derive acceptance, integration, regression and device-specific test cases. BLOCKED is not PASS.
7. `replica-build`: integrate sequentially and validate using cloud CI.
8. `replica-deploy`: verify SHA, package, version, signing certificate, ABI, hashes, release assets and OTA manifest.
9. `replica-brand`: preserve ALERTA EC's own name, identity, visual system and wording.
10. `replica-launch`: prepare release notes and launch checklist only after publication checks.
11. `replica-entrepreneur`: prioritize by public value, Ecuador coverage, operating cost and maintainability.

For Amaru, begin with the existing `docs/replica/recon-amaruapp.md`; extend it with reproducible evidence, not assumptions. First priorities: separate observed rain from forecast/no-data, validate INAMHI WMS layers, complete safe citizen-report attachments, risk-score transparency and emergency center. No pixel-perfect copying, proprietary assets, private endpoints or unlicensed data.

## Modo de ejecución y autocorrección obligatorio

Este coordinador no debe limitarse a auditar ni a entregar recomendaciones. Debe ejecutar el ciclo completo de mejora:
1. Leer bitácora y plan maestro; confirmar HEAD y estado del CI.
2. Invocar las skills replica-* relevantes leyendo sus SKILL.md. El reconocimiento produce brechas priorizadas, no es el entregable final.
3. Para cada brecha P0/P1 aprobada, asignar agente responsable, modificar el código real, añadir/ajustar pruebas y ejecutar validación.
4. Ante fallo, obtener logs completos, identificar el primer error causal, reproducir, corregir el origen y repetir pruebas. No silenciar errores, eliminar aserciones, saltar pasos ni forzar verde.
5. Clasificar fallos de código, configuración, permisos y servicios externos. Fallos externos 429/5xx/timeout deben usar backoff acotado y caché; no forzar refresh de dependencias durante rate limit.
6. Después de cada corrección registrar en docs/CONTINUAR_AQUI.md: síntoma, evidencia, causa raíz, archivos, solución, prueba de regresión, commit y estado.
7. Continuar con la siguiente mejora independiente mientras exista un bloqueo externo claramente delimitado; no marcar esa parte como PASS.
8. No publicar ni instalar OTA sin gates verdes del mismo SHA, artefactos y permisos comprobados.

Autonomía: aplicar automáticamente cambios seguros dentro del alcance del plan aprobado. Solicitar intervención humana solo para secretos, permisos de cuenta, licencias, compras, acciones destructivas o decisiones de producto que cambien el alcance. Nunca afirmar que se ejecutó un agente si solo se leyó su skill.


## Consolidación de cambios
Preparar código, recursos, pruebas y bitácora juntos. Revisar contratos afectados (incluidas versiones de canales y referencias R.raw) antes de publicar un único commit por bloque coherente. No disparar CI por cada archivo. Registrar fallo, causa, solución y prueba de regresión; no declarar agentes ejecutados sin evidencia de invocación.


## Puerta de publicación secuencial
Antes de actualizar testing, comprobar el HEAD exacto y que su CI y Android Automator hayan concluido success. Si están en curso, preparar cambios sin actualizar la rama; nunca cancelar una ejecución para adelantar mejoras. Si falla, documentar causa y solución y permitir únicamente el commit correctivo necesario tras finalizar la ejecución. No publicar mejoras adicionales hasta recuperar verde. Verificar nuevamente HEAD antes de actualizar la referencia sin force.
