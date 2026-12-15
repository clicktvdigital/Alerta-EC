# ALERTA EC — Informe de Fase 10

Fecha: 2026-12-15  
Ruta: `/data/data/com.termux/files/home/Alerta-EC`  
Rama: `alerta-ec`  
ApplicationId: `com.clicktvdigital.alertaec`

## 1. Resumen ejecutivo

Se realizó una auditoría integral sobre el estado acumulado de las fases 1–9.1, sin sobrescribir cambios locales. Se revisaron código Kotlin/Java, Compose, RecyclerView, recursos, manifest, Supabase local, scripts, workflows, landing, notificaciones, widgets, iconos, navegación y pruebas.

Resultado: **NO LISTA PARA RELEASE**. La validación estática y de recursos es satisfactoria, pero la compilación Android, las pruebas JVM completas, Lint, la prueba funcional de una APK nueva y la validación multidispositivo de las correcciones siguen **BLOQUEADAS** por falta de Android SDK 37/android.jar y porque no se ha instalado una APK nueva.

No se realizaron commit, push, tags, Releases, despliegues, instalaciones, desinstalaciones ni cambios remotos.

## 2. Respaldo y estado Git

Estado inicial comprobado en rama `alerta-ec`. Los dos workflows de publicación ya modificados fueron conservados.

Respaldo incremental previo a esta fase:

`build/alerta-ec-phase10-preaudit/phase10-files-before.tar.gz`  
SHA-256: `702312ea0e8d5bf5cebc98f3cba337c491cb86414113a9aa5e36b8a88fdcd855`

El árbol sigue sucio por cambios acumulados anteriores, además de los cambios de Fase 9.1 y este informe. `git diff --check` quedó sin errores.

## 3. Inventario auditado

- `app`, `buildSrc`, `domain`, `maps-utils`, `ui-weather-view`, `weather-unit`.
- 425 recursos XML parseados correctamente.
- 60 archivos de pruebas en `app/src/test`; no existe `app/src/androidTest`.
- Home, ViewModel, MainAdapter, ViewHolders, layout manager, RecyclerView y foco TV.
- Compose: Acerca de, soporte, emergencias, formularios, tarjetas de meteorología y controles neón.
- Mapas MapLibre/INAMHI, navegación y retorno BACK.
- Notificaciones `NotificationCompat`, `RemoteViews`, widgets e iconos adaptativos.
- Manifest, permisos, FileProvider, proveedores y componentes exportados.
- Comunidad, formularios, adjuntos, RLS y migración local `report_flags`.
- Scripts Bash/Fish/Python, landing, descargas y workflows.

## 4. Hallazgos por gravedad

### Críticos

Ninguno comprobado en análisis estático.

### Altos

1. **BLOQUEADO — compilación Android.** `buildSrc/src/main/kotlin/breezy/buildlogic/AndroidConfig.kt:7-14` exige compileSdk/targetSdk 37 y Build Tools 37.0.0. `ANDROID_HOME` y `ANDROID_SDK_ROOT` están vacíos. Gradle volvió a fallar en `:app:testBasicDebugUnitTest` con `SDK location not found`.
2. **BLOQUEADO — pruebas funcionales de APK nueva.** Ambos dispositivos están conectados, pero solo ejecutan v0.1.31/versionCode133. No se instaló APK local y no se atribuyen sus métricas al código actual.
3. **BLOQUEADO — validación remota de Fase 10.** `gh run list` confirma ejecuciones antiguas de CI; `.github/workflows/alerta-ec-validation.yml` no existe en la rama remota por defecto (`HTTP 404`). No se hizo push para activarla.

### Medios

1. **PENDIENTE — permisos de alto impacto.** `app/src/main/AndroidManifest.xml:6-18` mantiene ubicación en segundo plano, foreground services y `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS`. Requiere revisión funcional/política con APK nueva.
2. **PENDIENTE — memoria.** `AndroidManifest.xml:99` mantiene `largeHeap=true`; no se debe retirar sin medición comparativa.
3. **PENDIENTE — componentes exportados.** El Manifest contiene varias actividades/proveedores exportados por integración con launcher, widgets, intents y proveedor meteorológico. Deben validarse con Lint y prueba de intents; el FileProvider sí aparece `exported=false` en líneas 574–580.
4. **PENDIENTE — operaciones heredadas bloqueantes.** Persisten `runBlocking`/`printStackTrace` en componentes generales fuera del ViewModel de Home, como ContentProvider, migraciones, wallpaper y proveedores. No se modificaron sin una prueba reproducible específica para no introducir regresiones.

