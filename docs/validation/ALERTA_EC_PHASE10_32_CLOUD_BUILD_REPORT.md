# ALERTA EC — Fase 10.32: migración de compilación y validación a la nube

Estado del cambio local: **VALIDADO EN GITHUB ACTIONS; VALIDACIÓN FÍSICA PENDIENTE**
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

**APROBADO.** Run [49639941771](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49639941771), commit `8b122a615822aaa99e2974bfa41586be5bdeaa8f`.

- Validación estática: **40/40 APROBADA**.
- `assembleBasicRelease`: **APROBADO**.
- `testBasicDebugUnitTest`: **APROBADO**, 342 pruebas completadas.
- `lintBasicRelease`: **APROBADO**.
- Firma, certificado, manifest, package, versiones, iconos y splits ABI: **APROBADOS por el workflow**.
- Artefactos cloud: **APROBADOS y retenidos 14 días**.

## APK generado y SHA-256

**APROBADO.** Artefacto `alerta-ec-phase10-32-143`:

```text
90385b76bdb396f8b24191f51013d75b9660b3c9cb4fdf3d84a92f1085eda5a5  alertaec-phone-arm64-v8a.apk
832062be28d2e68fad784efc635e0c15f80e62cccf8ed31425a9691722c91f7c  alertaec-phone-armeabi-v7a.apk
832062be28d2e68fad784efc635e0c15f80e62cccf8ed31425a9691722c91f7c  alertaec-tv-fhd-armeabi-v7a.apk
832062be28d2e68fad784efc635e0c15f80e62cccf8ed31425a9691722c91f7c  alertaec-tvbox-hd-armeabi-v7a.apk
```

El APK universal verificado conserva `com.clicktvdigital.alertaec`, `versionName 0.1.33`, `versionCode 135` y el certificado de producción esperado `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.

## Bloqueos

- La validación física Samsung/Skyworth no forma parte de GitHub Actions y sigue pendiente.
- El runner mostró la advertencia deprecación de Node.js 20 para `actions/cache@v4`; no bloqueó la ejecución.

## Protección aplicada

No se ejecutó Gradle en Termux, no se instaló SDK local, no se usó `clean`, `git reset` ni `git clean`, no se modificaron versiones, package, firma, secretos ni OTA. Se hicieron pushes explícitamente autorizados a `validation/phase-10-4`; no se publicó Release.
