# ALERTA EC — Informe Fase 10.3

Fecha: 2026-12-14  
Rama: `alerta-ec`  
Paquete: `com.clicktvdigital.alertaec`

## Dictamen

**BLOQUEADO para Release e instalación.** La identidad instalada fue comprobada
en ambos dispositivos. Se preparó localmente `0.1.32` / `versionCode 134` y se
ajustó el workflow aislado de prueba Release. No se generó ni instaló un APK
nuevo, porque los cambios siguen siendo locales y no se ejecutó ninguna
escritura remota.

## Identidad y firma instalada

| Dispositivo | Paquete | Versión | ABI | Certificado SHA-256 |
|---|---|---:|---|---|
| Skyworth `192.168.100.11:5555` | `com.clicktvdigital.alertaec` | `0.1.31` / `133` | ARMv7 | `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e` |
| Samsung `192.168.100.166:5555` | `com.clicktvdigital.alertaec` | `0.1.31` / `133` | ARM64 | `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e` |

Ambos usan el mismo certificado. DN observado: `CN=Ing. Richard Ontaneda,
OU=Desarrollo de Software, O=CLICK TV DIGITAL, L=Quito, ST=Pichincha, C=EC`.
No se expusieron contraseñas, claves privadas ni keystores.

Los SHA-256 de los APK extraídos fueron distintos —Skyworth
`6262a18a6c4db8e293ced0797c65bc289d0fe424a0d4f389f57e8c6b8ce6e8ec`, Samsung
`538536c90eb4ea236c10aceb861e436317474cb5295e7e90d2a35ba005fb19ee`—; esto
no contradice que compartan certificado.

## Secretos protegidos

`gh secret list` mostró estos nombres, sin leer sus valores:

- `ALERTAEC_KEYSTORE_B64`
- `ALERTAEC_KEY_PASSWORD`
- `ALERTAEC_STORE_PASSWORD`
- `ALERTAEC_SUPABASE_ANON_KEY`

Su existencia no demuestra que el keystore sea el correcto. El workflow lo
comprueba mediante `apksigner` y falla si el certificado no coincide.

## Cambios locales de esta fase

1. `app/build.gradle.kts`: se mantuvo el `applicationId`; `versionName` pasó a
   `0.1.32` y `versionCode` a `134`.
2. `.github/workflows/alerta-ec-release-test.yml`: se cambió Java 21 por Java
   17, se añadió instalación explícita de `platform-tools`, `platforms;android-37`
   y `build-tools;37.0.0`, y se exige la ruta exacta para `aapt`/`apksigner`.
3. Se creó este informe.

Los workflows de publicación permanecen conservados. Hashes observados:

- `alerta-ec-descargas.yml`: `fb127b9cea7d25a70afe559d69c89464570dc042af8472bb1a2a0d6ff729f338`.
- `alerta-ec-release.yml`: `f0bbc7438f5426d541a41dd6759ab4eb5cd8706c39c9809cded2cafe4f06dda8`.

Respaldo previo de Gradle:
`build/alerta-ec-phase10-3-preaudit/app-build.gradle.kts`, SHA-256
`1514b0afbc3d2c4d7fe433a4d2bf480ae5663ef92d5189dade08838bfa599efc`.

Paquete Fase 10.2 comprobado:
`build/alerta-ec-phase10-2-bundle/alerta-ec-phase10-2-local-tree.tar.gz`,
SHA-256 `bb142cb16c6d0081c6a9c00854447a3f3c3de3844dec690b1721143eb20fb470`.

## Configuración de compilación

- AGP `9.4.0`, Gradle Wrapper `9.7.1`, Kotlin declarado `2.4.20`.
- compile/target SDK `37`, Build Tools `37.0.0`.
- JVM/Kotlin JVM `17`.
- ABIs: `armeabi-v7a`, `arm64-v8a`, `x86`, `x86_64`.
- Variante Release prevista: `BasicRelease`.

Termux tiene Java 21 y Gradle 9.7.1, pero no un SDK Android utilizable con
`android.jar`, `aapt` y `apksigner` verificados. No se consideró válida una
compilación local.

## Pruebas

| Prueba | Estado | Resultado |
|---|---|---|
| `python3 scripts/validate_alerta_ec.py` | APROBADO | `VALIDACION ALERTA EC: OK` |
| `python3 scripts/test_alerta_ec_phase6.py` | APROBADO | `40/40` comprobaciones estáticas |
| `git diff --check` | APROBADO | Sin errores |
| `bash -n scripts/*.sh` | APROBADO | Sintaxis válida |
| `python3 -m py_compile scripts/*.py` | APROBADO | Sintaxis válida |
| Compilación Android local | BLOQUEADO | Falta SDK utilizable |
| APK Release `0.1.32/134` | BLOQUEADO | Requiere ejecución remota autorizada |
| Verificación `apksigner` del APK nuevo | BLOQUEADO | No existe APK nuevo |
| `adb install -r` | NO EJECUTADO | Requiere APK verificada y autorización |
| Pruebas funcionales de APK nueva | BLOQUEADO | No hay APK instalada |

La landing pública puede seguir mostrando `0.1.31`; eso describe la publicación
actual y no debe confundirse con el cambio local.

## Workflow remoto y compatibilidad

Existe `alerta-ec-release-test.yml` en GitHub y tuvo ejecuciones exitosas
anteriores, pero la última observada corresponde a SHA remota
`f3669482dde66137e4aea677e86d537207b8805b`, no al árbol local actual. No se
hizo push para activar una ejecución.

El workflow aislado compila `assembleBasicRelease`, comprueba paquete,
`versionName`, `versionCode`, certificado SHA-256 esperado y ambos splits ABI,
y entrega artefactos temporales durante 7 días. No crea Releases, tags, Pages
ni despliegues.

La actualización es candidata porque conserva el mismo paquete, usa
`134 > 133` y ambos dispositivos tienen el certificado esperado. La
compatibilidad efectiva queda **PENDIENTE** hasta validar el APK CI con
`apksigner`; después se requerirá autorización específica para:

```sh
adb -s 192.168.100.11:5555 install -r alertaec-tvbox-hd-armeabi-v7a.apk
adb -s 192.168.100.166:5555 install -r alertaec-phone-arm64-v8a.apk
```

Estos comandos no se ejecutaron.

## Pendientes y riesgos

1. Ejecutar el workflow en una referencia remota que contenga este árbol.
2. Confirmar disponibilidad real de `build-tools;37.0.0`; el workflow falla sin
   sustituirla silenciosamente.
3. Confirmar que el keystore protegido produce el certificado observado.
4. Obtener y verificar SHA-256 de los APK Release.
5. Autorizar la instalación ADB y probar navegación, meteorología, mapas,
   notificaciones, widgets, iconos, pagos, comunidad, reportes, foco D-pad,
   memoria, GPU, jank y logs.

## Estado final

**NO LISTA PARA RELEASE.** Firma e identidad instalada: **APROBADO**. APK nueva,
compilación cloud sobre este árbol, actualización real y pruebas funcionales:
**BLOQUEADO/PENDIENTE**. No hubo publicaciones, instalaciones, operaciones
remotas de escritura ni cambios en secretos o keystores.
