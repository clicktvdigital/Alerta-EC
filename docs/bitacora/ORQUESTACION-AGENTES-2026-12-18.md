# Bitácora de automatización integral — ALERTA EC

Fecha: 18-12-2026
Rama de integración: `testing`
Rama estable: `alerta-ec`

## Diagnóstico de la automatización existente

1. La verificación continua y Android Release Automator se disparaban directamente por el mismo push y pull request. Ambos repetían pruebas JVM y compilación, creando trabajo duplicado y consumo concurrente de runners.
2. Al convertir ambos workflows en reutilizables, su expresión de concurrencia basada solo en `github.workflow` podía colisionar porque los dos heredaban el nombre del workflow llamador. Se requieren grupos separados por función.
3. El workflow Android Automator incluye firma de producción y secretos. No debe ejecutarse desde pull requests, especialmente los que proceden de forks o código no confiable.
4. La skill `alerta-ec-multiagent` decía trabajar siempre en `alerta-ec`, mientras AGENTS.md y COORDINACION_MULTIAGENTE.md establecen `testing` como rama única de integración. Se corrige la contradicción.
5. Los nueve perfiles ejecutados por `scripts/alerta_ec_autonomous.py` son perfiles de auditoría determinista. No son nueve agentes LLM autónomos ni realizan cambios de código por sí solos. Los agentes Copilot/Claude/Codex son definiciones disponibles, pero su ejecución debe comprobarse por separado.

## Correcciones aplicadas en este cambio

- Se crea `.github/workflows/alerta-ec-pipeline.yml` como orquestador principal.
- El pipeline ejecuta primero CI: validadores, nueve perfiles deterministas, pruebas JVM, compilación Kotlin Release y APK Debug.
- Solo si CI termina correctamente, y el evento es un push a una rama del repositorio, ejecuta Android Release Automator.
- Los pull requests ejecutan CI, pero no reciben secretos de firma ni ejecutan el workflow que construye APK firmado.
- CI y Android Automator pasan a aceptar `workflow_call` y mantienen ejecución manual individual.
- El test JVM de Android Automator se reserva para ejecución manual directa; cuando se llama desde el pipeline, CI ya lo ejecutó y se evita repetirlo.
- Se separan los grupos de concurrencia de CI, Automator y pipeline para impedir cancelaciones cruzadas.
- Se alinean las skills `alerta-ec-multiagent` y `android-release-automator` con la política de ramas de AGENTS.md.

## Límites que no deben ocultarse

- Los nueve perfiles deterministas revisan estructura y señales estáticas; no reparan código automáticamente ni sustituyen agentes LLM.
- GitHub-hosted Android Emulator no valida Samsung, Android TV ni TV Box ARMv7 físicos.
- La publicación Release/OTA y la instalación física siguen requiriendo aprobación expresa.
- El workflow no debe declarar que una prueba pasó si se omitió, quedó bloqueada o no produjo evidencia.

## Validación de este cambio

Estado al registrar la modificación: pendiente de ejecución del nuevo pipeline después del commit.
Criterios: YAML aceptado por GitHub Actions; CI exitoso; Android Automator ejecutado solo después de CI y sobre el mismo SHA; artefactos de auditoría y UIAutomator presentes; ninguna publicación OTA automática.

## Errores históricos relacionados

- OTA run `50355975790`: fallo al comprobar la publicación de pruebas desde la rama `alerta-ec` y SHA `af9ea385f8`; no se debe mezclar con CI de `testing` ni seleccionar runs de otra rama/SHA. La causa y corrección final de ese flujo OTA requieren validar el workflow de publicación por separado.
- Ejecuciones simultáneas/canceladas de CI y Automator: la nueva orquestación secuencial elimina los disparadores push/PR duplicados de los workflows reutilizables.
