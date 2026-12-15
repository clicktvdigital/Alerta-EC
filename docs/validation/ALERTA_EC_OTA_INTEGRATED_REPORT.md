# ALERTA EC — Informe OTA integrado

Fecha: 2026-12-15  
Rama: `validation/phase-10-4`  
Application ID: `com.clicktvdigital.alertaec`  
Versión local: `0.1.33` / `versionCode 135`

## Estado ejecutivo

Se implementó el flujo OTA interno sobre el código local, sin abrir la landing page desde la notificación ni desde el botón de actualización. La descarga se ejecuta mediante WorkManager, conserva una descarga parcial para reanudación y valida el archivo antes de entregar el APK al instalador oficial de Android.

La validación no puede declararse completa todavía: el entorno no tiene un Android SDK válido (`ANDROID_HOME` no definido y no existe `local.properties` con `sdk.dir`). Por ello no se pudo compilar la aplicación Android, generar una APK corregida ni instalarla en los dispositivos. No se publicó ninguna Release y no se modificaron applicationId, firma, secretos, keystores ni datos físicos.

## Cambios implementados

| Componente | Cambio | Estado |
| --- | --- | --- |
| `AppUpdateNotifier.kt` | La notificación abre `AboutActivity`; dejó de abrir `releaseLink`/landing page. | Implementado, pendiente de compilación Android |
| `AppUpdateDownloadWorker.kt` | Nuevo `CoroutineWorker` con WorkManager, red conectada, progreso, reintentos de I/O, cancelación y trabajo único persistente. | Implementado, pendiente de compilación Android |
| `AppUpdateInstaller.kt` | Descarga HTTPS restringida al dominio/ruta oficial, reanudación con `Range`, espacio libre, tamaño, SHA-256, package, versionCode superior, certificado de firma y ABI. | Implementado, pendiente de compilación Android |
| `AboutViewModel.kt` | Encolado, observación y cancelación de descargas; preparación del instalador oficial. | Implementado, pendiente de compilación Android |
| `AboutScreen.kt` | Estado de descarga, progreso, tamaño, confirmación de APK verificada, botones Descargar/Instalar/Cancelar y navegación D-pad compatible con el diálogo existente. | Implementado, pendiente de compilación Android |

## Flujo de seguridad

1. `ReleaseService` consulta `https://clicktvdigital.github.io/Alerta-EC/version.json`.
2. El activo se selecciona por ABI y perfil del dispositivo.
3. Solo se acepta una URL bajo `https://clicktvdigital.github.io/Alerta-EC/apk/`.
4. La descarga se guarda como `.part`; si existe, se solicita continuación mediante `Range` cuando el servidor responde `206`.
5. Se comprueban bytes declarados y SHA-256 del APK.
6. Se inspeccionan package name, versionCode superior a la instalada, certificado esperado y ABI contenida en `lib/`.
7. Solo después de esas comprobaciones se renombra el archivo a `.apk`.
8. `PackageInstaller`/el instalador oficial recibe un `content://` de `FileProvider` y Android solicita la confirmación del usuario cuando corresponda.

No se implementó instalación silenciosa, downgrade, bypass de Play Protect ni aceptación de APKs desde dominios externos.

## Compatibilidad y configuración preservada

- `applicationId`: sin cambios, `com.clicktvdigital.alertaec`.
- Firma de producción: sin cambios.
- Versiones: sin incremento; continúan `0.1.33` / `135`.
- WorkManager ya estaba configurado con `HiltWorkerFactory` en `BreezyWeather`.
- No se modificaron workflows de publicación.
- No se instalaron, desinstalaron ni actualizaron APKs durante esta implementación.
- No se ejecutó `pm clear` ni se borraron bases de datos o preferencias.

## Pruebas ejecutadas

| Prueba | Resultado | Evidencia |
| --- | --- | --- |
| `git diff --check` | APROBADA | Sin errores de whitespace en el estado revisado. |
| JVM aislada | APROBADA | `cd alerta-ec-jvm-validation && ../gradlew test --console=plain`; `BUILD SUCCESSFUL`. |
| Pruebas Android `:app:testBasicDebugUnitTest` | BLOQUEADA | Falló antes de compilar por SDK ausente: `SDK location not found`; no se sustituyó silenciosamente el SDK. |
| Compilación `assembleBasicRelease` | PENDIENTE/BLOQUEADA | No ejecutada satisfactoriamente por la misma ausencia del SDK. |
| Verificación de APK OTA corregida | PENDIENTE | No existe una APK nueva generada por esta implementación para verificar. |
| Descarga correcta, reanudación y cancelación | PENDIENTE | Requiere ejecutar el código Android compilado. |
| APK corrupto, SHA incorrecto, firma incorrecta, package/ABI/versionCode incompatibles | PENDIENTE | La lógica está implementada; falta ejecución en pruebas Android. |
| Instalación confirmada/cancelada | PENDIENTE | No se instaló ninguna APK por la restricción del SDK y por no disponer de una candidata corregida. |

## Dispositivos físicos

La identidad se comprobó con `adb devices -l` y siempre usando el identificador explícito.

### Skyworth — `192.168.100.11:5555`

- Modelo: `SWTV-20SA`.
- ABI: `armeabi-v7a,armeabi`.
- APK instalada actualmente: package `com.clicktvdigital.alertaec`, versionName `0.1.33`, versionCode `135`.
- Token de firma reportado por `dumpsys`: `29782d25`.
- Estado de OTA en esta fase: PENDIENTE; no se instaló la candidata nueva.

### Samsung — `192.168.100.166:5555`

- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a,armeabi-v7a,armeabi`.
- APK instalada actualmente: package `com.clicktvdigital.alertaec`, versionName `0.1.33`, versionCode `135`.
- Token de firma reportado por `dumpsys`: `29782d25`.
- Estado de OTA en esta fase: PENDIENTE; no se instaló la candidata nueva.

### Emulador excluido

`emulator-5554` aparece conectado, pero no se utilizó para representar ninguno de los dispositivos físicos.

## Pruebas no declaradas

No se declaran aprobadas las simulaciones de actualización, descarga, corrupción, firma, instalación, notificación, TTS, navegación ni validación visual sobre la nueva OTA porque la aplicación corregida todavía no tiene una APK compilada e instalada.

## Pendientes obligatorios

1. Proporcionar/configurar un Android SDK válido sin modificar secretos ni versiones silenciosamente.
2. Ejecutar `:app:testBasicDebugUnitTest` y `:app:assembleBasicRelease`.
3. Verificar package, versionCode/versionName, ABI, SHA-256 del APK y certificado original.
4. Ejecutar las simulaciones OTA con una fuente de pruebas controlada y manifiesto firmado.
5. Instalar únicamente con `adb install -r` la APK verificada en Skyworth y Samsung, si se autoriza y después de verificarla.
6. Probar visualmente descarga, progreso, cancelación, instalación oficial y resultado posterior en ambos equipos.
7. Generar evidencias antes/después y repetir `git diff --check` antes de cualquier commit/push.

## Recomendación

No publicar ni preparar una Release instalable todavía. El código OTA requiere una compilación Android y pruebas físicas reales antes de considerarse terminado.
