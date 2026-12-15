# ALERTA EC — Auditoría maestra

## Entorno

| Herramienta | Estado |
|---|---|
| Python | APROBADO: 3.14.10 |
| Node/npm | APROBADO: Node v24.23.0; npx skills 1.11.0 |
| Codex CLI | APROBADO: 0.174.0 |
| Graphify | APROBADO: 0.9.108; extracción code-only completada |
| GitHub CLI, ADB, Gradle | Disponibles |
| uv | BLOQUEADO: instalación pip en Termux falló en maturin por Android API level no determinado |
| Android SDK local | BLOQUEADO: no se encontró SDK/local.properties |

## Skills y agentes

- Graphify instalado en .codex/skills/graphify y registrado en AGENTS.md.
- emil-design-eng instalado en .agents/skills/emil-design-eng; Gen/Socket Safe y riesgo Snyk medio.
- prototype ya existía; no se duplicó.
- Se usaron subagentes nativos para arquitectura, TV y QA con alcances de lectura disjuntos.
- Los roles permanentes quedaron documentados en AGENTS.md sin modificar ~/.codex/config.toml.

## Correcciones locales

- SupportSection: eliminado Box blanco/borde negro de Pichincha; recurso transparente original; límites de escala y altura TV/teléfono.
- DetailScreen: TAG_FEELS_LIKE aparece si hay datos válidos; etiqueta Sensación térmica; TAG_SUN_MOON se presenta como Luz solar.
- HourlyTrendDisplay y DailyTrendDisplay: Temperatura se etiqueta como Temperatura.
- HourlyViewHolder y DailyViewHolder: contentDescription y foco explícito en botones dinámicos.
- MainActivity: conectado el despacho D-pad/BACK al router de HomeFragment; FitTabletRecyclerView ahora intenta desplazamiento horizontal en los extremos y TvListFocus devuelve el resultado real de requestFocus().
- Añadidos HourlyTrendDisplayTest y DetailScreenTest.

## Validación

- Graphify extraction: APROBADA.
- git diff --check: ejecutado sin errores antes de la documentación final.
- Módulo alerta-ec-jvm-validation: APROBADO, BUILD SUCCESSFUL.
- JVM/Android tests: BLOQUEADOS por SDK location not found.
- Compilación Release local: BLOQUEADA por ausencia del Android SDK.
- APK nueva: no generada, instalada ni publicada.
- Pruebas físicas nuevas sobre el código corregido: PENDIENTES por falta de APK actualizada.
- Evidencia 0.1.33 previa conservada en artifacts/phase-10-13-evidence/, separada por dispositivo.

## Riesgos pendientes

1. Confirmar compilación Kotlin de los cambios.
2. Confirmar dimensiones reales de logos en teléfono y TV.
3. Confirmar selector, overflow y retorno D-pad en Skyworth.
4. Confirmar selector y desplazamiento táctil en Samsung.
5. Ejecutar TTS, reportes, OTA y logcat sobre APK corregida.

## Recomendación

No publicar ni incrementar versión. El cambio está preparado localmente, pero la aceptación queda BLOQUEADA hasta compilar una APK candidata en un runner Android autorizado y verificar package, firma, ABI y SHA-256 antes de instalarla.
