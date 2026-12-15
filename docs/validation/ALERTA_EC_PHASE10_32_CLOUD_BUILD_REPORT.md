# ALERTA EC — Fase 10.32: migración de compilación y validación a la nube

Estado del cambio local: **CONFIGURADO; ejecución remota pendiente**
Rama: `validation/phase-10-4`
Versión conservada: `0.1.33` / `versionCode 135`
Informe base: `docs/validation/ALERTA_EC_PHASE10_31_FINAL_REPORT.md`

## Configuración implementada

Se mejoró exclusivamente `.github/workflows/alerta-ec-release-test.yml`:

- `workflow_dispatch` para ejecución manual.
- Ejecución automática en `push` sobre `validation/phase-10-4`.
- Runner `ubuntu-latest`, timeout de 75 minutos y `concurrency` con cancelación de ejecuciones obsoletas.
- Java leído desde `.github/.java-version` (`21`).
- Gradle Wrapper `9.7.1`.
- Kotlin `2.4.20`.
- Android Gradle Plugin `9.4.0`.
- `compileSdk`/`targetSdk` 37 y `minSdk` 24.
- Android SDK package `platforms;android-37.0`, con alias local `android-37`, y Build Tools `37.0.0`.
- Caché de Gradle y caché de plataforma/Build Tools Android.
- Instalación automática de licencias y dependencias Android.
- Pruebas `:app:testBasicDebugUnitTest`.
- Lint `:app:lintBasicRelease`.
- Generación `:app:assembleBasicRelease`.
- Validación de package, versionName, versionCode, certificado SHA-256, firma APK, manifest, iconos y splits ABI.
- Artefactos retenidos 14 días: APKs, `SHA256SUMS.txt`, resultados JUnit, reportes Android, logs y resumen cloud.
- No se añadió ningún paso de publicación de GitHub Release, Pages u OTA.

Los secretos de firma sólo se leen en GitHub Actions, se escriben en `local.properties` efímero y el keystore no se incluye en artefactos.

## Auditoría de workflows existentes

- `alerta-ec-release-test.yml`: era manual, compilaba Release y verificaba firma; no tenía ejecución automática ni conservación completa ante fallos.
- `alerta-ec-validation.yml`: validación Android separada, también manual; no se reutilizó para evitar duplicar el flujo Release solicitado.
- `alerta-ec-release.yml`: publica Releases estables; no se modificó ni se ejecutó.
- `alerta-ec-descargas.yml`: despliega GitHub Pages; no se modificó ni se ejecutó.
- Otros workflows de CI/debug/JVM permanecen fuera del alcance.

## Pruebas realmente ejecutadas localmente

- Consulta Graphify previa a la auditoría: **APROBADA**.
- Auditoría Git y workflows: **APROBADA**.
- Parser Ruby YAML sobre el workflow modificado: **APROBADO**.
- `git diff --check`: **APROBADO**.
- Gradle en Termux: **NO EJECUTADO**, por la protección de esta fase.
- Android SDK en Termux: **NO INSTALADO**.

## Resultado de compilación remota

**PENDIENTE.** Todavía no se ha ejecutado el workflow en GitHub Actions, por lo que no existe resultado remoto, APK candidata ni SHA-256 verificable en esta fase local.

## APK generado y SHA-256

**PENDIENTE.** Se generarán y publicarán únicamente cuando el workflow cloud complete `assembleBasicRelease` y la verificación de firma. No se inventan hashes ni se reutilizan artefactos históricos.

## Bloqueos

- Requiere ejecutar el workflow en GitHub Actions con los secretos existentes de firma configurados.
- Si falta cualquiera de `ALERTAEC_KEYSTORE_B64`, `ALERTAEC_STORE_PASSWORD` o `ALERTAEC_KEY_PASSWORD`, la compilación se marcará como fallida y conservará logs/reportes.
- La validación física Samsung/Skyworth no forma parte de GitHub Actions y sigue pendiente.

## Protección aplicada

No se ejecutó Gradle en Termux, no se instaló SDK local, no se usó `clean`, `git reset` ni `git clean`, no se modificaron versiones, package, firma, secretos ni archivos funcionales de la fase 10.30/10.31. No se hizo push ni publicación.
