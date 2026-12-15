# ALERTA EC — Informe de Fase 9

Fecha de auditoría: 2026-12-14  
Ruta: `/data/data/com.termux/files/home/Alerta-EC`  
Rama: `alerta-ec`  
ApplicationId: `com.clicktvdigital.alertaec`

## 1. Resumen ejecutivo

La auditoría integral cubrió el módulo `app`, `buildSrc`, `domain`, `maps-utils`, `ui-weather-view`, `weather-unit`, configuración, recursos, scripts, documentación Supabase, landing y workflows.

Se aplicaron correcciones locales seguras en el bloque Compose de apoyo y en el formulario de reportes: el bloque ahora define un grupo de foco D-pad; los adjuntos seleccionados se limitan a imagen, vídeo o audio y a 50 MiB; las capturas de cámara también se validan; y la interfaz ya no promete ocultamiento automático de reportes denunciados.

Estado de Release: **BLOQUEADO**. La compilación Android, JVM completa, Lint, APK local e instrumentación están bloqueados por la ausencia de un Android SDK utilizable en Termux. Los dispositivos tienen instalada la referencia pública `0.1.31 (133)`, no la compilación de estos cambios locales.

## 2. Inventario revisado

- Kotlin/Java: `app/src/main`, `buildSrc`, `domain`, `maps-utils`, `ui-weather-view`, `weather-unit`.
- UI: Home, RecyclerView, ViewHolders, Compose, Acerca de, soporte, mapas, ajustes, formularios, notificaciones y widgets.
- Android TV: `HomeFragment`, `MainLayoutManager`, `FitTabletRecyclerView`, `TvDpadScroll`, `TvListFocus`, `TvFocusDiagnostics`, restauración de foco y retorno desde pantallas internas.
- Datos: ViewModel, corrutinas, actualización meteorológica, presión, precipitaciones, cachés y fuentes.
- Comunidad: `AlertaEcCommunity`, formularios, reportes, reseñas y migraciones SQL locales.
- Seguridad: Manifest, permisos, claves públicas de Supabase, logs, FileProvider y componentes exportados.
- Automatización: workflows, scripts Bash/Fish/Python, validadores, landing y descargas.
- Recursos: layouts, strings, iconos adaptativos, monochrome y notificaciones.

## 3. Correcciones aplicadas durante esta fase

### APROBADO — foco Compose

`app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackEntry.kt:28-33` incorpora `focusGroup()` al conjunto de acciones de Meteorología de Ecuador, reseñas, reportes y comunidad. Esto evita que el contenedor RecyclerView intercepte la navegación antes de sus subbotones.

### APROBADO — adjuntos

`app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackDialog.kt:38-41,53-120` valida MIME de imagen/vídeo/audio y limita el tamaño a 50 MiB. Las capturas de cámara y vídeo pasan también por una comprobación de tamaño antes de conservarse como adjunto.

### APROBADO — moderación visible

`app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackEntry.kt:143-152` dejó de afirmar que tres denuncias ocultan un reporte. La migración local `docs/supabase/migrations/20261214_secure_report_flags.sql` elimina el trigger de ocultamiento automático; la interfaz ahora informa que la denuncia queda registrada para revisión.

### APROBADO — regresión automatizada

`scripts/test_alerta_ec_phase6.py` añadió comprobaciones para grupo de foco, límites de adjuntos y moderación no automática.

## 4. Hallazgos clasificados

### Críticos

- Ninguno comprobado estáticamente.

### Altos

- **BLOQUEADO — compilación Android y pruebas reales del código local.** `buildSrc/.../AndroidConfig.kt:7-14` requiere compile/target SDK 37, Build Tools 37.0.0 y Java 17. El entorno tiene Java 21 y Gradle 9.7.1, pero `ANDROID_HOME` y `ANDROID_SDK_ROOT` están vacíos y no existe `local.properties` con `sdk.dir`. Gradle falla en `:app:testBasicDebugUnitTest` y `:app:lintBasicDebug` con `SDK location not found`.
- **BLOQUEADO — validación funcional de las correcciones en dispositivos.** Los dos dispositivos están conectados, pero no se instaló ningún APK nuevo por las restricciones. Las capturas y métricas ADB corresponden a la versión instalada `0.1.31 (133)` y no prueban el código local.

### Medios

