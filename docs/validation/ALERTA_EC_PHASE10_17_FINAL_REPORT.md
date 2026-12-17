# ALERTA EC — FASE 10.17: INFORME FINAL

Fecha de ejecución: 2026-12-15  
Rama: `validation/phase-10-4`  
Base funcional: `7478227bf`  
Versión instalada auditada: `0.1.33` / `versionCode 135`

## Resumen ejecutivo

La auditoría física se ejecutó separadamente en el Skyworth y el Samsung usando sus identificadores ADB explícitos. No se desinstaló, instaló, actualizó, limpió ni publicó ninguna aplicación durante esta fase. La APK instalada mantiene el package, la versión y la firma de producción esperadas.

La meteorología, el mapa interno, las capas INAMHI y el formulario de reportes tienen evidencia visual real en el Skyworth. En Samsung se comprobó la introducción, el botón Omitir, el desplazamiento táctil y el selector horario con menú de variables. La validación completa de D-pad, TTS audible, notificaciones generadas por una alerta real, widgets colocados en el launcher y OTA con una APK superior a 135 queda pendiente o bloqueada; no se declara aprobada.

## Estado del repositorio

- `git status`: solo `artifacts/` sin seguimiento, con evidencias locales; no contiene cambios de código.
- `git diff --check`: aprobado.
- No se modificaron `applicationId`, firma, keystore, secretos, workflows ni `versionCode`/`versionName`.
- Package conservado: `com.clicktvdigital.alertaec`.

## Dispositivos

### Skyworth Android TV — `192.168.100.11:5555`

- Modelo: `SWTV-20SA`.
- ABI: `armeabi-v7a,armeabi`.
- Versión: `0.1.33`, `versionCode 135`.
- Firma reportada por Android: token `29782d25`; corresponde al certificado de producción verificado en la validación cloud previa.
- Memoria observada: PSS `219958 KB`, RSS `305984 KB`.
- Logcat reciente: sin `FATAL EXCEPTION`, `ANR in` ni crash de ALERTA-EC.

Pruebas ejecutadas:

- **APROBADA — Meteorología visible:** temperatura, sensación térmica, precipitaciones, condiciones y recomendaciones visibles.
- **APROBADA — Selector horario:** tarjetas horizontales visibles para precipitaciones, condiciones, calidad del aire, viento, índice UV y sensación térmica.
- **APROBADA — Detalle horario:** al seleccionar una tarjeta se mostró temperatura, sensación térmica, precipitación, humedad, viento, presión y calidad del aire.
- **APROBADA — Mapa:** `Abrir mapa` abrió `MapActivity`, con leyenda de precipitación, mapa base, posición y zoom.
- **APROBADA — Capas:** se mostró `CAPAS METEOROLÓGICAS · INAMHI`, precipitación activa y controles `SATÉLITE`, `LLUVIA`, `RAYOS`, `MI GPS`, `CAPAS` y `ZONA`.
- **APROBADA — Reportes:** se abrió el bloque comunitario y el formulario con severidad, descripción, publicación, cancelación y destino. No se envió información.
- **APROBADA — Navegación de retorno de pantallas:** el mapa y el formulario regresaron a `MainActivity`.
- **PARCIAL/BLOQUEADA — D-pad:** se enviaron eventos explícitos de D-pad y se observó la pantalla principal, pero la evidencia no demuestra de forma concluyente un foco visual persistente en cada control. No se declara aprobada la navegación completa por extremos, overflow y retorno.
- **PENDIENTE — TTS audible:** no se ejecutó una alerta que produzca voz verificable ni se realizó una comprobación auditiva concluyente.
- **PENDIENTE — Notificación de alerta real:** no se generó una condición de alerta controlada durante esta sesión.
- **PENDIENTE — Widget en launcher:** no se colocó un widget en la pantalla de inicio del televisor.

Evidencias principales:

- `artifacts/phase-10-17-evidence/skyworth/actions.png`
- `artifacts/phase-10-17-evidence/skyworth/map.png`
- `artifacts/phase-10-17-evidence/skyworth/map-layers.png`
- `artifacts/phase-10-17-evidence/skyworth/community-report-final2.png`
- `artifacts/phase-10-17-evidence/skyworth/report-form.png`

### Samsung — `192.168.100.166:5555`

- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a,armeabi-v7a,armeabi`.
- Versión: `0.1.33`, `versionCode 135`.
- Firma reportada por Android: token `29782d25`; corresponde al certificado de producción verificado en la validación cloud previa.
- Memoria observada: PSS `130786 KB`, RSS `59944 KB` en la lectura realizada.
- Logcat reciente: sin `FATAL EXCEPTION`, `ANR in` ni crash de ALERTA-EC.

Pruebas ejecutadas:

- **APROBADA — Introducción:** se mostró la introducción y `Omitir introducción` llevó a `MainActivity`.
- **APROBADA — Desplazamiento táctil:** se realizaron gestos verticales explícitos y se alcanzaron secciones meteorológicas posteriores.
- **APROBADA — Selector horario:** se observó `Pronóstico por horas`, el selector horizontal y el overflow de variables; el menú mostró calidad del aire, viento, índice UV y sensación térmica.
- **APROBADA — Variables visibles:** precipitaciones y condiciones permanecieron visibles mientras se utilizaba el selector y el menú.
- **PENDIENTE — Mapa y capas:** no se obtuvo una captura válida del mapa de ALERTA-EC en Samsung en esta sesión; una interacción accidental abrió otra aplicación y fue excluida de la evidencia.
- **PENDIENTE — Reporte comunitario:** no se abrió de forma concluyente el formulario en Samsung.
- **PENDIENTE — Notificación/TTS:** no se generó una alerta controlada ni se completó una comprobación auditiva.
- **PENDIENTE — Widgets:** no se colocó ni actualizó un widget en el launcher.

Evidencias principales:

- `artifacts/phase-10-17-evidence/samsung/intro-omit-result.png`
- `artifacts/phase-10-17-evidence/samsung/touch-scroll-2.png`
- `artifacts/phase-10-17-evidence/samsung/hourly-overflow.png`
- `artifacts/phase-10-17-evidence/samsung/actions-final.png`

Nota: `samsung/map.png` no se considera evidencia de ALERTA-EC porque la pantalla capturada pertenecía a otra aplicación. Se conserva solo como registro de la interacción excluida.

## OTA temporal independiente

Estado: **BLOQUEADA — no ejecutada**.

La APK instalada es `versionCode 135`. No se incrementó la versión ni se generó una APK temporal superior porque el keystore original no está disponible localmente y no se debe sustituir ni recrear la firma. El flujo cloud existente firma mediante secretos, pero preparar y enviar una variante temporal requeriría una modificación/versionado separado y autorización de push que no se ejecutó en esta fase.

Además, el cliente consulta el manifiesto HTTPS oficial en `https://clicktvdigital.github.io/Alerta-EC/version.json`; no se modificó ese manifiesto ni se creó un endpoint temporal conectado a los dispositivos. Por tanto, no se han probado descarga, progreso, cancelación, reanudación, validación de APK superior, PackageInstaller ni conservación de datos después de actualizar. La ruta de código sí contiene validaciones de dominio, SHA-256, package, versionCode, certificado, ABI, WorkManager y `FileProvider`, pero la existencia del código no equivale a una prueba aprobada.

## Auditoría estática de funciones pendientes

- **APROBADA estáticamente:** `AppUpdateDownloadWorker` usa WorkManager, trabajo único y cancelación.
- **APROBADA estáticamente:** `AppUpdateInstaller` valida dominio permitido, tamaño, SHA-256, package, versionCode superior, certificado y ABI antes de abrir el instalador oficial.
- **APROBADA estáticamente:** `ReleaseService` usa HTTPS y selecciona el perfil TV/celular según dispositivo y ABI.
- **APROBADA estáticamente:** existen providers de widgets y entradas correspondientes en el manifest.
- **APROBADA estáticamente:** existe implementación TTS en `AlertaEcEmergencyVoice` con idioma Ecuador y liberación del motor.
- **PENDIENTE funcionalmente:** ninguna de las comprobaciones estáticas sustituye la prueba real de audio, notificación, widget colocado o instalación OTA.

## Pruebas de compilación y JVM

- **FALLIDA por comando inexistente:** `./gradlew testBasicReleaseUnitTest`; el proyecto no tiene esa tarea raíz.
- **BLOQUEADA:** `./gradlew :app:testBasicDebugUnitTest :app:lintBasicRelease --no-daemon`; Gradle configuró el proyecto, pero terminó con `SDK location not found` porque el entorno local no tiene Android SDK ni `local.properties` con `sdk.dir`.
- **NO EJECUTADA:** compilación Android completa local por el mismo bloqueo del SDK.
- **NO EJECUTADA en este turno:** nueva ejecución cloud; la última compilación cloud aprobada de la APK 0.1.33 fue `49482528032` en la fase anterior.

## Cambios realizados en esta fase

No se modificó código. Solo se generaron evidencias locales bajo `artifacts/phase-10-17-evidence/` y este informe. No hubo commit, push, instalación, desinstalación, `pm clear`, publicación ni incremento de versión.

## Riesgos y pendientes antes de publicación

1. Ejecutar una prueba OTA completa con una APK `versionCode > 135` firmada por el keystore original, en un entorno temporal no oficial.
2. Confirmar cancelación/reanudación, hash, certificado, ABI, PackageInstaller y conservación de datos en ambos dispositivos.
3. Repetir D-pad en Skyworth con evidencia de foco visual para cada dirección y overflow.
4. Completar mapa, capas y reportes en Samsung.
5. Ejecutar una alerta controlada para verificar notificación y TTS de forma audible.
6. Colocar y actualizar al menos un widget en cada dispositivo compatible.
7. Ejecutar JVM/lint/compilación con Android SDK disponible, sin ocultar los avisos de propiedades faltantes.

## Recomendación

**No publicar todavía.** La APK 0.1.33 conserva package, versión y firma correctos y las pruebas visuales realizadas no mostraron crashes, pero la validación funcional y OTA solicitada no está completa. La siguiente acción segura es habilitar un entorno cloud/temporal controlado para firmar una candidata superior a 135 con el certificado original, sin tocar el manifiesto oficial ni los workflows de publicación, y repetir las pruebas pendientes.
