# ALERTA EC — FASE 10.20: CIERRE PROFESIONAL MULTIDISPOSITIVO

## Dictamen

**Estado: PARCIALMENTE COMPLETADA. No aprobada para publicación.**

Se preservaron las correcciones locales de las fases anteriores y se añadió una mejora visual localizada para la escala de Binance en Android TV. La causa del desvío inicial de Samsung a “Lugares” está demostrada y su corrección permanece en `MainActivity.kt`. Sin embargo, la APK instalada en los dispositivos continúa siendo Release 0.1.33 / versionCode 135, anterior a los cambios locales. Por ello, ninguna corrección local se declara visualmente aprobada en hardware.

No se desinstalaron aplicaciones, no se ejecutó `pm clear`, no se borraron datos, no se modificaron secretos/keystores/certificados, no se cambió el package y no se publicó una Release.

## Estado inicial y conservación

- Repositorio: `~/Alerta-EC`.
- Rama: `validation/phase-10-4`.
- HEAD: `8102ff6d7`.
- Package: `com.clicktvdigital.alertaec`.
- Versión de referencia: `0.1.33` / `135`.
- `git diff --check`: **APROBADA**.
- Cambios locales previos conservados; no se creó commit ni se hizo push.
- Informes 10.16–10.19, arquitectura, auditorías y evidencias existentes fueron revisados.

Archivos de código locales modificados al cierre:

- `app/src/main/AndroidManifest.xml`
- `app/src/main/kotlin/org/breezyweather/ui/main/MainActivity.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/fragments/HomeFragment.kt`
- `app/src/main/kotlin/org/breezyweather/ui/support/SupportSection.kt`

Se conservaron también `artifacts/` y los informes de fases anteriores.

## Correcciones aplicadas

### Arranque y ubicación

En `MainActivity.kt` se mantiene la eliminación de la apertura automática de `ManagementFragment` cuando `validLocationList` está temporalmente vacío durante la carga asíncrona. Esa condición era la causa demostrada del flujo Samsung Introducción → Omitir → Lugares.

En `HomeFragment.kt` se mantiene el fallback a `currentLocation` y el título de ubicación adaptativo con truncamiento controlado. Esto permite mostrar sector/ciudad junto al menú cuando la lista persistida todavía no emitió su primer valor.

### Rendimiento D-pad

En `HomeFragment.kt` se mantiene el cambio de `smoothScrollBy` a `scrollBy` síncrono para el desplazamiento principal y el revelado de tarjetas. La corrección evita colas de animaciones durante ráfagas de teclas; no toca red, base de datos ni cálculos meteorológicos.

### OTA

En `AndroidManifest.xml` se mantiene `REQUEST_INSTALL_PACKAGES` para el flujo de instalación oficial iniciado por el usuario. No se ha validado OTA extremo a extremo en esta fase.

### Logotipos de pago

En `SupportSection.kt` se ajustó únicamente la escala máxima por marca:

- PayPhone: máximo de `420.dp`.
- Binance: `420.dp` en teléfono y `640.dp` en TV.
- Pichincha: `520.dp` en teléfono y `600.dp` en TV.

La escala usa `ContentScale.Fit`; no se deforman las proporciones. Pichincha sigue usando `alertaec_marca_pichincha_profesional`, que es un PNG RGBA transparente. No se añadió `Box` blanco ni borde negro forzado.

## Auditoría UI/UX — criterio emil-design-eng

| Before | After | Why |
|---|---|---|
| Escala casi uniforme para marcas con proporciones diferentes | Límite independiente por marca y dispositivo | Evita logos pequeños o espacio vacío sin deformarlos |
| Binance tenía poca presencia relativa en TV | Mayor ancho efectivo solo en TV | Mejora lectura a distancia manteniendo proporción |
| Pichincha disponía de un recurso transparente profesional, pero las pruebas históricas esperaban un fondo blanco | Se conserva el recurso transparente y se evita el marco | Cumple el requisito visual actual y evita un recuadro innecesario |
| D-pad usaba desplazamientos animados en rutas repetitivas | Desplazamiento síncrono | Las acciones repetidas deben sentirse inmediatas; no se anima una interacción de alta frecuencia |
| Sección de aportes extensa y anidada | Se conserva funcionalidad; la reorganización completa queda pendiente | Requiere captura antes/después y regresión visual en teléfono/TV |

Inspección de recursos:

