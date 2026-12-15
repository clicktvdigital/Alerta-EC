# ALERTA EC — Auditoría de instalaciones Android TV

Fecha: 2026-12-15

## Diagnóstico Skyworth

Dispositivo consultado explícitamente con `adb -s 192.168.100.11:5555`:

- Modelo: `SWTV-20SA` (`SW4H_B`)
- ABI: `armeabi-v7a`
- Estado: conectado

Paquetes encontrados:

| Variante | Package name | versionCode | versionName | Firma interna ADB |
|---|---|---:|---|---|
| Release | `com.clicktvdigital.alertaec` | 134 | 0.1.32 | `29782d25` |
| Debug | `com.clicktvdigital.alertaec.debug` | 130 | 0.1.28-r1 | `f18f085f` |

La firma interna de Package Manager muestra que Release y Debug no usan el mismo certificado: Release usa `29782d25` y Debug usa `f18f085f`. El SHA-256 criptográfico de ambos APK no se afirmó en esta auditoría porque el entorno local no dispone de `apksigner`; la firma de producción debe validarse con el APK Release cloud y el certificado esperado del workflow.

## Diagnóstico Samsung

Dispositivo consultado explícitamente con `adb -s 192.168.100.166:5555`:

- Modelo: `SM-G990U2`
- ABI: `arm64-v8a`
- Estado: conectado
- Instalado: sólo `com.clicktvdigital.alertaec`
- Release instalada: `versionCode=134`, `versionName=0.1.32`
- Debug: no instalado
- Firma interna ADB de Release: `29782d25`

## Causa de las dos aplicaciones

En `app/build.gradle.kts`:

- `defaultConfig.applicationId = "com.clicktvdigital.alertaec"`
- Debug agrega `applicationIdSuffix = ".debug"`, por lo que produce `com.clicktvdigital.alertaec.debug`.
- Debug agrega además `versionNameSuffix = "-r${getCommitCount()}"`.
- Release conserva `com.clicktvdigital.alertaec`, es no-debuggable y usa la configuración de firma de producción cuando están disponibles sus credenciales.

El manifest principal comparte la etiqueta y expone `LAUNCHER` y `LEANBACK_LAUNCHER`; como los package names son distintos, Android TV muestra dos entradas independientes aunque ambas se llamen ALERTA EC.

## Datos y configuraciones

Las variantes no comparten datos. Android separa por `applicationId` el directorio de datos, la base `breezyweather.db`, SharedPreferences, archivos, permisos, WorkManager, widgets y notificaciones. El código configura la base SQLDelight con el mismo nombre lógico `breezyweather.db`, pero cada package obtiene su propio almacenamiento privado.

No debe intentarse migrar cambiando el package name ni desinstalando antes de respaldar/validar datos. La actualización OTA sólo puede reemplazar una instalación cuando conserva package name y certificado compatibles.

## Qué instalación conservar

Debe conservarse Release (`com.clicktvdigital.alertaec`) como aplicación oficial. En el Skyworth, ambas instalaciones observadas son anteriores al código actual `0.1.33`/`versionCode 135`: Release es más reciente que Debug (`0.1.32` frente a `0.1.28-r1`), pero ninguna contiene todavía la actualización de Fase 10.10/10.11.

Debug debe permanecer sólo para entornos de desarrollo separados. No se desinstaló ninguna aplicación, no se borraron datos y no se instaló ningún APK durante esta auditoría.

