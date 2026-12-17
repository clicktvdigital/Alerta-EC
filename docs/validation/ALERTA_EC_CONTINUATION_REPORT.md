# ALERTA EC — CONTINUACIÓN INTEGRAL: INFORME CONSOLIDADO

Fecha: 2026-12-15  
Rama: `validation/phase-10-4`  
HEAD previo: `8102ff6d7`  
Package: `com.clicktvdigital.alertaec`  
Release física auditada: `0.1.33` / `versionCode 135`

## Estado real reconstruido

Se revisaron `AGENTS.md`, Git, documentación de fases 10.8–10.17, arquitectura Graphify, informes cloud y evidencias locales. No existe documentación específica de Fase 10.18.

### Implementado

- Introducción ALERTA EC y botón `Omitir` en `MainActivity`/`AlertaEcVideoIntro`.
- Navegación TV en `MainActivity`/`HomeFragment`, tarjetas meteorológicas y selectores horario/diario.
- MapLibre mediante `MapActivity`/`MapFragment`, WMS INAMHI, leyendas y estados de capa.
- Reportes comunitarios, evidencias, notificaciones, TTS y providers de widgets.
- OTA interno mediante `ReleaseService`, `Release`, `AppUpdateDownloadWorker`, `AppUpdateInstaller`, Hilt, WorkManager y `FileProvider`.
- Release `com.clicktvdigital.alertaec`; Debug `com.clicktvdigital.alertaec.debug`.
- Icono adaptativo en `res_fork`, con foreground y zona segura; el arte original contiene el cóndor completo.

### Compilado e instalado previamente