- `AndroidManifest.xml:6-18` declara ubicación en segundo plano, foreground services y solicitud para ignorar optimizaciones de batería. Son permisos funcionales de alto impacto y requieren revisión de necesidad por flujo y política de distribución antes de Release.
- `AndroidManifest.xml:99` mantiene `android:largeHeap="true"`; puede ocultar presión de memoria en lugar de resolverla. No se cambió porque requiere medición comparativa de una APK nueva.
- La inspección encontró usos heredados de `printStackTrace()` y `runBlocking` fuera de la ruta principal de Home (por ejemplo, migraciones, ContentProvider, wallpaper y proveedores). No se clasificaron como fallos críticos de esta fase sin trazas reproducibles; requieren una ronda específica de aislamiento por componente.
- El comando genérico `aapt2 compile --dir` no es compatible con el binario Termux. La compilación individual de los cuatro layouts modificados sí fue APROBADA.

### Bajos

- Gradle emite advertencias por propiedades de privacidad/instalación ausentes, opción R8 obsoleta y restricciones de componentes. No se modificaron propiedades ni versiones para evitar alterar la configuración de publicación.
- La migración SQL local necesita staging Supabase para probar RLS, trigger, concurrencia y reversión. No se ejecutó remotamente.

## 5. Pruebas ejecutadas

| Prueba | Estado | Resultado |
|---|---|---|
| `python3 scripts/validate_alerta_ec.py` | APROBADO | Validación del proyecto OK |
| `python3 scripts/test_alerta_ec_phase6.py` | APROBADO | 38/38 comprobaciones estáticas |
| `git diff --check` | APROBADO | Sin errores de whitespace |
| Parseo XML de recursos | APROBADO | Sin XML malformado detectado |
| AAPT2 de layouts modificados | APROBADO | Precipitación, presión y dos layouts de notificación |
| Scripts Bash/Fish/Python | APROBADO | `bash -n` y `py_compile` sin errores |
| `scripts/alerta_ec_landing_check.py` | APROBADO | 0 fallos; perfiles y APK públicos responden |
| `./gradlew :app:testBasicDebugUnitTest` | BLOQUEADO | Falta Android SDK/android.jar |
| `./gradlew :app:lintBasicDebug` | BLOQUEADO | Falta Android SDK |
| Compilación APK local | BLOQUEADO | Falta SDK y Build Tools del proyecto |
| Pruebas instrumentales | BLOQUEADO | No hay APK nueva ni runner Android configurado |
| Supabase staging | NO EJECUTADA | Requiere entorno autorizado y credenciales |

## 6. Dispositivos y métricas

Ambos dispositivos respondieron a ADB en modo lectura:

- Skyworth `SWTV-20SA`: Android 11/API 30, `armeabi-v7a`, `0.1.31 (133)`, PSS observado aproximadamente 284 MiB.
- Samsung `SM-G990U2`: Android 16/API 36, `arm64-v8a`, `0.1.31 (133)`, PSS observado aproximadamente 267 MiB.

Estas cifras son instantáneas de la aplicación instalada y no son comparación antes/después de la Fase 9. Las métricas de jank históricas de fases anteriores también pertenecen a la versión instalada y no deben atribuirse a estas correcciones.

## 7. Seguridad

- No se encontraron claves privadas ni `service_role` embebida. El build rechaza claves `sb_secret_` o JWT con rol `service_role` en `app/build.gradle.kts:246-262`.
- La app usa únicamente la clave pública configurada para Supabase; con la configuración local vacía, la comunidad queda desactivada.
- La migración SQL local asigna `source_hash` en servidor, serializa el límite con `pg_advisory_xact_lock`, rechaza timestamps futuros y elimina el ocultamiento automático. No confía en una cabecera de cliente.
- Los logs revisados no muestran coordenadas junto a llamadas de logging de ALERTA EC. Permanecen excepciones heredadas impresas en componentes generales y deben revisarse antes de una aprobación de Release.
- La ubicación del reporte sigue siendo voluntaria y se redondea al publicar en comunidad; el envío manual por correo puede incluir coordenadas únicamente si el usuario marca GPS.

## 8. Workflows y estado Git

Los workflows de publicación fueron conservados sin modificación durante esta fase. Hashes actuales:

- `.github/workflows/alerta-ec-descargas.yml`: `fb127b9cea7d25a70afe559d69c89464570dc042af8472bb1a2a0d6ff729f338`
- `.github/workflows/alerta-ec-release.yml`: `f0bbc7438f5426d541a41dd6759ab4eb5cd8706c39c9809cded2cafe4f06dda8`

