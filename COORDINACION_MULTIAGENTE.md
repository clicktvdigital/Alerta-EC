# ALERTA EC — Coordinación multiagente obligatoria

## Política obligatoria de dos ramas

- `testing`: única rama de desarrollo, integración, agentes, skills, documentación y pruebas.
- `alerta-ec`: única rama estable. Recibe promociones desde `testing` solo tras aprobar todas las puertas de calidad.
- No mantener ramas por agente, skill, prueba, automatizador, tarea o versión.
- Las versiones históricas se conservan mediante tags y GitHub Releases, no con ramas `release/*`.
- No crear ramas `feature/*`, `docs/*`, `wip/*`, `claude/*` ni `setup/*`.
- CI y Automator producen artefactos temporales en Actions; no requieren ramas permanentes.

## Objetivo
Ejecutar los nueve perfiles especializados en cada ciclo de mejora, con skills concretos, contexto compartido de Graphify y jCodeMunch, y un único integrador responsable de resolver conflictos. No crear ramas de desarrollo paralelas ni aplicaciones duplicadas.

## Perfiles obligatorios
1. Android Architect — `.claude/agents/android-architect.md` / `.codex/agents/android-architect.toml`.
2. UI/UX Design Engineer — `.claude/agents/ui-ux-engineer.md` / `.codex/agents/ui-ux-engineer.toml`.
3. Android TV Specialist — `.claude/agents/android-tv-specialist.md` / `.codex/agents/android-tv-specialist.toml`.
4. Mobile Specialist — `.claude/agents/mobile-specialist.md` / `.codex/agents/mobile-specialist.toml`.
5. QA Android — `.claude/agents/qa-engineer.md` / `.codex/agents/qa-engineer.toml`.
6. Weather and Maps Specialist — `.claude/agents/weather-maps-specialist.md` / `.codex/agents/weather-maps-specialist.toml`.
7. Security and Release Auditor — `.claude/agents/security-release-auditor.md`.
8. Data and Territorial Specialist — `.claude/agents/data-territorial-specialist.md`.
9. Performance and Reliability Specialist — `.claude/agents/performance-reliability-specialist.md`.

## Skills
Los skills del proyecto se conservan en `.agents/skills/`. Cada agente declara los skills directamente relacionados con su especialidad y debe abrir el SKILL.md de cada uno antes de trabajar. No cargar cientos de documentos irrelevantes en cada contexto: activar los skills aplicables al alcance y registrar cuáles se ejecutaron. El skill `android-automator` es transversal a TV, móvil y QA.

## 🔄 Secuencia obligatoria
1. Verificar `git status --short --branch`; nunca descartar cambios locales.
2. Actualizar Graphify. Si `graphify-out/graph.json` existe, ejecutar `graphify update .`; si no existe, ejecutar `graphify . --no-viz`.
3. Indexar el repositorio con `jcodemunch-mcp index .` y comprobarlo con `jcodemunch-mcp list`.
4. Hacer una consulta Graphify de arquitectura y una consulta JCodeMunch de símbolos antes de abrir fuentes.
5. Lanzar los nueve perfiles en paralelo. Sus alcances son disjuntos y su primera fase es de solo lectura.
6. El integrador consolida hallazgos, deduplica, prioriza P0-P3 y crea un plan. Ningún agente modifica el mismo archivo que otro.
7. Solo el integrador aplica cambios aprobados, de forma pequeña y secuencial. Cada cambio requiere prueba de regresión.
8. Ejecutar Graphify update e indexación incremental JCodeMunch después de los cambios.
9. QA ejecuta tests, lint, compilaciones y validaciones disponibles. Security and Release Auditor verifica package, firma, ABI, SHA-256, OTA y workflows.
10. Ejecutar `.agents/skills/android-release-automator/SKILL.md` y `.github/workflows/android-automator.yml` antes de preparar una Release.
11. No publicar Release ni instalar APK automáticamente. La validación física de TV y móvil requiere dispositivos identificados y autorización de instalación.

## Ciclo obligatorio de corrección, no solo auditoría
Cada perfil especializado debe cerrar su intervención con una propuesta de corrección concreta: causa raíz, archivos y símbolos afectados, cambio recomendado, riesgo y prueba de regresión. No basta con enumerar hallazgos ni producir informes repetidos.