- Pichincha profesional: `840x177`, RGBA con transparencia.
- Pichincha sobre blanco: recurso alternativo no utilizado por `SupportSection`.
- Binance limpia: `337x70`, RGBA.
- PayPhone: vector `140x20dp`, relación horizontal original.
- Cóndor de Acerca de: inspeccionado con alas completas; la validación del launcher real queda pendiente.

## Meteorología y mapa

Graphify ubicó las relaciones principales:

- `RainNowViewHolder.rainSummary()` y `forecastInputs()` generan el resumen visible.
- `AlertaEcRainRisk.evaluate()` calcula el índice 0–100 y razones.
- `QuitoRainGauges` obtiene observación EPMAPS/P03.
- `InamhiPointForecast` obtiene acumulación WRF y temperatura cuando el proveedor responde.
- `HourlyViewHolder`, `DailyViewHolder` y sus adaptadores presentan los pronósticos.
- `MapFragment`, `MapActivity`, `InamhiLayerStatus` y los proveedores WMS controlan capas y estado del mapa.

Hallazgos:

- La probabilidad, la intensidad y la acumulación están modeladas como valores distintos.
- P03 aparece identificado en el código como estación `P03 - Rumihurco Machángara`; no debe presentarse como una magnitud sin nombre.
- El resumen de lluvia todavía puede mostrar varios bloques informativos consecutivos; no se modificó a ciegas porque requiere datos reales y captura visual de la tarjeta.
- La disponibilidad de WMS/GeoServer y la activación efectiva de capas requieren prueba runtime con APK candidata y red operativa.
- No se aprobó noche/día, nubosidad, rayos, satélite, GOES, NASA ni INAMHI únicamente por existencia de clases.

## Graphify

Se ejecutaron consultas focalizadas antes de revisar los componentes y `graphify update .` después de modificar `SupportSection.kt`.

Resultado final:

- 13.126 nodos.
- 37.042 relaciones.
- 952 comunidades.
- Advertencias: faltan extractores para JSON, Python, Bash y SQL; esas áreas no están completamente representadas.

## Agentes especializados

Las auditorías se ejecutaron con alcances separados y sin edición simultánea sobre los mismos archivos.

- Android Architect: causa del arranque Samsung confirmada; Hilt, WorkManager, FileProvider y OTA integrados sin cambio de firma/package.
- UI/UX Design Engineer: recomendó escalas independientes por marca, mayor Binance en TV y revisión posterior del launcher adaptativo.
- Android TV Specialist: la respuesta del Skyworth requiere validación con APK nueva; D-pad/foco siguen parcialmente pendientes.
- Mobile Specialist/QA: Samsung físico identificado; no hay aprobación de navegación completa, widgets, TTS, notificación real ni OTA.
- Weather/Map Specialist: relaciones de fuentes y limitaciones WMS identificadas; no se inventaron datos.
- OTA/Security: package, certificado, ABI y run cloud anterior verificados; el manifiesto remoto actual no permite aprobar OTA.
- Release Auditor: no se encontraron cambios locales en package, secretos, keystore o workflows de publicación.

## Dispositivos físicos

### Skyworth — `192.168.100.11:5555`

- Estado ADB: `device`.
- Modelo: `SWTV-20SA`.
- ABI: `armeabi-v7a`.
- Package: `com.clicktvdigital.alertaec`.
- Versión instalada: `0.1.33`, `versionCode 135`.
- Firma instalada: token `29782d25`; certificado de producción conocido: `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- Secuencia agrupada de seis teclas: `20 19 22 21 23 4`.
- Tiempo medido por llamada ADB: 1.116–3.110 ms reportados por el dispositivo/host, aproximadamente 1,1–3,1 s; incluye transporte y procesamiento remoto, no es una métrica pura de UI.
- `gfxinfo`: 174 frames con jank, 100 % en esa sesión; P50 28 ms, P90 57 ms, P95 150 ms, P99 1.750 ms.
- Resultado: **FALLIDA para fluidez de la sesión actual; PENDIENTE para validar la corrección local**.

### Samsung — `192.168.100.166:5555`

- Estado ADB: `device`.
- Modelo: `SM-G990U2`.
- ABI: `arm64-v8a`.
- Package: `com.clicktvdigital.alertaec`.
- Versión instalada: `0.1.33`, `versionCode 135`.
- Firma instalada: token `29782d25`; coincide con el certificado de producción conocido.
- Secuencia agrupada de seis teclas: primer evento 756 ms por arranque; posteriores 75–119 ms.
- `gfxinfo`: 1 frame con jank, 3,45 %; P50 6 ms, P90 15 ms, P95/P99 200 ms.
- PSS/RSS observado en una lectura: 204.368/287.148 KB.
- Resultado: **PENDIENTE para validar navegación y ubicación de la APK nueva**.

No se utilizó `emulator-5554`.

## Seguridad, Release y OTA

Verificación conocida de la Release instalada/anterior:

- Package: `com.clicktvdigital.alertaec`.
- VersionName/versionCode: `0.1.33 / 135`.
- Certificado SHA-256: `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- ABI Skyworth: `armeabi-v7a`.
- ABI Samsung: `arm64-v8a`.

