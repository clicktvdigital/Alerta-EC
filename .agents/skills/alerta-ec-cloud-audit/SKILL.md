---
name: alerta-ec-cloud-audit
description: Audita ALERTA EC en GitHub Copilot cloud con nueve perfiles especializados, Graphify/JCodeMunch cuando estén disponibles y validación reproducible.
---

# ALERTA EC Cloud Audit

Usar cuando se solicite auditar, mejorar, corregir o preparar una actualización desde GitHub Copilot cloud.

## Continuidad y ramas
1. Leer `AGENTS.md`, `COORDINACION_MULTIAGENTE.md`, `docs/CONTINUAR_AQUI.md` y `.agents/skills/alerta-ec-multiagent/SKILL.md`.
2. Mantener únicamente las ramas permanentes `testing` y `alerta-ec`. Trabajar y consolidar correcciones en `testing`; promover a `alerta-ec` solo tras aprobación de las puertas de calidad. No crear ramas por agente, skill o tarea.
3. Confirmar HEAD, estado Git, PRs y workflows. No descartar cambios.
4. Consultar Graphify y JCodeMunch si están instalados/configurados. Registrar WARN si no están disponibles; no instalar SDK/Gradle en el teléfono.

## Nueve perfiles
Delegar revisiones independientes a:
- android-architect
- ui-ux-engineer
- android-tv-specialist
- mobile-specialist
- qa-engineer
- weather-maps-specialist
- security-release-auditor
- data-territorial-specialist
- performance-reliability-specialist

Registrar ejecución real de cada perfil. Si no se pudo ejecutar, marcar BLOCKED; nunca simular resultados. Cada informe debe incluir rutas, símbolos, evidencia, severidad P0-P3, impacto, reproducción y prueba propuesta.

## Integración
1. Primera fase de solo lectura; consolidar y deduplicar hallazgos.
2. Un solo integrador aplica cambios secuenciales. No permitir ediciones concurrentes del mismo archivo.
3. Ejecutar pruebas enfocadas, validadores, CI y Android Automator sobre el mismo HEAD.
4. Actualizar Graphify/JCodeMunch al final si están disponibles.
5. Registrar resultados, artefactos, hashes, limitaciones y siguiente paso en la bitácora.

## Seguridad
- Nunca afirmar que Graphify, JCodeMunch, un agente o una prueba se ejecutó sin evidencia.
- Cloud ADB no demuestra acceso al Samsung o Android TV local. Sin dispositivo físico autorizado, marcar BLOCKED.
- No cambiar package, firma, keystore, secretos ni versionCode/versionName sin la etapa de versión aprobada.
- No publicar Release, tags ni OTA automáticamente.
- El resultado debe ser verificable y quedar documentado en el repositorio.