### Bajos

1. Gradle emite advertencias sobre propiedades opcionales ausentes, R8 y restricciones de componentes.
2. El SDK temporal `.clicktv-sdk-tmp/r35/android-15` contiene herramientas como `aapt2`/`apksigner`, pero no contiene `platforms/android-37/android.jar`; no es SDK válido para este proyecto y no se utilizó como sustituto.

## 5. Interfaz, foco y navegación

### CORREGIDO LOCALMENTE / APROBADO ESTÁTICAMENTE

- `AboutScreen.kt`: las filas accionables ahora tienen `focusable()` explícito. La tarjeta continúa siendo la única capa visual de foco; no se añadió un borde duplicado.
- `EmergencyCenterScreen.kt`: fuentes oficiales, recarga y regreso usan `NeonButton`, manteniendo enlaces HTTPS verificados y cache local.
- `AlertaEcFeedbackEntry.kt`, `InamhiMapViewHolder.kt`, `RainNowViewHolder.kt`, `HomeFragment.kt` y `AbstractMainViewHolder.kt`: entrada de foco Compose y rutas OK están cubiertas por 40 comprobaciones estáticas.
- `MainActivity.kt` y `AlertaEcReturnIntro.kt`: el retorno desde pantallas internas no debe reiniciar el intro.
- `MapActivity.kt`: BACK intenta cerrar el back stack del mapa y vuelve a MainActivity.
- `SupportSection.kt`: Banco Pichincha conserva fondo blanco, borde negro y logotipo específico.

### BLOQUEADO

No se pudo demostrar en pantalla real:

- Acerca de en celular y TV.
- Selección OK de mapa, reseña, reporte, adjuntos, comunidad y colaboración.
- DOWN/UP/LEFT/RIGHT rápidos y restauración de foco tras reciclado.
- Retorno BACK desde todas las pantallas secundarias.
- Ausencia de recuadros duplicados en fabricantes concretos.

## 6. Meteorología

### CORREGIDO LOCALMENTE / APROBADO ESTÁTICAMENTE

- `AlertaEcPressurePresentation.kt` centraliza hPa, mmHg y formato `es-EC`.
- `PressureViewHolder.kt` muestra hPa como principal y equivalencia mmHg.
- `container_main_precipitation.xml` usa etiqueta corta adaptable para evitar corte en celular.
- Hay regresiones estáticas para presión, precipitación y conversión.

### BLOQUEADO

No se pudo probar igualdad real de ubicación, proveedor, timestamp, caché y redondeo entre ambos dispositivos porque no existe APK nueva instalada. Las cifras observadas en v0.1.31 son referencia histórica, no resultado de esta fase.

## 7. Centro de Emergencias

### CORREGIDO LOCALMENTE

La pantalla conserva utilidad: muestra avisos cacheados y fuentes oficiales de INAMHI, ECU 911, Gestión de Riesgos, Instituto Geofísico y Municipio de Quito. Los enlaces se validan como HTTPS antes de abrirse. Se unificaron visualmente sus controles con `NeonButton`.

### PENDIENTE

Debe verificarse disponibilidad de las URLs, lectura de cache, estados vacío/error, foco D-pad y regreso BACK en APK nueva. No se eliminó la sección porque contiene cache local y fuentes oficiales funcionales.

## 8. Notificaciones, widgets e iconos

### APROBADO ESTÁTICAMENTE

- Resumen meteorológico limitado y sin proveedor interno visible.
- Layouts de notificación modificados compilados individualmente con AAPT2 en Fase 9.
- Icono adaptativo con foreground seguro y recurso monochrome dedicado.
- Workflows conservan validación de package, versión, ABI y certificado en sus rutas de publicación.

### BLOQUEADO

Launcher, escritorio, notificación contraída/expandida y widgets no pudieron validarse visualmente sobre una APK de estas modificaciones.

