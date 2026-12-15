# ALERTA EC — Informe final Fase 10.33

Fecha de preparación: 2026-12-15  
Rama: `validation/phase-10-4`  
Package: `com.clicktvdigital.alertaec`

## Dictamen provisional

**PARCIAL.** Se implementaron correcciones de código y recursos, y las verificaciones ligeras locales pasan. La aprobación funcional final depende de una ejecución exitosa del workflow cloud y de observar el APK en el Samsung autorizado. No se declara aprobada ninguna validación física todavía.

## Correcciones implementadas

- Se incrementó `versionCode` de 135 a 136 para permitir instalación de reemplazo; se conservó `versionName 0.1.33`, package y certificado.
- El manifest Release usa el foreground seguro de ALERTA EC para `android:icon` y `android:roundIcon`, evitando los webp genéricos de `res_fork` que contenían el robot Android.
- Banco Pichincha usa el PNG profesional RGBA transparente y la UI dejó de añadir fondo blanco y borde artificial.
- La tarjeta de lluvia ya no reutiliza el bloque horario actual como si fuera la próxima hora.
- El detalle EPMAPS muestra código, nombre, distancia, milímetros y hora de consulta, y aclara que una estación cercana no representa automáticamente toda la ubicación del usuario.
- La recomendación de fenómeno no clasificado dejó de ser una frase genérica: informa que no existe un fenómeno confirmado y pide revisar actualización y avisos oficiales.
- El workflow de validación cloud ahora espera `versionCode 136`, comprueba el icono empaquetado y conserva artefactos con identificación de Fase 10.33.

## Archivos modificados

- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/kotlin/org/breezyweather/alertaec/AlertaEcRecommendations.kt`
- `app/src/main/kotlin/org/breezyweather/alertaec/observation/QuitoRainGauges.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/HeaderViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/main/adapters/main/holder/RainNowViewHolder.kt`
- `app/src/main/kotlin/org/breezyweather/ui/support/SupportSection.kt`
- `scripts/test_alerta_ec_phase6.py`
- `scripts/validate_phase10_31.sh`
- `.github/workflows/alerta-ec-release-test.yml`

## Pruebas ejecutadas

| Prueba | Estado | Evidencia |
|---|---|---|
| Regresiones estáticas | **APROBADO** | `scripts/test_alerta_ec_phase6.py`: 43/43 |
| Sintaxis Python | **APROBADO** | `python3 -m py_compile scripts/*.py` |
| Sintaxis shell | **APROBADO** | `bash -n scripts/validate_phase10_31.sh` |
| Espacios y errores de patch | **APROBADO** | `git diff --check` |
| Graphify | **APROBADO** | 13.323 nodos y 37.610 relaciones después de la actualización |
| Gradle unit tests | **PENDIENTE** | Debe ejecutarse en GitHub Actions |
| Lint BasicRelease | **PENDIENTE** | Debe ejecutarse en GitHub Actions |
| APK BasicRelease | **PENDIENTE** | Debe ejecutarse en GitHub Actions |
| Firma, certificado, package, ABI, icono empaquetado y SHA-256 | **PENDIENTE** | Depende del APK cloud |

No se ejecutó Gradle ni se instaló Android SDK en Termux.

## Resultado cloud y APK

La primera ejecución cloud de esta fase fue `49652171884`. Compilación, pruebas unitarias y lint pasaron; falló la verificación añadida del icono porque suponía que `aapt dump badging` conservaría el nombre simbólico del recurso. La comprobación se corrigió para validar la declaración `application-icon` y el recurso compilado dentro del APK. Debe repetirse el workflow.

Estado final: **PENDIENTE** de la nueva ejecución de `.github/workflows/alerta-ec-release-test.yml`.

La segunda ejecución `49674271793` quedó **FALLIDA** antes de compilar por restauración inválida de la caché `platform-tools` y resolución transitoria del plugin Kotlin DSL. Se eliminó esa ruta de caché y se cambió la clave a `v2`.

La tercera ejecución `49675645166` completó compilación, pruebas unitarias y lint, pero falló la verificación por asumir un nombre de archivo no conservado por el empaquetado de recursos. La comprobación se redujo a `application-icon` y recursos de identidad empaquetados; la inspección visual del icono sigue requiriendo launcher físico.

- APK generado: pendiente.
- SHA-256: pendiente.
- JUnit y logs: pendientes de artefactos cloud.
- Certificado esperado: se conserva `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.

## Validación física

**BLOQUEADA.** `adb devices -l` mostró únicamente `emulator-5554`, aunque el modelo reportado es `SM_G990U2`. Ese identificador está explícitamente excluido por las instrucciones del proyecto. No se usó para instalar, capturar evidencias ni aprobar el Samsung. El dispositivo autorizado debe aparecer como `192.168.100.166:5555`; Skyworth debe aparecer como `192.168.100.11:5555`.

Por esta razón todavía no hay evidencia física válida de launcher, Home, notificaciones, mapa, TTS, widgets, pagos ni navegación D-pad.

## Pendientes y riesgos reales

- Ejecutar y corregir cualquier fallo real de Kotlin, recursos o lint reportado por Actions.
- Verificar en APK que `aapt dump badging` resuelva `ic_launcher_foreground_safe` y que el launcher Samsung no conserve caché del icono anterior.
- Confirmar en dispositivo autorizado que la transparencia de Pichincha se ve correctamente en tema claro y oscuro.
- Comprobar visualmente las capas INAMHI/WMS con respuestas reales; la existencia de la capa y su leyenda no se considera aprobación.
- La hora de EPMAPS disponible en esta integración es la hora de consulta/cache de la respuesta; el proveedor no expone una marca de tiempo de pluviómetro documentada en el JSON utilizado.

## Dictamen final

La implementación de código de esta iteración está **PARCIALMENTE APROBADA** por las pruebas estáticas. La fase completa permanece **PENDIENTE** hasta obtener un APK cloud verificable y **BLOQUEADA para la validación física** mientras no aparezcan los seriales ADB autorizados.
