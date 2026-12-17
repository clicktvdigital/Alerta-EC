# Instrucciones del proyecto

## Idioma de comunicación

- Responde al usuario exclusivamente en español claro durante toda la sesión.
- Redacta en español los avances, explicaciones, preguntas, advertencias, resúmenes e informes.
- Conserva en inglés únicamente nombres técnicos, rutas, comandos, APIs, identificadores, errores literales y texto de código cuando sea necesario.

## Conservación y seguridad

- Antes de modificar archivos, revisa el estado Git y conserva todos los cambios locales existentes.
- No ejecutes commit, push, merge, tags, publicaciones ni Releases sin autorización expresa.
- No cambies `applicationId`, la firma de producción ni las credenciales sin autorización explícita.

## Arquitectura y validación

- La aplicación Release usa `com.clicktvdigital.alertaec`; las variantes TV y teléfono comparten el mismo package y certificado de producción.
- `MainActivity`/`HomeFragment` coordinan `MainAdapter`; `HourlyViewHolder` y `DailyViewHolder` presentan los bloques meteorológicos mediante sus adaptadores de tendencias.
- `DetailsScreen` y `DetailScreen` gestionan el selector de variables meteorológicas; `SupportSection` es compartido por teléfono, TV y Acerca de.
- OTA se concentra en `ReleaseService`, `Release` y `AppUpdateInstaller`; notificaciones/widgets se encuentran en `remoteviews` y los servicios de voz en `alertaec`.

## Roles multiagente

Las revisiones se delegan únicamente con alcance disjunto y el agente principal integra los cambios:

1. Android Architect: arquitectura, Kotlin, Compose, Views, persistencia y compatibilidad.
2. UI/UX Design Engineer: jerarquía visual, accesibilidad, estados y adaptación; usa `.agents/skills/emil-design-eng`.
3. Android TV Specialist: D-pad, foco, scroll, overflow y compatibilidad armeabi-v7a.
4. Mobile Specialist: táctil, widgets, notificaciones y arm64-v8a.
5. QA Android: pruebas, capturas, logs, ANR y regresión.
6. Weather and Map Specialist: datos meteorológicos, INAMHI, MapLibre y capas.
7. Security and Release Auditor: package, firma, SHA-256, OTA, ABI y workflows.

No se permite que dos agentes editen simultáneamente el mismo archivo. Cada cambio debe ser pequeño, revisable y validado antes de integrar otro.

## Comandos de validación

- JVM: `./gradlew :app:testBasicDebugUnitTest --no-daemon`.
- Release local, si existe Android SDK: `./gradlew :app:assembleBasicRelease --no-daemon`.
- Verificación de cambios: `git diff --check`, `git status --short --branch` y revisión de `git diff`.
- Dispositivos físicos siempre con identificador explícito: `adb -s 192.168.100.11:5555` y `adb -s 192.168.100.166:5555`.
- No se declara aprobada una función que no haya sido ejecutada y observada. Si falta SDK, red, dispositivo o interacción visual, el estado es BLOQUEADA o PENDIENTE.

## Política de Release

No incrementar versión, publicar, instalar OTA ni ejecutar workflows de publicación durante una corrección visual. Antes de una Release se verifican package, versionCode/versionName, ABI, certificado, SHA-256, datos existentes y pruebas separadas de TV/teléfono. Nunca se modifican secretos, keystores ni applicationId.

## graphify

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.


## Ejecución multiagente obligatoria

Para cada solicitud de auditoría, mejora, corrección o preparación de actualización, leer `COORDINACION_MULTIAGENTE.md` y ejecutar `.agents/skills/alerta-ec-multiagent/SKILL.md`. Es obligatorio despachar en paralelo los siete agentes especializados de `.claude/agents/` o `.codex/agents/`; no reemplazarlos por un agente genérico ni dar por terminada la tarea si falta uno. Cada agente debe cargar los skills declarados en su configuración y registrar cuáles aplicó.

Antes de leer fuentes, consultar Graphify y JCodeMunch. El diagnóstico inicial es de solo lectura; el agente principal consolida resultados y asigna archivos disjuntos para la implementación. La fase queda incompleta si no hay siete informes verificables. Android Automator se usa para pruebas ADB/UIAutomator cuando exista un dispositivo autorizado; nunca instalar ni modificar dispositivos sin autorización expresa.
