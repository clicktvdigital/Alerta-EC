# Instrucciones del proyecto

## Idioma de comunicación

- Responde al usuario exclusivamente en español claro durante toda la sesión.
- Redacta en español los avances, explicaciones, preguntas, advertencias, resúmenes e informes.
- Conserva en inglés únicamente nombres técnicos, rutas, comandos, APIs, identificadores, errores literales y texto de código cuando sea necesario.

## 🧭 Política de ramas y continuidad

- Solo se mantienen dos ramas permanentes: `testing` y `alerta-ec`.
- `testing` es la única rama de trabajo: integración, agentes, skills, documentación, correcciones y pruebas.
- `alerta-ec` es la rama estable. Solo recibe promociones desde `testing` después de aprobar CI, Android Automator, firma, cuatro APK y pruebas físicas requeridas.
- No crear ramas por agentes, skills, pruebas, automatizadores, versiones ni tareas. No mantener ramas `feature/*`, `docs/*`, `wip/*`, `release/*` ni `claude/*`.
- Las versiones se conservan mediante tags y GitHub Releases; las evidencias de pruebas son artefactos de Actions.
- Toda sesión comienza leyendo `docs/CONTINUAR_AQUI.md`, `COORDINACION_MULTIAGENTE.md` y este archivo. Continuar desde el último HEAD y pendiente documentado.

## Conservación y seguridad

- Antes de modificar archivos, revisa el estado Git y conserva todos los cambios locales existentes.
- No ejecutes commit, push, merge, tags, publicaciones ni Releases sin autorización expresa.
- No cambies `applicationId`, la firma de producción ni las credenciales sin autorización explícita.

## Arquitectura y validación

- La aplicación Release usa `com.clicktvdigital.alertaec`; las variantes TV y teléfono comparten el mismo package y certificado de producción.
- `MainActivity`/`HomeFragment` coordinan `MainAdapter`; `HourlyViewHolder` y `DailyViewHolder` presentan los bloques meteorológicos mediante sus adaptadores de tendencias.
- `DetailsScreen` y `DetailScreen` gestionan el selector de variables meteorológicas; `SupportSection` es compartido por teléfono, TV y Acerca de.
- OTA se concentra en `ReleaseService`, `Release` y `AppUpdateInstaller`; notificaciones/widgets se encuentran en `remoteviews` y los servicios de voz en `alertaec`.

## Roles especializados (9 perfiles)

Los perfiles cubren arquitectura, UI/UX, Android TV, móvil, QA, meteorología/mapas, seguridad/release, datos territoriales y rendimiento/confiabilidad.

## Roles multiagente (9 perfiles)

Las revisiones se delegan con alcances disjuntos; el integrador aplica cambios secuenciales. Los nueve perfiles deben permanecer sincronizados en `.claude/agents/`, `.codex/agents/` y, cuando se use GitHub Copilot cloud, `.github/agents/`.

1. Android Architect: arquitectura, Kotlin, Compose/Views, persistencia y compatibilidad.
2. UI/UX Design Engineer: jerarquía visual, accesibilidad, legibilidad y adaptación.
3. Android TV Specialist: D-pad, foco, scroll, mando y ARMv7.
4. Mobile Specialist: táctil, widgets, notificaciones y ARM64/ARMv7.
5. QA Android: pruebas, capturas, logs, ANR y regresión.
6. Weather and Maps Specialist: proveedores, INAMHI, MapLibre y capas.
7. Security and Release Auditor: package, firma, SHA-256, ABI, OTA y workflows.
8. Data and Territorial Specialist: fuentes, cobertura, licencias y datos geográficos de Ecuador.
9. Performance and Reliability Specialist: rendimiento, memoria, batería, inicio y estabilidad.

No se permite que dos agentes editen simultáneamente el mismo archivo. Los perfiles deterministas no son agentes LLM: registrar qué perfiles, skills y validaciones se ejecutaron realmente.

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


## Ejecución autónoma de los nueve perfiles

Para cada auditoría, mejora o preparación de actualización, leer `COORDINACION_MULTIAGENTE.md` y ejecutar `.agents/skills/alerta-ec-multiagent/SKILL.md`. Usar `fish scripts/alerta-ec-multiagent.fish` o `python3 scripts/alerta_ec_autonomous.py`. El motor ejecuta nueve perfiles deterministas con los alcances de `.claude/agents/`, sin requerir Codex, Claude ni credenciales externas. Cada perfil lee su definición y carga los skills disponibles, registrando los ausentes.

Graphify y JCodeMunch se ejecutan cuando estén instalados; si faltan, el motor registra WARN y continúa con auditorías estáticas y validaciones locales. No se deben presentar estos perfiles como agentes LLM. El diagnóstico no modifica código. El integrador aplica cambios de forma secuencial y con pruebas. Android Automator cloud se ejecuta mediante `.github/workflows/android-automator.yml`; la skill `.agents/skills/android-release-automator/SKILL.md` coordina la puerta de calidad. Android Automator ADB se usa para pruebas físicas con un serial explícito. No instalar ni modificar dispositivos sin autorización expresa.


## Continuidad obligatoria entre ChatGPT, Claude y Codex

ALERTA EC es un trabajo continuo, no un proyecto que se vuelve a iniciar en cada sesión. Antes de analizar o modificar código, Claude y Codex deben:

1. Leer `docs/CONTINUAR_AQUI.md`, `COORDINACION_MULTIAGENTE.md` y este archivo.
2. Identificar rama, HEAD, cambios sin commit, últimos commits y PR abierto. No cambiar de rama, hacer reset, limpiar archivos, reclonar ni descartar cambios sin autorización.
3. Leer el último bloque de continuidad y revisar el estado real de CI/Automator asociado al commit actual. No asumir que un estado histórico sigue vigente.
4. Continuar desde los pendientes abiertos y las decisiones ya tomadas. No repetir auditorías, instalaciones, builds o cambios que ya tengan evidencia válida.
5. Consultar Graphify/JCodeMunch antes de explorar código cuando estén disponibles. Activar solo los skills relacionados y registrar cuáles se leyeron y cuáles se ejecutaron.
6. Antes de editar, definir archivos afectados, riesgos, pruebas y criterios de aceptación. Mantener los alcances de los nueve perfiles sin pisar archivos de otro especialista.
7. Integrar cambios pequeños y relacionados en un solo commit.
8. Al terminar, actualizar `docs/CONTINUAR_AQUI.md` con commit, archivos, decisiones, pruebas, resultados reales, runs de CI, fallos pendientes y el siguiente paso exacto.

**Regla de oro:** no pedir al usuario que repita contexto que ya está en los documentos o en Git. Buscar primero en el repositorio, PR, bitácora y evidencias. Nunca declarar que una mejora, prueba, agente o instalación se completó sin evidencia.
