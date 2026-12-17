---
name: alerta-ec-multiagent
description: Coordina obligatoriamente los siete agentes de ALERTA EC con sus skills, Graphify, JCodeMunch y Android Automator para cada ciclo de mejora.
---

# ALERTA EC Multiagent Orchestrator

Cuando el usuario solicite auditar, mejorar, corregir o preparar una actualización de ALERTA EC, coordina los siete agentes definidos en `COORDINACION_MULTIAGENTE.md`.

1. Lee `AGENTS.md`, `CONTINUAR_AQUI.md` y `COORDINACION_MULTIAGENTE.md`.
   - Trabaja siempre en la rama canónica `alerta-ec`; no crees ramas separadas para agentes, skills, pruebas ni automatizadores.
   - Las pruebas de CI producen artefactos; las Releases se marcan con tags, no con una rama permanente.
2. Comprueba el estado Git y preserva cambios locales.
3. Ejecuta Graphify antes de leer fuentes: `graphify query "arquitectura y flujos principales de ALERTA EC"`. Si el grafo falta, construye con `graphify . --no-viz`; si existe pero está desactualizado, `graphify update .`.
4. Usa JCodeMunch para indexar y localizar símbolos: `jcodemunch-mcp index .`, `jcodemunch-mcp list`, y búsquedas por símbolo antes de abrir archivos.
5. En Codex, usa la configuración de proyecto `.codex/config.toml` (multiagente habilitado y concurrencia para siete subagentes). En Claude Code, usa los siete archivos de `.claude/agents/`. Lanza en paralelo los siete subagentes personalizados: `android-architect`, `ui-ux-engineer`, `android-tv-specialist`, `mobile-specialist`, `qa-engineer`, `weather-maps-specialist`, `security-release-auditor`. No sustituyas ninguno por un agente genérico.
6. Pide a cada agente que cargue los skills declarados en su archivo y que respete su alcance exclusivo. La fase de diagnóstico es de solo lectura.
7. Espera a los siete resultados. Si falta uno, el ciclo queda incompleto.
8. Consolida hallazgos por severidad, evidencia y archivos afectados. Deduplica y resuelve contradicciones con Graphify/JCodeMunch.
9. El agente principal prepara el plan de cambios y asigna cada archivo a un solo implementador. No permitas ediciones concurrentes del mismo archivo.
10. Ejecuta pruebas después de cada grupo de cambios; actualiza Graphify y JCodeMunch al final.
11. Usa `android-release-automator` y el workflow cloud para pruebas reproducibles. Usa `android-automator` para evidencia ADB/UIAutomator en TV y móvil cuando haya dispositivos autorizados. Si no hay dispositivo, registra BLOCKED.
12. No cambies package, firma, keystore, secretos ni versionCode; no publiques ni instales Release sin autorización expresa.

Entrega una tabla con los siete agentes, skills efectivamente cargados, archivos/símbolos revisados, hallazgos, pruebas y estado. Nunca afirmes que un agente o skill trabajó si no existe evidencia de ejecución.
