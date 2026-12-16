# ALERTA EC — Informe final Fase 10.33

Fecha de preparación: 2026-12-15  
Rama: `validation/phase-10-4`  
Package: `com.clicktvdigital.alertaec`

## Dictamen

**APROBADO para compilación y validación estática cloud; PARCIAL para validación funcional multidispositivo.**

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
| APK BasicRelease | **APROBADO** | Run `49681072145` |
| Firma, certificado, package, ABI, iconos declarados y SHA-256 | **APROBADO** | Run `49681072145`; artefacto `alerta-ec-phase10-33-147` |

No se ejecutó Gradle ni se instaló Android SDK en Termux.

## Resultado cloud y APK

Run aprobado: `49681072145` — [GitHub Actions](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49681072145). Artefacto: `alerta-ec-phase10-33-147`.

- APK universal: `Alerta-EC-v0.1.33.apk`.
- SHA-256 universal: `c3c40d4dbbff3d04fb5e528165de0110d3af88298c270d2909775bd815c95428`.
- SHA-256 ARM64: `ef173777115b0b9094a90ee14126871448c2baecf8b3b136ee866ff027f4bb63`.
- SHA-256 ARMv7: `e3df18a816f620cd0dda05aec066685b87e2244697f6debec48984059fc17084`.
- Certificado de producción: `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`.
- Resultado: `assembleBasicRelease`, `testBasicDebugUnitTest`, `lintBasicRelease` y validación APK **APROBADOS**.
- El manifest desempaquetado confirma package, versionName `0.1.33`, versionCode hexadecimal `0x88` (136), `android:icon`, `android:roundIcon` y banner.

Las ejecuciones `49652171884`, `49674271793` y `49675645166` se conservaron como evidencia de correcciones del verificador y de la caché cloud.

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

La implementación y el APK cloud de esta iteración están **APROBADOS** en compilación, pruebas unitarias, lint, firma, identidad, versiones y ABI. La fase completa permanece **PARCIAL** porque la observación física del launcher, Home, mapa, notificaciones, TTS, widgets, pagos y D-pad está **BLOQUEADA** hasta que aparezcan los seriales ADB autorizados.