Run cloud anterior `49482528032` (`alerta-ec-release-test.yml`) fue exitoso, pero corresponde al commit anterior `7478227bf` y no contiene los cambios locales de navegación, ubicación, D-pad ni escala de Binance.

El manifiesto remoto auditado anuncia una versión antigua (`0.1.31/133`) y carece de `certificate_sha256` y `min_version_code`; por eso OTA queda **BLOQUEADA** para una aprobación completa. No se descargó ni instaló ninguna OTA.

No se ejecutó un workflow nuevo: los cambios siguen sin commit/push y el entorno local no tiene Android SDK. Ejecutar el workflow sobre el commit remoto anterior no validaría esta candidata; no se hizo una ejecución repetitiva o engañosa.

## Pruebas

| Prueba | Resultado |
|---|---|
| `python3 scripts/validate_alerta_ec.py` | **APROBADA** |
| `python3 scripts/test_alerta_ec_phase6.py` | **38/40; FALLIDA parcial** |
| `git diff --check` | **APROBADA** |
| Graphify query/update | **APROBADA con advertencias de extractores** |
| Package/versión/ABI/firma en ambos dispositivos | **APROBADA para APK instalada 0.1.33/135** |
| Rendimiento Skyworth | **FALLIDA en la sesión medida** |
| Rendimiento Samsung | **PENDIENTE de aprobación; jank bajo pero no se probó flujo completo** |
| JVM y Lint local | **BLOQUEADA** por falta de Android SDK/local.properties |
| BasicRelease local | **BLOQUEADA** por falta de Android SDK |
| APK con cambios Fase 10.20 | **PENDIENTE** |
| Instalación `adb install -r` de APK nueva | **NO EJECUTADA** |
| Intro → Omitir → Home en APK nueva | **PENDIENTE** |
| Ubicación visible en APK nueva | **PENDIENTE** |
| Mapas/capas runtime | **PENDIENTE/BLOQUEADA por APK y proveedor** |
| TTS/notificación/widget real | **PENDIENTE** |
| OTA completa con PackageInstaller | **BLOQUEADA** |

Las dos fallas estáticas de Pichincha son comprobaciones históricas que esperan explícitamente un fondo blanco y un borde negro. El requisito vigente pide eliminar ambos; el recurso actual utilizado es transparente. No se falsificó el resultado ni se introdujo un marco para hacer pasar una prueba obsoleta.

## Evidencias

Evidencias históricas conservadas:

- `artifacts/phase-10-17-evidence/samsung/`.
- `artifacts/phase-10-17-evidence/skyworth/`.
- `artifacts/phase-10-18-before.png`.
- `artifacts/phase-10-18-after-old-apk.png`.
- `artifacts/phase-10-18-home-old-apk.png`.
- `artifacts/ota-audit-installed/`.

No se presentan como evidencia de la nueva escala de Binance ni de las correcciones locales porque la APK modificada no se compiló ni instaló.

## Bloqueos y próximos pasos

1. Proporcionar Android SDK compatible en el entorno local o autorizar el flujo cloud con cambios confirmados.
2. Crear un commit revisado y autorizado; no se creó automáticamente.
3. Ejecutar exclusivamente `alerta-ec-release-test.yml` sobre ese commit.
4. Verificar APK, hash, package, versionCode, ABI y certificado.
5. Instalar con `adb install -r` en ambos dispositivos, sin borrar datos.
6. Capturar antes/después en Samsung y Skyworth.
7. Repetir navegación completa, mapas/capas, pagos, TTS, notificaciones, widgets y OTA.
8. Resolver la discrepancia de pruebas Pichincha actualizando el validador para comprobar transparencia real, no restaurando el marco blanco eliminado.

## Recomendación final

No publicar. La base local contiene correcciones razonables y verificadas estáticamente, pero falta la cadena crítica: compilación de la APK modificada, firma/hash, instalación controlada y evidencia visual/funcional real en ambos dispositivos.

