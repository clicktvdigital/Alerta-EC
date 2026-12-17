# Auditoría y consolidación de ramas ALERTA EC

**Fecha:** 2026-12-17 (Ecuador)  
**Objetivo:** conservar únicamente `testing` y `alerta-ec`, rescatar cambios útiles y retirar ramas históricas sin perder funciones.

## Política final

- `testing`: única rama de trabajo, integración, agentes, skills, documentación y pruebas.
- `alerta-ec`: única rama estable para promociones aprobadas y Releases.
- Versiones históricas: tags y GitHub Releases, nunca ramas permanentes.
- No crear ramas por tarea, agente, skill, dispositivo, versión o workflow.

## Consolidación ejecutada

- PR #12 fue integrado en `testing` mediante merge commit `6b65758ee945e4512634e7c1e2bf0089f2e55885`.
- El PR incorporó 52 commits y 31 archivos del trabajo de continuidad, meteorología, Amaru, NOAA, automatización OTA, pruebas y perfiles.
- El PR #12 estaba validado en su HEAD original por CI y Android Release Automator: ambos SUCCESS. Ese APK era 0.1.37/code 139; no es OTA 0.1.38/140.
- Se recuperó la skill `.agents/skills/alerta-ec-cloud-audit/SKILL.md` y la integración de GitHub Copilot cloud desde `setup/cloud-agentic-audit`.
- Se alineó el conjunto cloud con los nueve perfiles actuales: se añadieron los perfiles de datos territoriales y rendimiento/confiabilidad y se actualizó el coordinador y la skill. Los nueve perfiles Claude y los nueve TOML Codex ya estaban en `testing`.
- Se actualizaron `AGENTS.md` y `COORDINACION_MULTIAGENTE.md` para fijar la política de dos ramas y nueve perfiles.

## Inventario de ramas observado (23 ramas)

| Rama | Evidencia encontrada | Decisión |
|---|---|---|
| `alerta-ec` | Rama estable; contiene la base anterior a la integración de testing. | **CONSERVAR** |
| `testing` | Rama de integración; recibió PR #12 y la consolidación de nueve agentes. | **CONSERVAR** |
| `work/continuidad-y-graphify-20261217` | 52 commits/31 archivos; PR #12 integrado en testing. | RETIRAR tras verificar CI del nuevo HEAD |
| `feature/ota-automatico-integrado` | PR #11 integrado en alerta-ec; 25 commits del PR y cambios OTA ya incluidos en estable. La divergencia de commits se explica por merge/squash y evolución posterior. | RETIRAR tras comprobar equivalencia de archivos |
| `alerta-ec-control-satelite` | Un commit NOAA; cambio ya incluido por PR #4 en el trabajo consolidado y en PR #12. La versión actual de `NoaaSatellitePlayer.kt` contiene mejoras posteriores. | RETIRAR; no sobrescribir la versión actual |
| `alerta-ec-sonido-temperatura` | Un commit con IDs de canal v2; el código de testing usa perfiles versionados v6 y sonidos por fenómeno. | RETIRAR; v2 está superado y no debe reintroducirse |
| `diag/intro-retorno` | Último commit añade trazas `AlertaEcDiag` y se identifica expresamente como NO fusionar; la corrección histórica está en la línea estable. | RETIRAR; no integrar trazas temporales |
| `docs/continuidad-flujo` | Documento antiguo con instrucciones de rama y entorno superadas. | RETIRAR |
| `docs/plan-maestro-continuidad-20261217` | Plan maestro y punto de continuidad integrados en PR #12. | RETIRAR |
| `setup/cloud-agentic-audit` | Nueve archivos exclusivos: skill cloud y siete agentes Copilot. Se recuperaron y alinearon a nueve perfiles en testing. | RETIRAR tras verificar los nueve archivos recuperados |
| `limpieza-publica` | README alternativo que presenta como planificadas funciones ya existentes. | RETIRAR; no sustituir README actual |
| `limpieza-publica-ci` | Variante del mismo README alternativo. | RETIRAR |
| `claude/clima-launcher-por-defecto` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `claude/lucid-galileo-kaf294` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `feat/weather-tts-multidevice` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `pruebas/auditoria-integral-2026` | Sin commits exclusivos frente a testing; su integración anterior está en el historial estable. | RETIRAR |
| `release/v0.1.15` | Rama histórica de release; la versión debe conservarse por tag/Release. | RETIRAR |
| `respaldo/breezy-wip-20261119` | Sin commits exclusivos frente a testing (solo está detrás); respaldo antiguo. | RETIRAR |
| `test/alerta-ec-tv-panoramico` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `tv-control-remoto` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `validation/phase-10-4` | Sin commits exclusivos frente a testing; la auditoría se integró anteriormente. | RETIRAR |
| `wip/v0115-foco` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |
| `wip/v0116-intro` | Sin commits exclusivos frente a testing (solo está detrás). | RETIRAR |

## Pull Requests históricos

- PR #12: integrado en `testing`.
- PR #11 (OTA): merged en `alerta-ec`; no volver a aplicar sus commits sobre código actual.
- PR #4 (NOAA): merged en el trabajo consolidado; no volver a copiar una versión antigua del reproductor.
- PR #3 (auditoría integral): merged.
- PR #5 (sonido v2): cerrado sin merge; sustituido por perfiles v6.
- PR #6 (trazas de intro): cerrado sin merge; diagnóstico temporal explícitamente no apto para Release.
- PR #7 (continuidad antigua): cerrado sin merge; sustituido por documentos actuales.
- PR #8 (README alternativo): cerrado sin merge; no usar porque su matriz de funciones está desactualizada.
- PR #9 (siete agentes cloud): cerrado sin merge; se recuperó su skill y configuración Copilot, ampliándolas a nueve perfiles.
- PR #10 (Automator): cerrado como experimento; la implementación vigente ya está en workflows actuales.

## Reglas para eliminar

Antes de eliminar ramas remotas:
1. Confirmar que `testing` contiene todos los nueve archivos `.github/agents/`, la skill cloud, nueve perfiles Claude y nueve TOML Codex.
2. Confirmar CI y Automator SUCCESS en el HEAD actual de `testing`, no solo en el HEAD anterior al merge del PR #12.
3. Confirmar que el diff de cada rama que se retira no revela cambios únicos no rescatados.
4. Eliminar únicamente las 21 ramas marcadas RETIRAR. Mantener `testing` y `alerta-ec`.
5. No borrar tags ni GitHub Releases.

**Limitación de ejecución:** la integración GitHub disponible en esta sesión permite leer, crear y actualizar refs/archivos/PRs, pero no expone una operación para borrar refs de ramas. La eliminación remota debe ejecutarse desde Termux/Fish con `git push origin --delete`; no se debe afirmar que las ramas ya están borradas hasta comprobar el resultado en GitHub.

## Próxima acción

Esperar CI/Automator del HEAD final de `testing`. Después ejecutar la limpieza remota de las 21 ramas indicadas, comprobar que solo queden `testing` y `alerta-ec`, y registrar fecha/hora y resultado. La promoción a `alerta-ec` y la OTA 0.1.38/code 140 son tareas posteriores, separadas de esta limpieza.
