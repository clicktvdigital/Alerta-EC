# ALERTA EC — Diagnóstico de dispositivos físicos

Fecha: 2026-12-15

## Identificación ADB

Se verificó `adb devices -l` y se consultaron los dispositivos mediante sus identificadores explícitos. `emulator-5554` fue tratado únicamente como emulador y no se usó para el diagnóstico físico.

### Skyworth — `192.168.100.11:5555`

- Conectividad TCP al puerto 5555: APROBADA.
- `adb connect`: ya conectado.
- Estado ADB: `device`.
- Modelo: `SWTV-20SA` (`SW4H_B`).
- ABI: `armeabi-v7a`.
- `com.clicktvdigital.alertaec`: `versionCode 134`, `versionName 0.1.32`, firma interna ADB `29782d25`.
- `com.clicktvdigital.alertaec.debug`: `versionCode 130`, `versionName 0.1.28-r1`, firma interna ADB `f18f085f`.

Resultado: el Skyworth tiene dos instalaciones distintas. Release es la más reciente de las dos, pero ambas son anteriores a `0.1.33`/`135`.

### Samsung — `192.168.100.166:5555`

- Conectividad TCP al puerto 5555: APROBADA.
- `adb connect`: ya conectado.
- Estado ADB: `device`.
- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a`.
- `com.clicktvdigital.alertaec`: `versionCode 134`, `versionName 0.1.32`, firma interna ADB `29782d25`.
- `com.clicktvdigital.alertaec.debug`: no instalado.

## Firma y SHA-256

El Package Manager confirma que Release y Debug del Skyworth tienen firmas diferentes; sólo Release corresponde a la identidad oficial. El SHA-256 criptográfico exacto del APK instalado no se afirmó aquí porque el entorno local no dispone de `apksigner`. La validación criptográfica completa debe hacerse con la APK Release generada por GitHub Actions y el certificado esperado del workflow.

## Seguridad de la auditoría

No se instalaron APK, no se actualizaron paquetes, no se desinstaló ninguna aplicación y no se borraron datos. La recomendación operativa es conservar Release y mantener Debug sólo en dispositivos de desarrollo; cualquier unificación de datos debe planificarse antes de retirar Debug.

