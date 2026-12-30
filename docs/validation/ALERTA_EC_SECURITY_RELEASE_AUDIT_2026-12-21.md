# ALERTA EC — auditoría Security and Release

Fecha de registro: 2026-12-30
Rama/HEAD: `testing` / `92d7bc411`
Alcance: AndroidManifest, permisos/exported, OTA, integridad, dependencias y CI/CD. Solo lectura más validaciones nuevas; no se cambiaron secretos, firma, `applicationId`, versión ni workflows activos.

## Evidencia de herramientas

- Graphify: `graphify query` y `path/explain` localizaron `AppUpdateInstaller`, `OtaReadyPolicy`, `OtaWorkSelection`, `OtaDownloadResumePolicy`, `ReleaseService` y las pruebas OTA antes de leer sus fuentes.
- JCodeMunch: índice `local/Alerta-EC-0065bea8`; búsquedas por esos símbolos y por `WeatherContentProvider` ejecutadas. El orquestador reportó el índice incremental sin cambios.
- Orquestador determinista: nueve perfiles PASS en `build/alerta-ec-multiagent/20261230-123030`; `validate_alerta_ec.py` y `git diff --check` PASS. No son agentes LLM.
- CodeQL/Semgrep: no ejecutados; `codeql` y `semgrep` no están instalados localmente. No se instalaron herramientas.
- Supply-chain collector: no ejecutado; el skill solo cubre npm, PyPI y Go, mientras este repositorio es un proyecto Android/Gradle. `gradle/libs.versions.toml` queda como revisión manual, sin instalar dependencias.
- R8 analyzer: leído, no ejecutado; la revisión no autoriza cambiar build files ni realizar instalaciones/builds adicionales.

## Hallazgos

### P0/P1 — ninguno confirmado

No se observó un bypass confirmado de firma/package durante la revisión estática. `AppUpdateInstaller` restringe el origen HTTPS, exige SHA-256, tamaño, `versionCode` superior, `applicationId`, certificado fijado y ABI antes de entregar la APK al instalador del sistema.

### P2 — OTA-001: la APK lista para instalar no se vuelve a hashear

- Archivo/símbolo: `app/src/main/kotlin/org/breezyweather/background/updater/OtaReadyPolicy.kt:7`, `OtaReadyPolicy.verifiedFile`; consumidor `OtaWorkSelection.stillValid`.
- Evidencia: `verifiedFile` compara ruta canónica, existencia, tamaño, `sha256` en el nombre y `versionCode`, pero no recalcula SHA-256 del archivo ya verificado.
- Impacto: si un proceso con acceso al sandbox reemplaza la APK por bytes distintos con el mismo tamaño, la UI puede conservar el estado “lista” y abrir el instalador con un archivo cuya integridad ya no está demostrada en ese instante. La firma de Android sigue siendo una barrera independiente.
- Reproducción: descargar una APK válida; sobrescribir el archivo `cacheDir/updates/Alerta-EC-<sha>.apk` con contenido de igual longitud; invocar `OtaWorkSelection.stillValid`. La política actual puede devolver `true` por tamaño/ruta.
- Corrección recomendada: recalcular SHA-256 en `verifiedFile`/`stillValid` o centralizar una verificación criptográfica justo antes de construir el `installIntent`. Requiere cambio de código de producción fuera de esta tanda.
- Prueba: la regresión añadida cubre metadatos inválidos; la revalidación criptográfica de un archivo listo permanece PENDIENTE hasta autorizar el cambio de producción.

### P2 — OTA-002: `min_version_code` no es obligatorio en el generador

- Archivo/símbolo: `scripts/build_download_site.py:193`, construcción de `manifest["min_version_code"]`; consumidor `ReleaseService.fromDownloadSite` y `AppUpdateInstaller.download`.
- Evidencia: el generador emite `"min_version_code": None`, mientras el cliente lo trata como campo opcional y `scripts/alerta_ec_landing_check.py` lo marca como requisito en la auditoría remota.
- Impacto: una publicación puede omitir la barrera de compatibilidad mínima y ofrecer una actualización a clientes antiguos sin una decisión explícita del release owner.
- Reproducción: generar `version.json`, ejecutar `python3 scripts/validate_ota_manifest.py version.json` y observar el rechazo por `min_version_code` ausente.
- Corrección: suministrar un valor positivo y explícito en la entrada de release; no publicar un manifiesto que conserve `null`. El nuevo validador bloquea ese caso sin editar el manifiesto.
- Prueba: `scripts/tests/test_validate_ota_manifest.py::test_rejects_missing_minimum_version_before_publication`.