- Android Architect: corrige problemas de arquitectura, concurrencia, ciclo de vida y persistencia.
- UI/UX: propone y materializa mejoras de accesibilidad, navegación, foco, legibilidad y adaptación de pantalla.
- Android TV: corrige navegación D-pad, foco, scroll y compatibilidad de TV.
- Mobile: corrige interacción táctil, widgets, notificaciones y compatibilidad móvil.
- QA: añade pruebas de regresión, automatización y reproducción de fallos.
- Weather/Maps: corrige integración de proveedores, tiempos, capas, unidades y estados meteorológicos.
- Security/Release: corrige validaciones, permisos, manejo de datos, firma y flujo OTA sin tocar secretos.
- Data/Territorial: corrige cobertura, procedencia, licencias, unidades y representación geográfica.
- Performance/Reliability: corrige fugas, trabajo repetido, memoria, batería, latencia y recuperación de errores.

Los perfiles deterministas disponibles no son agentes LLM y no editan código por sí solos. El integrador es quien aplica los cambios en el repositorio, pero debe hacerlo usando las correcciones propuestas por cada especialidad, no limitarse a recopilar auditorías. Un hallazgo confirmado debe terminar en una corrección y prueba, o quedar marcado con una causa concreta que impida corregirlo (servicio externo, permisos, dispositivo físico o decisión de producto). No se declara cerrado por el mero hecho de documentarlo.

## Ejecución autónoma sin proveedores LLM
Los nueve roles se ejecutan como perfiles de auditoría determinista mediante `scripts/alerta_ec_autonomous.py`, invocado por `fish scripts/alerta-ec-multiagent.fish`. No requieren Claude Code, Codex CLI, API keys ni autenticación de terceros. Cada perfil lee su definición de `.claude/agents/`, carga los skills declarados que estén disponibles y genera un informe individual con evidencias y límites.

Graphify y JCodeMunch son analizadores opcionales, no agentes LLM. Si faltan o fallan, se registra WARN y continúa el análisis estático y las validaciones disponibles. Los perfiles deterministas no deben presentarse como agentes LLM ni como sustitutos de revisión humana. La ausencia de un skill se informa, pero no bloquea los otros perfiles.

El motor no modifica código de producción por sí solo, no ejecuta ADB físico, no instala APK, no cambia package/firma/secretos/versionCode y no publica Releases. Las pruebas físicas se ejecutan por separado con ADB y un serial explícito. La compilación y el APK de prueba se obtienen mediante GitHub Actions.


## Límite verificado de la configuración actual
- En esta rama hay **9 definiciones versionadas** en `.claude/agents/`, 9 roles en `scripts/alerta_ec_autonomous.py` y 9 informes deterministas en cada ejecución.
- Estos nueve perfiles son auditorías deterministas locales, no nueve procesos LLM autónomos. Los agentes LLM de Claude/Codex son una capa distinta y requieren evidencia de ejecución.
- Los perfiles del script no son procesos LLM autónomos: revisan estructura, cargan archivos de skills y ejecutan comprobaciones estáticas. Leer un archivo SKILL.md no equivale a ejecutar todo el procedimiento del skill.
- Ningún perfil estático garantiza detectar errores de compilación semánticos. La puerta obligatoria para Kotlin es el validador global + compilación/tests en GitHub Actions.


## Continuidad de sesión compartida (obligatoria)

Claude, Codex, ChatGPT y Termux/Fish comparten el historial técnico versionado. No se inicia una tarea desde cero al cambiar de herramienta.

- Punto de entrada único: `docs/CONTINUAR_AQUI.md`.
- Leer también `AGENTS.md` y esta coordinación antes de actuar.
- Confirmar rama, HEAD, estado Git, PR y workflows del commit actual antes de editar.
- Conservar archivos sin seguimiento y cambios locales; nunca ejecutar `reset --hard`, `clean -fd`, checkout destructivo o reclonado como solución automática.
- Retomar primero el siguiente paso exacto documentado, evitando repetir tareas ya validadas.
- Actualizar la bitácora al cerrar cada bloque de trabajo, con evidencia y estado pendiente.
- Los perfiles de Claude, Codex y GitHub Copilot deben permanecer sincronizados: nueve definiciones por entorno con los mismos nombres y límites. Los nueve roles también deben figurar en `.github/agents/` cuando esa integración esté habilitada.