- Workflow exclusivo de pruebas: `alerta-ec-release-test.yml`.
- Run aprobada: [49482528032](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49482528032).
- `BasicRelease`, APK `0.1.33`, `versionCode 135`.
- Certificado de producción SHA-256: `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- APK verificada anteriormente con SHA-256 individual y `SHA256SUMS.txt`.
- Instalación previa con `adb install -r` en los dos dispositivos, sin limpiar datos.

### Estado físico actual

- Skyworth explícito `192.168.100.11:5555`, modelo `SWTV-20SA`, ABI `armeabi-v7a`: `0.1.33/135`, firma token Android `29782d25`.
- Samsung explícito `192.168.100.166:5555`, modelo `SM-G990U2`, ABI `arm64-v8a`: `0.1.33/135`, firma token Android `29782d25`.
- `emulator-5554` fue excluido de todas las conclusiones físicas.
- No se desinstaló, instaló, actualizó, limpió ni publicó durante esta continuación.

## Correcciones locales aplicadas

### 1. Arranque Samsung: Home después de Omitir

Archivo: `app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt`.

Causa: `onCreate()` consultaba `validLocationList.value` inmediatamente después de iniciar una carga asíncrona. El valor inicial es vacío incluso con ubicaciones persistidas, por lo que `setManagementFragmentVisibility(true)` abría “Lugares” antes de que `MainActivityViewModel.init()` terminara.

Corrección: se eliminó únicamente la apertura automática de `ManagementFragment` basada en lista vacía transitoria. El Home queda como destino inicial y el acceso manual a “Lugares” permanece disponible.

Estado: **IMPLEMENTADA LOCALMENTE; COMPILACIÓN E INSTALACIÓN PENDIENTES**.

### 2. Permiso de instalación OTA

Archivo: `app/src/main/AndroidManifest.xml`.

Corrección: se declaró `android.permission.REQUEST_INSTALL_PACKAGES`, necesario para que `canRequestPackageInstalls()` y el instalador oficial funcionen cuando Android lo requiera.

Estado: **IMPLEMENTADA LOCALMENTE; VALIDACIÓN EN APK PENDIENTE**.

No se cambiaron package, certificado, keystore, secretos, workflows, versión ni datos.

## Auditoría funcional

| Área | Estado | Evidencia / causa |
|---|---|---|
| Introducción y Omitir | CORRECCIÓN LOCAL IMPLEMENTADA | Evidencia anterior `artifacts/phase-10-17-evidence/samsung/intro-omit-result.png` contradice la aprobación previa: mostraba “Lugares”. Requiere nueva APK. |
| D-pad Skyworth | PENDIENTE | Eventos enviados, pero no hubo evidencia concluyente de foco visual persistente en todos los controles. |
| Táctil Samsung | PARCIALMENTE PROBADO | `touch-scroll-2.png` y `hourly-overflow.png`; falta repetir después de la corrección. |
| Selectores meteorológicos | IMPLEMENTADOS / PARCIALMENTE PROBADOS | Horario y diario tienen variables en código; faltan pruebas visuales completas en ambas variantes. |
| Mapa Skyworth | PROBADO PARCIALMENTE | `map.png` muestra mapa, leyenda y zoom; `map-layers.png` muestra panel INAMHI y capas. |
| Mapa Samsung | PENDIENTE | La captura `samsung/map.png` fue excluida porque pertenecía a otra aplicación. |
| Datos INAMHI en runtime | BLOQUEADO/PARCIAL | El código usa WMS real y estados `NO_DATA/ERROR`, pero consultas GeoServer no quedaron verificadas en esta sesión. No se deben tratar paletas fallback como datos reales. |
| Día/noche y luna | IMPLEMENTADO ESTÁTICAMENTE | Hay `isDaylight`, amanecer/anochecer y fases; validación visual Release pendiente. |
| Icono adaptativo | IMPLEMENTADO ESTÁTICAMENTE | `ic_launcher_foreground.png` contiene alas completas y `ic_launcher_foreground_safe.xml` aplica zona segura 72%; validación visual en launcher Samsung pendiente. |
| Pagos | PENDIENTE DE REGRESIÓN | El validador histórico mantiene 2 fallos de Pichincha; no se ocultaron ni se modificaron en esta continuación. |
| Reportes | Skyworth PARCIALMENTE PROBADO / Samsung PENDIENTE | Formulario Skyworth abierto sin envío; Samsung requiere repetición controlada. |
| Notificaciones reales | PENDIENTE | Hay canales y jobs; no se generó alerta controlada. |
| TTS audible | PENDIENTE | Existe `AlertaEcEmergencyVoice`; no hubo reproducción audible verificable. |
| Widgets | PENDIENTE | Providers declarados; no se colocó instancia en launcher físico. |
| OTA | IMPLEMENTADO ESTÁTICAMENTE / BLOQUEADO EN RUNTIME | Validaciones de dominio, hash, package, certificado, versionCode y ABI presentes; no existe APK de prueba superior a 135 ni endpoint temporal autorizado. |

## OTA: riesgos confirmados

- `AppUpdateDownloadWorker` usa WorkManager, progreso y cancelación de trabajo único.
- `AppUpdateInstaller` valida dominio HTTPS permitido, tamaño, SHA-256, package, versionCode superior, certificado y ABI antes de `PackageInstaller`/intent oficial.
- La cancelación dentro del bucle de descarga no tiene comprobación explícita de `isStopped`; cancelación/reanudación siguen sin prueba runtime.
- El fallback de GitHub Releases no aporta el metadato completo requerido por el instalador y debe tratarse como no verificable para este OTA.
- El manifiesto oficial no se modificó y no se creó una Release temporal. No se generó APK superior a 135 porque el keystore original no está disponible localmente.

## Validadores ejecutados

- **APROBADA:** `python3 scripts/validate_alerta_ec.py` → `VALIDACION ALERTA EC: OK`.
- **FALLIDA PARCIAL:** `python3 scripts/test_alerta_ec_phase6.py` → `38/40`; fallos históricos relacionados con Pichincha: fondo blanco/contraste y marco negro controlado.
- **APROBADA:** `git diff --check`.
- **BLOQUEADA:** `:app:testBasicDebugUnitTest` y Lint local por falta de Android SDK/`local.properties` con `sdk.dir`.
- **PENDIENTE:** compilación cloud de estos dos cambios; no se hizo push ni se ejecutó workflow nuevo sin autorización explícita.
- **APROBADA PREVIA:** cloud `49482528032` para la APK anterior 0.1.33; no cubre los cambios locales actuales.

## Graphify y delegación

- Graphify se consultó antes de explorar código y se ejecutó `graphify update .` después de modificarlo.
- El grafo se reconstruyó con 13.119 nodos y 37.045 relaciones; Graphify advirtió extractores faltantes para JSON, Python, Bash y SQL.
- Las auditorías especializadas terminaron en modo lectura. No hubo modificaciones paralelas.
- La delegación se mantuvo con alcance disjunto; el agente principal integró los dos cambios locales y revisó el diff.

## Archivos modificados en esta continuación

- `app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt`
- `app/src/main/AndroidManifest.xml`
- `graphify-out/` fue actualizado por Graphify y debe revisarse antes de incluirlo en un commit.
- Evidencias e informes previos permanecen locales sin seguimiento; no se sobrescribieron.

## Próximo bloque seguro

1. Revisar el diff final y decidir si `graphify-out` debe incluirse en el commit según la política del repositorio.
2. Ejecutar el workflow exclusivo de pruebas en una rama/commit autorizado, nunca uno de publicación.
3. Verificar package, versión, firma, certificado SHA-256, ABI y hash de APK.
4. Instalar únicamente la candidata verificada con `adb install -r` en las dos IP explícitas.
5. Repetir Samsung `Omitir → Home`, mapa/capas e icono; repetir Skyworth D-pad/foco.
6. Mantener OTA, TTS, notificaciones, widgets y prueba superior a 135 como PENDIENTES/BLOQUEADOS hasta ejecutarlos.

## Recomendación

**No publicar ni declarar lista la aplicación.** La causa del arranque hacia “Lugares” está corregida localmente y el permiso OTA está declarado, pero aún falta compilar, instalar y observar la candidata en ambos dispositivos. Las demás funciones críticas tienen implementación parcial o evidencia incompleta.

## CONTINUIDAD - FASE 10.36.5
Ultima version compilada y probada: 0.1.35, versionCode 137.
GitHub Actions exitoso: 49937365514.
Commit base: d3dd16ff962e0238124c3de59f4c2c54297e28b5.
Actualizacion firmada instalada correctamente en Samsung SM-G990U2 y Skyworth SWTV-20SA.
TV: 4795 frames, 17.02 por ciento de jank; requiere nueva medicion controlada.
Version objetivo: 0.1.36, versionCode 138.

### Cambios locales aplicados, pendientes de compilacion
- MainActivity: separar navegacion remota de navegacion movil.
- RootSettingsScreen: solicitud inicial de foco exclusiva para TV.
- TvListFocus: restricciones TV, limpieza de referencias y borde sin animacion.
- Permitir propagacion del DPAD cuando no encuentra otro elemento.

### Fallas y mejoras pendientes
- Revisar foco de Settings, About, Privacy, Details, Home y mapas.
- Verificar todos los bloques y subbloques mediante DPAD.
- Recuperar indicadores horarios y diarios y menus de tres puntos.
- Mantener indicadores principales visibles y secundarios en overflow.
- Revisar pronostico vertical: Open-Meteo solicita 16 dias; calidad del aire solicita 7.
- Recomendaciones individuales por hora y dia, tres o cuatro lineas independientes.
- Categorias de vestimenta, accesorios, conduccion y seguridad con colores accesibles.
- Revisar lluvia con probabilidad muy baja y acumulacion contradictoria.
- Separar probabilidad, intensidad y gravedad meteorologica.
- Avisos preventivos aproximadamente tres horas y una hora antes, sujetos a evidencia.
- Actualizar o retirar pronosticos descartados y evitar avisos repetidos.
- Verificar desfase temporal de precipitacion Open-Meteo.
- Integrar observaciones de estaciones cercanas y evaluar calidad de datos.
- Revisar NOAA, INAMHI, satelites, mapas, Supabase, alertas, ubicacion y OTA.
- Compilar en GitHub Actions y probar dispositivos fisicos antes de publicar.

### Investigacion futura
- Consultar docs/alertaec/MASTER_PLAN.md.
- No confundir fuentes candidatas con integraciones implementadas.
- No afirmar precision meteorologica sin validacion con observaciones.

### Siguiente tarea tecnica
Revisar AlertaEcWeatherAdapter, AlertaEcNotificationPolicy, AlertaEcForecastEpisodePolicy, OpenMeteoService y pruebas existentes para corregir falsas alertas.
