# ALERTA EC — Informe final de pre lanzamiento

Fecha: 2026-12-15  
Rama: `validation/phase-10-4`  
Commit: `48df17015` (`fix(phase10.10): remove duplicate R imports`)

## Estado del código

APROBADA: corrección limitada a los dos imports `org.breezyweather.R` duplicados en `MultiCityWidgetNotificationIMP.kt` y `WidgetNotificationIMP.kt`.  
APROBADA: `applicationId` Release `com.clicktvdigital.alertaec`.  
APROBADA: Debug usa `com.clicktvdigital.alertaec.debug` mediante `applicationIdSuffix = ".debug"`.  
APROBADA: `versionName 0.1.33` y `versionCode 135` sin incremento adicional.  
APROBADA: no hay cambios en workflows, secretos, keystores ni firma declarada.  
APROBADA: validadores estáticos 40/40.  
APROBADA: pruebas JVM `BUILD SUCCESSFUL`.  

## GitHub Actions

Ejecución: `49472964997`, workflow exclusivo `alerta-ec-release-test.yml`, commit `48df17015`.  
APROBADA: `assembleBasicRelease` completó correctamente.  
APROBADA: el workflow verificó package `com.clicktvdigital.alertaec`, `versionName 0.1.33`, `versionCode 135` y el certificado de producción SHA-256 `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.  
APROBADA: se verificaron los splits `arm64-v8a` y `armeabi-v7a`; los perfiles TV usan `armeabi-v7a`.  
APROBADA: artefactos descargados y conservados en `artifacts/phase-10-11-run-49472964997/`.  
APROBADA: los hashes locales coinciden con los manifiestos cloud: universal `fd3aa3a26773ec9951098c1d69033b8dee87d720177267dc93f916379bd4f3b9`; arm64 `c5d57cd327ce8f2146581e962876d767eaadc3418b8e4b5668023859f4a82cd6`; armeabi-v7a/TV `ee7a55320c929cbe2b40a7114b917a7cc9fb83c445f8b81ae2959c46d5218e2d`.  
No se ejecutaron workflows de publicación.

## Dispositivos físicos

### Skyworth — `192.168.100.11:5555`

APROBADA: conectividad TCP y estado ADB `device`. Modelo `SWTV-20SA`, ABI `armeabi-v7a`.  
APROBADA: Release instalada: `com.clicktvdigital.alertaec`, `versionCode 134`, `versionName 0.1.32`.  
APROBADA: Debug instalada: `com.clicktvdigital.alertaec.debug`, `versionCode 130`, `versionName 0.1.28-r1`.  
APROBADA: firma interna distinta: Release `29782d25`, Debug `f18f085f`.  
APROBADA: prueba de arranque de ambas actividades con `am start -W`.  
PENDIENTE: navegación completa D-pad, intro, mapas, reportes, voz, pagos y pruebas de memoria prolongadas.  

### Samsung — `192.168.100.166:5555`

APROBADA: conectividad TCP y estado ADB `device`. Modelo `SM-G990U2`, ABI `arm64-v8a`.  
APROBADA: sólo Release instalada: `com.clicktvdigital.alertaec`, `versionCode 134`, `versionName 0.1.32`.  
APROBADA: no está instalado `com.clicktvdigital.alertaec.debug`.  
APROBADA: prueba de arranque de `MainActivity` con `am start -W`; `Status: ok`, `TotalTime: 835 ms`.  
APROBADA: no se observó `FATAL EXCEPTION` ni `ANR in` en la ventana de logcat revisada.  
PENDIENTE: navegación táctil completa, widgets, mapas, reportes, voz, pagos y OTA de la APK candidata.  

## Observaciones

- Las instalaciones físicas son `0.1.32` y `0.1.28-r1`; ninguna es la candidata `0.1.33`/`135`.
- Release y Debug tienen almacenamiento independiente por package name; no comparten automáticamente base de datos, preferencias, archivos, permisos, WorkManager ni widgets.
- En el arranque de Release en Skyworth apareció `SQLiteLog: recovered 38 frames from WAL file`; no se observó `FATAL EXCEPTION` ni `ANR`, pero debe vigilarse en una prueba posterior con la APK candidata.
- En el arranque de Release en Samsung apareció una advertencia del sistema al recuperar el recurso `mipmap/ic_launcher`; no impidió el arranque, pero queda registrada para revisar visualmente el icono.
- Durante la auditoría no se instaló, actualizó ni desinstaló ninguna aplicación y no se borraron datos.
- No se autoriza publicación hasta que Actions finalice correctamente y se ejecuten las pruebas funcionales pendientes con la APK candidata, sin mezclar resultados de las versiones antiguas.
- La APK candidata no se instaló; las pruebas físicas realizadas corresponden a las instalaciones antiguas ya presentes (`0.1.32` y `0.1.28-r1`).