### P2 — PERM-001: proveedor meteorológico exportado con permiso `dangerous`

- Archivo/símbolo: `app/src/main/AndroidManifest.xml:49-57`, `WeatherContentProvider`.
- Evidencia: el provider está `android:exported="true"` y solo declara `android:readPermission="${applicationId}.READ_PROVIDER"`; el permiso propio se define con `protectionLevel="dangerous"`.
- Impacto: una aplicación instalada puede solicitar el permiso en runtime y consultar datos meteorológicos compartidos. Puede ser intencional por compatibilidad con widgets/consumidores, pero el alcance de lectura no es exclusivo de aplicaciones firmadas por ALERTA EC.
- Reproducción: instalar una aplicación de prueba, solicitar `${applicationId}.READ_PROVIDER` tras la concesión del usuario y consultar `${applicationId}.provider.weather`; confirmar si el contrato de data sharing permite esa lectura.
- Corrección: si el contrato exige confianza de primera parte, cambiar a `signature` y documentar consumidores autorizados; si el intercambio público es intencional, mantenerlo y añadir una prueba de minimización de columnas/URI. No se cambió el manifest en esta tanda.
- Prueba: revisión estática; prueba física no ejecutada.

### P3 — CI-001: acciones de `code-graph-audit.yml` no fijadas por SHA

- Archivo/símbolo: `.github/workflows/code-graph-audit.yml`, pasos `actions/checkout@v4`, `actions/setup-python@v5` y `actions/upload-artifact@v4`.
- Evidencia: los workflows de release/CI principales fijan acciones por commit, pero este workflow de auditoría conserva tags mutables.
- Impacto: un cambio upstream de una acción puede alterar la auditoría o introducir comportamiento no esperado cuando el workflow se ejecute.
- Reproducción: comparar los `uses:` del workflow con los pasos fijados por SHA en `alerta-ec-ci.yml`; no requiere ejecutar el workflow.
- Corrección: fijar cada acción de terceros a un commit verificado y mantener el comentario de versión. No se modificó ningún workflow activo.
- Prueba: inspección estática; CodeQL/Semgrep no disponibles localmente.

## Protección/regresión implementada

- `scripts/validate_ota_manifest.py` valida `version.json` sin red ni escritura: SemVer, `version_code`, `min_version_code`, commit, certificado, cuatro perfiles autorizados, nombres ABI, URLs HTTPS oficiales, SHA-256, tamaños y, opcionalmente, hash/tamaño de cada APK local mediante `--apk-root`.
- `scripts/tests/test_validate_ota_manifest.py` añade cuatro casos: manifiesto completo, `min_version_code` ausente, URL/hash malformados y divergencia de tamaño/hash local.
- `app/src/test/kotlin/org/breezyweather/background/updater/OtaReadyPolicyTest.kt` añade una regresión contra SHA malformado, tamaño no positivo y versionCode no superior.
- Uso no destructivo: `python3 scripts/validate_ota_manifest.py <site>/version.json --apk-root <site>/apk`.

## Estado de pruebas y publicación

- Ejecutado: orquestador determinista PASS, pruebas Python OTA 10/10 PASS y `git diff --check` PASS.
- La prueba JVM `./gradlew :app:testBasicDebugUnitTest --no-daemon` quedó BLOQUEADA porque `local.properties` apunta a un SDK inexistente; la compilación equivalente debe ejecutarse en GitHub Actions.
- No se ejecutó ADB, no se instaló APK, no se publicó OTA/Release, no se leyó ni expuso ningún valor secreto y no se cambió `applicationId`, firma, `versionCode` ni workflows.
