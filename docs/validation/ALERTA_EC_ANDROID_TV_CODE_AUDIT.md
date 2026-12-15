# ALERTA EC — Diagnóstico del código Android TV

Fecha: 2026-12-15

## Identidad de variantes

Configuración comprobada en `app/build.gradle.kts`:

| Variante | `applicationId` | `versionName` | `versionCode` | Firma |
|---|---|---|---:|---|
| Release | `com.clicktvdigital.alertaec` | `0.1.33` | `135` | Certificado de producción cuando están disponibles los secretos |
| Debug | `com.clicktvdigital.alertaec.debug` | `0.1.33-r<commit-count>` | `135` | No usa la firma Release; `signingConfig = null` |

Debug obtiene el package distinto por `applicationIdSuffix = ".debug"`. Release no tiene sufijo y conserva el package oficial. Debug también usa `versionNameSuffix = "-r${getCommitCount()}"`.

## Manifest y Android TV

El manifest compartido usa `${applicationId}` para authorities, permisos e intents. La actividad principal declara `MAIN`, `LAUNCHER` y `LEANBACK_LAUNCHER`, por lo que ambas variantes son aplicaciones visibles en Android TV cuando están instaladas simultáneamente. La etiqueta puede ser la misma, pero Android las distingue por package name.

## Datos y configuraciones

Aunque ambas variantes usan nombres lógicos como `breezyweather.db` y varias SharedPreferences comunes en el código, Android las almacena bajo espacios privados separados porque los package names son diferentes. También quedan separados permisos, WorkManager, archivos, caché, widgets y notificaciones. No existe intercambio automático de datos entre Debug y Release.

## Instalación oficial

Debe conservarse Release (`com.clicktvdigital.alertaec`) como aplicación oficial. Debug debe existir sólo en entornos de desarrollo. No se debe cambiar el `applicationId` Release ni el certificado, porque OTA requiere la misma identidad de package y firma.

## Estado de mejoras recientes

El código actual contiene `versionName 0.1.33` y `versionCode 135`, pero la inspección física mostró que las instalaciones son anteriores. La Release instalada es más nueva que Debug; ninguna de las dos corresponde todavía al código actual de Fase 10.10/10.11.

