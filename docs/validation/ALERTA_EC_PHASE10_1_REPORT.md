# ALERTA EC — Informe Fase 10.1

Fecha: 2026-12-15  
Ruta: `/data/data/com.termux/files/home/Alerta-EC`  
Rama: `alerta-ec`  
ApplicationId: `com.clicktvdigital.alertaec`

## 1. Dictamen

Estado: **BLOQUEADO — no se generó APK local**.

La causa exacta sigue siendo la ausencia de un Android SDK configurado con `platforms/android-37/android.jar`. `ANDROID_HOME` y `ANDROID_SDK_ROOT` están vacíos. Gradle falla antes de compilar en `:app:testBasicDebugUnitTest` con:

`SDK location not found. Define a valid SDK location ... local.properties`.

No se instalaron componentes en Termux, no se descargaron binarios, no se instaló APK y no se modificaron dispositivos.

## 2. Configuración real del proyecto

- AGP: `9.4.0` (`gradle/libs.versions.toml:6`).
- Gradle Wrapper: `9.7.1` (`gradle/wrapper/gradle-wrapper.properties`).
- Kotlin declarado: `2.4.20`.
- compileSdk/targetSdk: `37`.
- minSdk: `24`.
- Build Tools configurado: `37.0.0`.
- Java/JVM target del proyecto: `17` (`AndroidConfig.kt:12-14`).
- applicationId: `com.clicktvdigital.alertaec`.
- versionName/versionCode: `0.1.31` / `133`.
- ABIs: `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`.

La documentación oficial de AGP 9.4 indica JDK 17, API máxima 37 y Gradle mínimo 9.6; por tanto, Gradle 9.7.1 y Java 17 son la combinación reproducible elegida para la validación. También indica Build Tools predeterminado 36.0.0; el proyecto fija 37.0.0, por lo que CI debe comprobar que ese paquete exacto esté publicado antes de considerarlo disponible.

## 3. Workflow de validación

Archivo: `.github/workflows/alerta-ec-validation.yml`.

Se corrigió localmente, con respaldo previo, para:

- Usar Java 17.
- Fijar `android-actions/setup-android` a `138b5fb1cf087fdb4c5f3c621466fe304d0cf2e3` (`v4.0.3`).
- Fijar `reactivecircus/android-emulator-runner` a `4c44018e59b437e86cdfc41da381398f93ed8808` (`v2`).
- Mantener SHA ya fijados para checkout, setup-java, setup-gradle y upload-artifact.
- Instalar únicamente `platform-tools`, `platforms;android-37` y `build-tools;37.0.0` mediante `sdkmanager` oficial.
- Ejecutar validadores, suite JVM, pruebas unitarias Android, compilación Kotlin, Lint y APK debug temporal.
- Verificar package debug, ABI y SHA-256 del APK.
- Subir solo artefactos temporales con retención de 7 días.
- Ejecutar instrumentación únicamente si aparece `app/src/androidTest`.

El workflow local no está en GitHub: `gh run list --workflow alerta-ec-validation.yml` devuelve HTTP 404. No se hizo push para activarlo.

## 4. Acciones remotas consultadas

La cuenta GitHub está autenticada con permisos `repo`/`workflow`, pero solo se hicieron consultas de lectura.

Resultados remotos relevantes:

- `Alerta EC - Verificacion continua`: última ejecución visible exitosa el 2026-12-11, sobre código anterior.
- `Alerta EC - Validación JVM aislada`: ejecuciones antiguas, no validan este árbol local.
- `Alerta EC - Prueba Release firmada sin publicar`: ejecuciones antiguas exitosas, no validan estos cambios.
- No existe ejecución remota de `alerta-ec-validation.yml`.

## 5. Pruebas ejecutadas localmente

| Prueba | Estado | Resultado |
|---|---|---|
| `python3 scripts/validate_alerta_ec.py` | APROBADO | Validación OK |
| `python3 scripts/test_alerta_ec_phase6.py` | APROBADO | 40/40 comprobaciones |
| `git diff --check` | APROBADO | Sin errores |
| `bash -n scripts/*.sh` | APROBADO | Sin errores |
| `python3 -m py_compile scripts/*.py` | APROBADO | Sin errores |
| Parseo de recursos XML | APROBADO | 425 XML |
| Landing/descargas | APROBADO | 0 fallos, referencia pública 0.1.31 |
| Gradle `:app:testBasicDebugUnitTest` | BLOQUEADO | Falta SDK/android.jar |
| Lint | BLOQUEADO | No ejecutable sin SDK |
| APK debug | BLOQUEADO | No se llegó a tarea de empaquetado |
| Instrumentación | BLOQUEADO | Sin APK y sin `androidTest` |

No hay APK temporal ni SHA-256 de APK que informar. No se debe confundir el AAPT2 aislado de layouts de fases anteriores con una compilación Android completa.

## 6. Dispositivos

Ambos respondieron en modo lectura:

- Skyworth `SWTV-20SA`: Android 11/API 30, `armeabi-v7a`, v0.1.31/versionCode133.
- Samsung `SM-G990U2`: Android 16/API 36, `arm64-v8a`, v0.1.31/versionCode133.

No se instaló APK, no se borraron datos y no se modificaron configuraciones. Las pruebas funcionales de código local permanecen **BLOQUEADAS**.

## 7. Correcciones y archivos

Corrección de Fase 10.1:

- `.github/workflows/alerta-ec-validation.yml`: Java 17 y acciones externas fijadas por SHA.
- `docs/validation/ALERTA_EC_PHASE10_1_REPORT.md`: este informe.
- `build/alerta-ec-phase10-1-preaudit/alerta-ec-validation.yml`: respaldo previo.
- `build/alerta-ec-phase10-1-preaudit/SHA256SUMS`: SHA-256 del respaldo `5c6f233b9c23e376e400c4764840807a922d15404b35da2a8e8e523d3f298a8c`.

No se modificaron `alerta-ec-descargas.yml` ni `alerta-ec-release.yml`, secretos, keystores, certificados, applicationId ni versiones.

## 8. Próximo paso reproducible

En una rama remota autorizada, ejecutar manualmente `ALERTA EC - Validacion Android sin publicacion`. El orden esperado es:

1. Runner Ubuntu 24.04.
2. Java 17.
3. SDK oficial y verificación de disponibilidad real de `platforms;android-37` y `build-tools;37.0.0`.
4. Validadores estáticos.
5. Suite JVM y pruebas Android.
6. Kotlin, Lint y APK debug.
7. Verificación de package debug, versionado, ABIs y SHA-256.
8. Conservación de informes como artefactos temporales.

Si `build-tools;37.0.0` no existe en el repositorio SDK del runner, el job debe fallar explícitamente; no se debe sustituir silenciosamente por 36.0.0 ni reducir compileSdk.

## 9. Estado final

- Código local: conservado.
- Correcciones anteriores: conservadas.
- Workflows de publicación: conservados.
- Workflow de validación local: corregido y no publicado.
- Compilación Android: **BLOQUEADA**.
- APK temporal: **NO GENERADA**.
- Firma de producción: intacta y no utilizada.
- Operaciones remotas de escritura: ninguna.
- Release: **NO APROBADA**.