## 9. Seguridad y privacidad

- **APROBADO:** no se encontraron claves privadas embebidas.
- **APROBADO:** el build rechaza `service_role`/`sb_secret_`.
- **APROBADO:** FileProvider está `exported=false` y limita rutas a cache externa y updates.
- **APROBADO estáticamente:** adjuntos limitados a MIME de imagen/vídeo/audio y 50 MiB.
- **APROBADO estáticamente:** `report_flags` asigna `source_hash` en servidor, serializa límites y no oculta automáticamente sin revisión.
- **PENDIENTE:** prueba RLS, concurrencia, abuso distribuido y rollback en staging autorizado.
- **PENDIENTE:** Lint/Manifest final con SDK real.

## 10. CI y workflows

La última ejecución remota visible de `Alerta EC - Verificacion continua` fue exitosa el 2026-12-11, pero no incluye los cambios locales actuales. Las ejecuciones antiguas de Release Test también fueron exitosas, pero no validan este árbol.

El workflow local de validación solicita SDK 37, Build Tools 37.0.0, pruebas JVM, Kotlin, Lint, APK debug temporal e informes. No fue publicado ni ejecutado remotamente.

Los workflows de publicación `.github/workflows/alerta-ec-descargas.yml` y `.github/workflows/alerta-ec-release.yml` no fueron modificados durante Fase 10.

## 11. Pruebas y estados

| Prueba | Estado | Evidencia |
|---|---|---|
| `validate_alerta_ec.py` | APROBADO | Validación OK |
| `test_alerta_ec_phase6.py` | APROBADO | 40/40 comprobaciones |
| `git diff --check` | APROBADO | Sin errores |
| Parseo de recursos XML | APROBADO | 425 XML |
| `bash -n` y `py_compile` | APROBADO | Sin errores |
| Landing/descargas | APROBADO | 0 fallos, referencia pública 0.1.31 |
| ADB conexión y propiedades | APROBADO | Ambos dispositivos conectados |
| Gradle JVM | BLOQUEADO | Falta SDK/android.jar |
| Lint | BLOQUEADO | Falta SDK |
| APK debug local | BLOQUEADO | Falta SDK |
| Instrumentación | BLOQUEADO | No existe `app/src/androidTest` ni APK nueva |
| UI/D-pad real | BLOQUEADO | No se instaló APK nueva |
| Supabase staging | NO EJECUTADA | No se tocó entorno remoto |

## 12. Dispositivos

- Skyworth `SWTV-20SA`: Android 11/API 30, ARMv7, v0.1.31/versionCode133.
- Samsung `SM-G990U2`: Android 16/API 36, ARM64, v0.1.31/versionCode133.

Sus estados fueron consultados en modo lectura. No se cambiaron configuraciones ni aplicaciones.

## 13. Archivos modificados durante Fase 10

No se modificó código de producción adicional durante Fase 10: el análisis no encontró un fallo nuevo que pudiera corregirse de forma segura sin compilación. Se generaron:

- `docs/validation/ALERTA_EC_PHASE10_REPORT.md`.
- `build/alerta-ec-phase10-preaudit/phase10-files-before.tar.gz` y `SHA256SUMS`.
- `build/alerta-ec-phase10-validation/gradle-jvm.log` y resultados de validación.

Las correcciones funcionales aceptadas de Fase 9.1 permanecen en `AboutScreen.kt`, `EmergencyCenterScreen.kt` y `scripts/test_alerta_ec_phase6.py`.

## 14. Condiciones antes de Release

1. Ejecutar el workflow de validación desde una rama autorizada o CI equivalente, sin publicar APK.
2. Obtener APK debug temporal y validar package debug, ABI, recursos, firma debug separada y versionado sin cambiar producción.
3. Instalar esa APK únicamente tras autorización explícita y repetir escenarios D-pad en Skyworth y Samsung.
4. Ejecutar JVM, Lint y pruebas instrumentales disponibles.
5. Ejecutar staging Supabase para RLS, límites, duplicados y moderación.
6. Capturar evidencia visual de Home, Acerca de, pagos, meteorología, mapas, emergencias, notificaciones, widgets e iconos.

Conclusión: **BLOQUEADO — ALERTA EC no está lista para Release.**
