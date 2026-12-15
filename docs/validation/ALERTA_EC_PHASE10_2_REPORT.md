# ALERTA EC — Informe Fase 10.2

Fecha: 2026-12-15  
Repositorio: `/data/data/com.termux/files/home/Alerta-EC`  
Rama de trabajo: `alerta-ec`  
Referencia local preparada: `validation/phase-10-2`

## 1. Estado

Estado: **APROBADO — paquete local preparado; validación remota aún no ejecutada**.

La rama `validation/phase-10-2` se creó únicamente como referencia local al mismo `HEAD`. No contiene un commit nuevo: los cambios locales siguen sin registrar y se transfieren mediante el paquete reproducible. No se creó rama remota, no se hizo push y no se modificó GitHub.

## 2. Estado Git y respaldos

El árbol conserva los cambios acumulados de las fases anteriores. Los workflows de publicación siguen modificados como ya estaban y no fueron sobrescritos.

Hashes actuales de publicación:

- `.github/workflows/alerta-ec-descargas.yml`: `fb127b9cea7d25a70afe559d69c89464570dc042af8472bb1a2a0d6ff729f338`
- `.github/workflows/alerta-ec-release.yml`: `f0bbc7438f5426d541a41dd6759ab4eb5cd8706c39c9809cded2cafe4f06dda8`

Respaldos verificados:

- Fase 9: `825a40879783287504d8fd82e0a6c388c6cb7c748d5c5de65d6c1c1e16a82b7a`.
- Fase 10: `702312ea0e8d5bf5cebc98f3cba337c491cb86414113a9aa5e36b8a88fdcd855`.
- Fase 10.1: `5c6f233b9c23e376e400c4764840807a922d15404b35da2a8e8e523d3f298a8c`.

## 3. Paquete reproducible

Script:

`scripts/prepare_alerta_ec_phase10_2_bundle.sh`

Ejecución:

```bash
scripts/prepare_alerta_ec_phase10_2_bundle.sh
```

Artefactos generados:

- `build/alerta-ec-phase10-2-bundle/files.txt`
- `build/alerta-ec-phase10-2-bundle/alerta-ec-phase10-2-local-tree.tar.gz`
- `build/alerta-ec-phase10-2-bundle/SHA256SUMS`

Resultado actual:

- Archivos incluidos: `2662`.
- SHA-256 del paquete: `bb142cb16c6d0081c6a9c00854447a3f3c3de3844dec690b1721143eb20fb470`.
- Incluye archivos rastreados y cambios no rastreados relevantes, incluyendo el workflow local de validación, documentación, migraciones locales, pruebas y scripts.
- Excluye únicamente este informe Fase 10.2 para evitar una dependencia circular entre su contenido y el SHA-256 del propio paquete; el informe no es necesario para compilar.
- Incluye `gradlew`, `gradle/wrapper`, `buildSrc`, módulos, recursos y configuración del proyecto.

Exclusiones automáticas:

- `.git/`, `build/`, `.gradle/` y artefactos ignorados.
- `local.properties`.
- `*.jks`, `*.keystore`, `*.p12`, `*.pem`, `*.key`.
- `.env` y `google-services.json`.
- Material que contenga marcadores de claves privadas.

El script aborta si detecta material de clave privada en los archivos que va a transferir.

## 4. Archivos y cambios incluidos

El manifiesto del paquete contiene todo el árbol local necesario para validar el proyecto, incluyendo:

- Código Kotlin/Java de `app`, `domain`, `maps-utils`, `ui-weather-view` y `weather-unit`.
- `buildSrc`, catálogo de versiones, Gradle Wrapper y scripts de compilación.
- Recursos XML, layouts, drawables, iconos adaptativos y notificaciones.
- Pruebas JVM existentes y regresiones locales.
- Migraciones y pruebas SQL locales, sin ejecución remota.
- Scripts de validación ADB, landing, APK y regresiones.
- `.github/workflows/alerta-ec-validation.yml`.
- Informes de validación y documentación local.
- Los dos workflows de publicación, solo para conservar el árbol completo; no se ejecutan desde la validación.

No se incluyen credenciales, keystores, secretos, cachés ni APK generadas.

## 5. Seguridad de ejecución

El workflow de validación local tiene `workflow_dispatch`, `permissions: contents: read`, condición de repositorio y solo tareas de validación. Genera únicamente APK debug temporal y artefactos con retención limitada.

Los workflows de publicación apuntan a la rama `alerta-ec`; una futura rama `validation/phase-10-2` no activa sus triggers `push` de esa rama. Aun así, no se debe ejecutar `workflow_dispatch` de publicación desde ningún contexto.

El APK esperado en validación debe tener:

- Package debug: `com.clicktvdigital.alertaec.debug`.
- `applicationId` de producción intacto en código: `com.clicktvdigital.alertaec`.
- Firma debug temporal, nunca firma de producción.
- ABI verificadas mediante `aapt`.
- SHA-256 guardado como artefacto, sin distribuirlo como Release.

## 6. Procedimiento remoto posterior

Este procedimiento requiere autorización posterior para cualquier push y no se ejecutó:

1. Crear un commit temporal en una rama autorizada que contenga el árbol del paquete, sin secretos.
2. Hacer push únicamente a `validation/phase-10-2`.
3. Abrir manualmente `ALERTA EC - Validacion Android sin publicacion`.
4. Confirmar que el job usa Java 17, SDK 37 y Build Tools exactos.
5. Revisar logs de validadores, JVM, pruebas Android, Kotlin, Lint y APK debug.
6. Descargar únicamente artefactos temporales de GitHub Actions.
7. No ejecutar `alerta-ec-descargas`, `alerta-ec-release` ni Pages.

La ejecución no puede validar el código local mientras no exista una referencia remota del paquete; no se activó por respeto a la restricción de no push.

## 7. Eliminación de la rama temporal

Después de terminar la validación, y solo si no hay trabajo pendiente:

```bash
git switch alerta-ec
git branch -D validation/phase-10-2
```

Si en el futuro se crea una rama remota con autorización explícita, su eliminación separada sería:

```bash
git push origin --delete validation/phase-10-2
```

Este último comando no se ejecutó y requiere autorización expresa. La eliminación local no debe hacerse hasta conservar los logs y artefactos necesarios.

## 8. Pruebas realizadas

- `git diff --check`: **APROBADO**.
- Validación estática existente: **APROBADO — 40/40**.
- Scripts y recursos XML: **APROBADO** en fases anteriores y repetible con el paquete.
- Contenido del tarball: **APROBADO**, workflows de validación y publicación presentes; secretos/keystores/build ausentes.
- Compilación Android: **BLOQUEADA** localmente por falta de SDK 37.
- Ejecución remota: **PENDIENTE**, requiere referencia remota y autorización de push.

## 9. Riesgos

- Los cambios sin commit no pertenecen formalmente a una rama Git; el paquete es la fuente reproducible hasta que exista un commit temporal autorizado.
- Una ejecución manual incorrecta podría disparar un workflow de publicación; debe seleccionarse exclusivamente el workflow de validación.
- No se ha comprobado que `build-tools;37.0.0` esté disponible en el runner; el workflow debe fallar explícitamente si no existe, sin sustituirlo silenciosamente.
- No hay APK nueva para pruebas en Smart TV ni Samsung.

Conclusión: **PAQUETE LOCAL PREPARADO — VALIDACIÓN REMOTA Y RELEASE SIGUEN BLOQUEADAS.**
