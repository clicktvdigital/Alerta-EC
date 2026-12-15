# ALERTA EC — Informe Fase 10.4

Fecha: 2026-12-15  
Rama local de validación: `validation/phase-10-4`  
Commit validado: `8d0b1c444b1b76a6b50d3b697627271599738adb`  
Paquete: `com.clicktvdigital.alertaec`

## Dictamen

**ACTUALIZACIÓN REAL PREPARADA PARA INSTALACIÓN CONTROLADA, NO INSTALADA.**

GitHub Actions compiló y verificó una Release `0.1.32`, `versionCode 134`,
firmada con el certificado original esperado. La actualización conserva el
`applicationId`, tiene `134 > 133` y es candidata a instalarse sobre ALERTA EC
`0.1.31/133` sin borrar datos.

La instalación queda pendiente de autorización posterior. No se instaló ni
desinstaló ninguna APK, no se borraron datos y no se cambiaron configuraciones
de dispositivos.

## 1. Integridad y transferencia

- Rama `alerta-ec`: conservada; no se modificó directamente.
- Rama temporal remota: `validation/phase-10-4`.
- Commit inicial de transferencia: `ad20fb079c609fafd3bebc026f3af892a5a9b84c`.
- Corrección de plataforma API 37: `fbdbb85bf676f588b460fc3e9bb710e5f127ef45`.
- Corrección de compilación Kotlin: `8d0b1c444b1b76a6b50d3b697627271599738adb`.
- Paquete reproducible actualizado: `build/alerta-ec-phase10-4-bundle/alerta-ec-phase10-2-local-tree.tar.gz`.
- SHA-256 del paquete: `3569edfd5371661438b7db31dbe72c69f279448f7a9a691a43d88448eea93e6e`.
- Archivos en el manifiesto del paquete: `2663`.
- El manifiesto excluyó credenciales, secretos, keystores, cachés y artefactos.

El keystore debug histórico `keystore/alerta-ec-debug.keystore` no se usó para
Release y fue excluido del paquete reproducible. El keystore de producción se
obtuvo exclusivamente desde secretos protegidos de GitHub Actions.

## 2. Configuración cloud utilizada

- Runner: Ubuntu 24.04.
- Java: 17.
- Gradle Wrapper: 9.7.1.
- AGP: 9.4.0.
- Kotlin declarado: 2.4.20.
- Android SDK: API 37.
- Plataforma instalada en el runner: `platforms;android-37.0`.
- Alias local creado para Gradle: `platforms/android-37 -> android-37.0`.
- Build Tools: `37.0.0`.
- Variante: `BasicRelease`.
- ABIs configuradas: `armeabi-v7a` y `arm64-v8a` (además de los perfiles
  existentes del proyecto).

La primera ejecución falló porque el runner publica API 37 con el nombre
`android-37.0`, no `android-37`. Se corrigió el workflow instalando la
plataforma API 37.0 y creando el alias de ruta requerido por Gradle. No se
redujo compileSdk ni targetSdk.

## 3. Ejecución GitHub Actions

