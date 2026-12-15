# ALERTA EC — Auditoría multiagente y correcciones

Fecha: 2026-12-15  
Rama: validation/phase-10-4  
Base: 48df17015  
Release de referencia: 0.1.33 / 135

## Herramientas y habilidades

- Python 3.14.10, Node v24.23.0, npx skills 1.11.0 y Codex CLI 0.174.0: disponibles.
- Graphify 0.9.108: instalado en .codex/skills/graphify; registro de proyecto y hook conservados en AGENTS.md.
- Graphify code-only: 1.652 archivos, 13.086 nodos y 37.421 relaciones después de la actualización.
- emil-design-eng: instalado en .agents/skills/emil-design-eng. El instalador reportó Gen/Socket Safe y riesgo medio de Snyk.
- prototype: ya estaba instalado; no se duplicó.
- uv: BLOQUEADO; se intentó instalar con pip en Termux, pero el build Rust/maturin falló al no poder determinar Android API level. Graphify ya estaba operativo.
- Android SDK local: no disponible.

## Agentes configurados y coordinación

Se usaron agentes nativos con alcances sin solapamiento:

1. Android Architect: trazó MainActivity, HomeFragment, MainAdapter, detalles, soporte, OTA y Release.
2. UI/UX Design Engineer: aplicó los criterios de emil-design-eng a escala, proporción y legibilidad de logos.
3. Android TV Specialist: auditó foco, D-pad, overflow, scroll y retorno.
4. Mobile Specialist: se mantuvo como revisión pendiente de APK corregida en Samsung.
5. QA Android: revisó pruebas existentes y añadió cobertura de selectores.
6. Weather and Map Specialist: arquitectura meteorológica documentada; validación física pendiente.
7. Security and Release Auditor: verificó que no se alteraran package, firma, secretos o versión.

Las tareas de arquitectura, TV y QA fueron de solo lectura; el agente principal integró los cambios. No se modificó ~/.codex/config.toml.

## Mapa de arquitectura

El mapa completo está en docs/architecture/ALERTA_EC_ARCHITECTURE.md. La ruta activa es:

MainActivity → HomeFragment → MainAdapter → HourlyViewHolder/DailyViewHolder → HourlyTrendAdapter/DailyTrendAdapter.

DetailsActivity → DetailsScreen → DetailScreen.toDetailScreenList().

DonationsViewHolder/AboutScreen → SupportSection → PaymentBrand.

ReleaseService/AppUpdateInstaller y Notifications/Widgets/AlertVoice permanecen separados de la UI principal.

## Problemas encontrados y causa

| Problema | Causa | Estado |
|---|---|---|
| Pichincha con recuadro blanco | PaymentBrand envolvía el logo en Box blanco y borde negro | Corregido localmente |
| PayPhone/Binance pequeños | Área común fija de 88dp y falta de límites por marca | Corregido localmente con escala adaptativa |
| Sensación térmica ausente | TAG_FEELS_LIKE estaba forzado a false | Corregido con filtro por datos válidos |
| Temperatura rotulada como Condiciones | TAG_TEMPERATURE reutilizaba R.string.conditions | Corregido en selectores diario y horario |
| D-pad personalizado no activo | MainActivity nunca llamaba handleRemoteKey/handleRemoteBack | Corregido conectando dispatchKeyEvent |
| Foco falso | TvListFocus ignoraba el Boolean de requestFocus | Corregido |
| Extremos horizontales inaccesibles | FitTabletRecyclerView consumía LEFT/RIGHT sin desplazamiento | Corregido con desplazamiento de respaldo |

## Archivos modificados

- AGENTS.md.
- app/src/main/kotlin/org/breezyweather/ui/support/SupportSection.kt.
- app/src/main/kotlin/org/breezyweather/common/options/appearance/DetailScreen.kt.
- app/src/main/kotlin/org/breezyweather/common/options/appearance/HourlyTrendDisplay.kt.
- app/src/main/kotlin/org/breezyweather/common/options/appearance/DailyTrendDisplay.kt.
- app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/HourlyViewHolder.kt.
- app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/DailyViewHolder.kt.
- app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt.
- app/src/main/kotlin/org/breezyweather/ui/common/widgets/TvListFocus.kt.
- app/src/main/kotlin/org/breezyweather/ui/main/widgets/FitTabletRecyclerView.kt.
- app/src/test/kotlin/org/breezyweather/option/appearance/HourlyTrendDisplayTest.kt.
- app/src/test/kotlin/org/breezyweather/option/appearance/DetailScreenTest.kt.
- Documentación Graphify y auditorías en docs/.

## Pruebas y resultados

- Graphify extraction/update: APROBADA.
- Módulo alerta-ec-jvm-validation: APROBADA, BUILD SUCCESSFUL.
- git diff --check: APROBADA en la última ejecución.
- Gradle Android tests: BLOQUEADA por SDK location not found.
- Compilación BasicRelease local: BLOQUEADA por ausencia de Android SDK.
- Nueva APK: no generada ni instalada.
- Validación visual del código corregido en Skyworth/Samsung: PENDIENTE porque los dispositivos todavía tienen la APK 0.1.33 anterior.
- Evidencia visual anterior: artifacts/phase-10-13-evidence/.

## Dispositivos

- Skyworth 192.168.100.11:5555: identificado previamente, Release 0.1.33 instalada; no se actualizó.
- Samsung 192.168.100.166:5555: identificado previamente, Release 0.1.33 instalada; no se actualizó.
- emulator-5554: excluido.

## Recomendación

No publicar y no incrementar versión. Las correcciones están implementadas localmente, pero no deben declararse visualmente aprobadas hasta compilar una APK candidata en un runner con Android SDK, verificar package/firma/ABI/SHA-256 y probarla con ADB explícito en ambos dispositivos.