El árbol sigue deliberadamente sucio con los cambios acumulados de fases anteriores y los cambios de esta auditoría. No se hizo commit, push, tag, Release, despliegue, instalación, desinstalación ni modificación remota.

Respaldo verificable previo a Fase 9:

`build/alerta-ec-phase9-preaudit/repository-before-phase9.tar.gz`  
SHA-256: `825a40879783287504d8fd82e0a6c388c6cb7c748d5c5de65d6c1c1e16a82b7a`

## 9. Lista de archivos modificados en el árbol actual

Además de los dos workflows de publicación preexistentes y el workflow de validación local, el árbol contiene cambios acumulados en ViewModel, Home, foco TV, layout manager, RecyclerView, mapas, notificaciones, widgets, tema neón, iconos, presión, strings, soporte y scripts. Los cambios específicos de esta ronda son:

- `app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackEntry.kt`
- `app/src/main/kotlin/org/breezyweather/ui/support/AlertaEcFeedbackDialog.kt`
- `scripts/test_alerta_ec_phase6.py`
- `docs/validation/ALERTA_EC_PHASE9_REPORT.md`

No se sobrescribieron workflows, secretos, keystores, versiones ni `applicationId`.

## 10. Fase 9.1 — hallazgos cerrados y pendientes

### Hallazgos cerrados localmente

- **APROBADO estáticamente — Acerca de:** `app/src/main/kotlin/org/breezyweather/ui/about/AboutScreen.kt` añade `focusable()` a las filas accionables. La capa visual sigue siendo la tarjeta única; no se añadió un segundo borde.
- **APROBADO estáticamente — Centro de Emergencias:** `app/src/main/kotlin/org/breezyweather/ui/emergency/EmergencyCenterScreen.kt` usa `NeonButton` para fuentes oficiales, recarga y regreso. Los enlaces conservan HTTPS y validación de host; no se inventaron servicios.
- **APROBADO — sistema neón:** las comprobaciones existentes cubren `NeonButton`, indicadores TV, bordes redondeados y Pichincha; la Fase 9.1 añadió la comprobación de filas D-pad y emergencias.
- **APROBADO — regresión estática:** la suite pasó de 38/38 a 40/40 comprobaciones.

### Hallazgos pendientes

- **BLOQUEADO — prueba visual real de Acerca de, pagos y emergencias:** no se instaló APK nueva y la compilación Android sigue sin SDK. Las capturas existentes pertenecen a v0.1.31 instalada.
- **BLOQUEADO — D-pad real de todos los subbloques:** mapas NASA/GOES/INAMHI, reseña, reporte, adjuntos, comunidad y colaboración tienen rutas de código revisadas y entrada de foco estática, pero requieren APK nueva en Skyworth y Samsung para aprobar selección/OK/BACK.
- **BLOQUEADO — consistencia de datos meteorológicos entre dispositivos:** presión y precipitaciones están unificadas en código y cubiertas por pruebas estáticas/JVM preparadas, pero no se puede demostrar igualdad de fuente, timestamp y ubicación sin ejecutar la APK nueva.
- **BLOQUEADO — notificaciones, widgets e iconos:** layouts, recursos y rutas fueron inspeccionados y los recursos modificados compilan individualmente con AAPT2; falta verificación visual en launcher, notificación contraída/expandida y widgets.
- **PENDIENTE — Centro de Emergencias:** la función conserva utilidad como índice de fuentes oficiales y cache local. Debe probarse disponibilidad de cada URL y navegación BACK en dispositivos; no se elimina mientras existan avisos cacheados y fuentes oficiales configuradas.

## 11. Recomendaciones antes de Release

1. Ejecutar en Linux/CI con SDK oficial: platform `android-37`, Build Tools `37.0.0`, Java 17 y las dependencias fijadas por Gradle.
2. Ejecutar JVM, Lint, debug APK, validación de firma, instrumentación y pruebas D-pad en ambos dispositivos con una APK nueva autorizada.
3. Probar en staging la migración `report_flags`, RLS, duplicados, límites concurrentes, moderación y rollback.
4. Medir PSS, GPU, jank e input latency en reposo y navegación con contadores reiniciados antes de cada escenario.
5. Revisar permisos de ubicación en segundo plano, `largeHeap`, componentes exportados y excepciones heredadas.
6. Verificar visualmente Home, Acerca de, pagos, Meteorología, mapas, emergencias, reportes, reseñas, comunidad, notificaciones, iconos y retorno BACK en TV y celular.

Conclusión: **NO LISTA PARA RELEASE — BLOQUEADA por validación Android real pendiente.**