- Workflow exclusivo: `alerta-ec-release-test.yml`.
- Ejecución: [49460269024](https://github.com/clicktvdigital/Alerta-EC/actions/runs/49460269024).
- Estado: **APROBADO**.
- Todas las etapas pasaron: SDK, Gradle, secretos de firma, compilación,
  verificación de APK y artefactos.
- Artefacto: `ALERTA-EC-v0.1.32-RELEASE-PRUEBA`.
- Retención: 7 días.
- No se ejecutaron workflows de publicación ni distribución en la rama temporal.
- No se creó Release, tag, despliegue Pages ni canal de distribución.

## 4. Firma e identidad

El workflow comprobó mediante `apksigner` el certificado esperado:

`06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`

Ese SHA-256 coincide con el certificado extraído previamente de ambos
dispositivos instalados: Skyworth ARMv7 y Samsung ARM64. No se imprimieron
contraseñas, claves privadas ni contenido del keystore.

El workflow también comprobó el package name, `versionName`, `versionCode` y
la firma de cada split ABI.

## 5. APK y SHA-256

Artefactos descargados localmente en:

`build/alerta-ec-phase10-4-artifacts/ALERTA-EC-v0.1.32-RELEASE-PRUEBA/`

| Archivo | SHA-256 |
|---|---|
| `Alerta-EC-v0.1.32.apk` | `76670e722516724cf6e660211b5cc54bbd76c838fe62d22fca591e9901bd9841` |
| `alertaec-phone-arm64-v8a.apk` | `17d5d079d2875d56d6c3a75ce41f03fe6b1c520627a909300e12df7ba9c18453` |
| `alertaec-phone-armeabi-v7a.apk` | `25986bde1ce8563e6a2839a76daddc794e3b30bff1ccaac829976a6a3d7ec8d9` |
| `alertaec-tv-fhd-armeabi-v7a.apk` | `25986bde1ce8563e6a2839a76daddc794e3b30bff1ccaac829976a6a3d7ec8d9` |
| `alertaec-tvbox-hd-armeabi-v7a.apk` | `25986bde1ce8563e6a2839a76daddc794e3b30bff1ccaac829976a6a3d7ec8d9` |

Los tres perfiles ARMv7 son idénticos por diseño del workflow; no se presentan
como binarios diferentes.

## 6. Correcciones aplicadas durante la validación

- Se corrigió la nomenclatura de la plataforma API 37 del runner.
- Se restauró una llave faltante en `MainAdapter`, que impedía declarar sus
  métodos `RecyclerView.Adapter`.
- Se puso en alcance `NotificationForecastSummary` para la notificación.
- Se añadió la cadena inglesa de accesibilidad de presión.
- Se mantuvo el `applicationId`, la firma, el alias, los permisos y los datos
  de producción sin cambios.

## 7. Pruebas

| Prueba | Estado | Resultado |
|---|---|---|
| Validación cloud Release | APROBADO | Workflow completado con éxito |
| Compilación `BasicRelease` | APROBADO | APK generada |
| Java 17 / Gradle 9.7.1 | APROBADO | Etapas cloud completadas |
| SDK 37 / Build Tools 37.0.0 | APROBADO | Instalados y usados |
| Firma `apksigner` | APROBADO | Certificado coincide |
| Package/versionado | APROBADO | `com.clicktvdigital.alertaec`, `0.1.32`, `134` |
| ABI ARMv7 y ARM64 | APROBADO | Splits verificados |
| `python3 scripts/validate_alerta_ec.py` | APROBADO | OK |
| `python3 scripts/test_alerta_ec_phase6.py` | APROBADO | 40/40 |
| Workflows de publicación en rama temporal | APROBADO | 0 ejecuciones |
| Instalación ADB | NO EJECUTADA | Prohibida en esta fase |
| Pruebas funcionales sobre APK nueva | PENDIENTE | Requieren instalación autorizada |

## 8. Instalación posterior — no ejecutada

Una vez autorizada expresamente la instalación, usar el APK correspondiente:

```sh
adb -s 192.168.100.11:5555 install -r alertaec-tvbox-hd-armeabi-v7a.apk
adb -s 192.168.100.166:5555 install -r alertaec-phone-arm64-v8a.apk
```

Antes de ejecutar, conservar los APK y sus SHA-256. Después deben probarse
inicio, navegación, meteorología, mapas, notificaciones, widgets, iconos,
pagos, comunidad, reportes, D-pad, BACK, memoria, GPU, jank y logs.

## Estado final

**Sí existe una actualización Release real, compilada y firmada, preparada para
instalación controlada sobre `0.1.31/133`, con el certificado original.**

**No está instalada y no se declara validada funcionalmente en dispositivos**
hasta ejecutar la instalación autorizada y las pruebas posteriores.

No se publicaron Releases, no se desplegó Pages, no se modificó la rama
`alerta-ec`, no se borraron datos y no se cambiaron configuraciones de los
dispositivos.
