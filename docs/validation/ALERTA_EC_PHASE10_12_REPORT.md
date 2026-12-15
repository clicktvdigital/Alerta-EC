# ALERTA EC — Informe Fase 10.12

Fecha: 2026-12-15  
Commit: `48df17015`  
APK origen: artefactos del run `49472964997` (`alerta-ec-release-test.yml`)

## Verificaciones previas

- APROBADA: hash del artefacto `alertaec-tvbox-hd-armeabi-v7a.apk`: `ee7a55320c929cbe2b40a7114b917a7cc9fb83c445f8b81ae2959c46d5218e2d`.
- APROBADA: hash del artefacto `alertaec-phone-arm64-v8a.apk`: `c5d57cd327ce8f2146581e962876d767eaadc3418b8e4b5668023859f4a82cd6`.
- APROBADA: workflow cloud verificó package `com.clicktvdigital.alertaec`, `versionCode 135`, `versionName 0.1.33` y certificado original SHA-256 `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- APROBADA: Skyworth recibió el APK `armeabi-v7a`; Samsung recibió el APK `arm64-v8a`.
- APROBADA: antes de instalar, Skyworth y Samsung tenían Release `versionCode 134` / `versionName 0.1.32`.

## Instalación y conservación de datos

### Skyworth — `192.168.100.11:5555`

- Modelo: `SWTV-20SA`; ABI `armeabi-v7a`.
- APROBADA: `adb install -r` terminó con `Success`.
- APROBADA: package `com.clicktvdigital.alertaec`.
- APROBADA: `versionCode 135`, `versionName 0.1.33`.
- APROBADA: firma interna Package Manager conservada: `29782d25`.
- APROBADA: `firstInstallTime` conservado: `2026-11-25 14:41:53`; sólo cambió `lastUpdateTime`.
- APROBADA: Debug `com.clicktvdigital.alertaec.debug` sigue instalada; no se desinstaló.

### Samsung — `192.168.100.166:5555`

- Modelo: `SM-G990U2`; ABI `arm64-v8a`.
- APROBADA: `adb install -r` terminó con `Success`.
- APROBADA: package `com.clicktvdigital.alertaec`.
- APROBADA: `versionCode 135`, `versionName 0.1.33`.
- APROBADA: firma interna Package Manager conservada: `29782d25`.
- APROBADA: `firstInstallTime` conservado: `2026-11-25 10:17:48`; sólo cambió `lastUpdateTime`.
- APROBADA: Debug no está instalada.

## Pruebas funcionales — Skyworth

- BLOQUEADA: introducción y botón Omitir. La instalación conservó las preferencias existentes y arrancó directamente Home; no apareció la introducción para probarla desde cero sin borrar datos.
- APROBADA: inicio de `MainActivity` y datos existentes de Atucucho/Quito visibles.
- APROBADA: navegación D-pad con `DPAD_DOWN`, `DPAD_RIGHT`, `DPAD_LEFT`, `DPAD_UP` y `DPAD_CENTER`.
- APROBADA: selección del desplegable “¿Por qué este nivel?” y retorno a estado expandido.
- APROBADA: meteorología, temperatura, sensación térmica, lluvia activa y pronóstico por horas visibles.
- APROBADA: apertura de `MapActivity` mediante “Abrir mapa”.
- APROBADA: mapa MapLibre y leyenda INAMHI visibles.
- APROBADA: panel de capas; precipitación 3 h se desactivó y reactivó correctamente.
- APROBADA: cambio de capa base `SATÉLITE` y restauración a `LLUVIA`.
- APROBADA: “Colaborar” abrió la vista “Reporte meteorológico”.
- PENDIENTE: completar formulario comunitario, adjuntar evidencia y enviar un reporte real.
- PENDIENTE: notificación de alerta real y reproducción TTS; se observaron canales y RemoteViews registrados, pero no se generó un evento de alerta controlado.
- PENDIENTE: inspección visual de logotipos y pagos en pantalla física.
- APROBADA: no se observó `FATAL EXCEPTION` ni `ANR` en el logcat revisado.
- OBSERVACIÓN: apareció recuperación de 38 frames del WAL SQLite durante el primer arranque; la aplicación continuó operativa y los datos existentes fueron visibles.

## Pruebas funcionales — Samsung

- APROBADA: inicio de `MainActivity` tras instalación.
- APROBADA: introducción visible y botón táctil “Omitir introducción”; la capa desapareció y dejó Home operativo.
- APROBADA: navegación táctil básica mediante desplazamiento vertical.
- APROBADA: meteorología, temperatura, lluvia activa y pronóstico por horas visibles.
- APROBADA: apertura de `MapActivity` mediante “Abrir mapa”.
- APROBADA: mapa MapLibre, leyenda INAMHI, controles de zoom y botones `SATÉLITE`, `LLUVIA` y `CAPAS` visibles.
- PENDIENTE: cambio de capas y navegación completa del mapa en Samsung.
- PENDIENTE: widgets visuales; se verificaron proveedores Android registrados, pero no se modificó el launcher para crear o eliminar widgets.
- PENDIENTE: reportes, evidencias, notificaciones visuales y TTS.
- BLOQUEADA: OTA desde la interfaz. El intento de iniciar directamente `AboutActivity` por ADB fue rechazado por Android porque la actividad no es exportada; no se forzó la pantalla ni se alteraron permisos.
- PENDIENTE: inspección visual de pagos y logotipos.
- APROBADA: no se observó `FATAL EXCEPTION` ni `ANR` en el logcat revisado.

## Estado de publicación

- NO PUBLICAR todavía.
- No se ejecutó ningún workflow de publicación.
- No se desinstaló Debug del Skyworth.
- No se borraron datos ni se ejecutó `pm clear`.
- La Release `0.1.33` quedó instalada correctamente en ambos dispositivos, pero varias pruebas funcionales permanecen pendientes o bloqueadas y no se declaran aprobadas.

