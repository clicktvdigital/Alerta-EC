> **AVISO DE VIGENCIA (17-12-2026):** este archivo raíz es una copia histórica y contiene instrucciones antiguas (siete agentes, rama única `alerta-ec`, estado de versiones y pendientes previos). No usarlo como estado operativo. El punto de entrada vigente es [docs/CONTINUAR_AQUI.md](docs/CONTINUAR_AQUI.md) y la cartera priorizada es [docs/PLAN_MAESTRO_ALERTA_EC.md](docs/PLAN_MAESTRO_ALERTA_EC.md). Consultar esos dos archivos antes de cualquier acción; no borrar este archivo hasta revisar enlaces externos y referencias.

# 🧭 CONTINUAR AQUÍ — ALERTA EC

> **Documento principal de continuidad.** Leer antes de iniciar cualquier sesión con Codex, Claude Code, Termux/Fish o cualquier agente. No empezar desde cero ni crear estructuras paralelas.

**Actualizado:** 17-12-2026  
**Repositorio:** \`clicktvdigital/Alerta-EC\`  
**Rama canónica única:** \`alerta-ec\`  
**Package Android:** \`com.clicktvdigital.alertaec\`  
**Versión observada en Samsung:** \`0.1.35\` · \`versionCode 137\` (dato de diagnóstico, no asumir que es la última Release publicada).

---

## 1. 🧱 Fuente única de verdad

Todo el proyecto vive y se mantiene en la rama \`alerta-ec\`:

- Código Android Kotlin/Java, Views y Compose.
- Siete agentes especializados para Codex y Claude.
- Skills compartidas en \`.agents/skills/\`.
- Configuraciones específicas en \`.codex/\` y \`.claude/\`.
- Graphify y JCodeMunch.
- Android Automator local y Android Release Automator cloud.
- Workflows, pruebas, documentación, informes y decisiones técnicas.

**No crear ramas separadas** para skills, agentes, Automator, pruebas o correcciones. Las pruebas se ejecutan en runners cloud y sus APK/logs/capturas se guardan como artefactos temporales de GitHub Actions. Las Releases estables se identifican mediante tags \`vMAJOR.MINOR.PATCH\`, no con una rama release paralela. Una rama temporal solo se crea si el usuario lo solicita expresamente.

## 2. 🧠 Orden de lectura obligatorio

1. \`AGENTS.md\` — reglas generales, seguridad, arquitectura y validación.
2. \`COORDINACION_MULTIAGENTE.md\` — siete agentes, responsabilidades y secuencia.
3. \`.agents/skills/alerta-ec-multiagent/SKILL.md\` — orquestación de los agentes.
4. \`.agents/skills/android-release-automator/SKILL.md\` — puerta de calidad cloud.
5. \`.agents/skills/android-automator/SKILL.md\` — pruebas físicas ADB/UIAutomator.
6. Este documento — estado, decisiones y siguiente paso.

No inventar agentes ejecutados ni resultados. Si Codex/Claude no puede lanzar los siete agentes o falta una herramienta, marcar BLOQUEADO y explicar el motivo.

## 3. 👥 Equipo especializado

Los siete agentes oficiales se mantienen en \`.claude/agents/\` y \`.codex/agents/\`:

1. 🏗️ Android Architect — arquitectura, Kotlin, Compose, Views y persistencia.
2. 🎨 UI/UX Design Engineer — diseño, accesibilidad, estados y adaptación.
3. 📺 Android TV Specialist — D-pad, foco, scroll y pantallas de TV.
4. 📱 Mobile Specialist — táctil, widgets, notificaciones y móviles antiguos.
5. 🧪 QA Android — pruebas, regresión, capturas, logs y ANR.
6. 🌦️ Weather and Maps Specialist — fuentes meteorológicas, INAMHI y mapas.
7. 🔐 Security and Release Auditor — package, firma, ABI, OTA, secretos y publicación.

Cada agente debe leer sus skills pertinentes, trabajar con un alcance claro y entregar evidencia. El integrador principal consolida el diagnóstico y evita que dos agentes editen el mismo archivo.

## 4. 🔬 Herramientas de análisis y automatización

- **Graphify:** consultar arquitectura y relaciones antes de explorar el código; actualizar el grafo después de los cambios.
- **JCodeMunch:** indexar el repositorio y localizar símbolos antes de abrir archivos extensos. Si no está instalado o configurado, declararlo; no simular su uso.
- **Android Automator cloud:** \`.github/workflows/android-automator.yml\`. Compila Debug en GitHub Actions, ejecuta pruebas de humo con Appium/UiAutomator2 y Maestro, y guarda evidencias.
- **Android Automator físico:** \`.agents/skills/android-automator/SKILL.md\`. Usa ADB/UIAutomator para Samsung, Android TV y TV Box cuando haya dispositivos conectados y autorizados.
- **CI existente:** \`.github/workflows/alerta-ec-ci.yml\` y los demás workflows del repositorio. Revisar sus responsabilidades antes de duplicar tareas.

El Automator cloud inicial usa un emulador móvil x86_64. No equivale a probar físicamente un Samsung ARM64, Android TV 1080p o TV Box ARMv7 720p. Esos perfiles necesitan validación separada y evidencia propia.

## 5. 📱 Matriz obligatoria de compatibilidad

| Perfil | Arquitectura / pantalla | Qué comprobar |
|---|---|---|
| Móvil moderno | arm64-v8a | táctil, widgets, notificaciones, rotación, memoria, ANR |
| Móvil antiguo compatible | armeabi-v7a | arranque, memoria limitada, rendimiento y compatibilidad |
| Android TV | 1080p | D-pad, foco, legibilidad, banner, navegación y estabilidad |
| TV Box | ARMv7, 720p | ABI, resolución, memoria, mando y rendimiento |

No declarar compatible un perfil solo porque otro pasó. Si no existe el equipo o emulador apropiado, marcar BLOCKED/NOT RUN.

## 6. 🔁 Ciclo de trabajo obligatorio

### ① Diagnóstico
- Leer los documentos de continuidad y revisar \`git status --short --branch\`.
- Confirmar que la rama es \`alerta-ec\`; conservar cambios locales.
- Consultar Graphify y JCodeMunch cuando estén disponibles.
- Ejecutar los siete agentes en diagnóstico de solo lectura.
- Entregar hallazgos P0–P3 con rutas, símbolos, evidencia y pasos para reproducir.

### ② Plan e implementación
- El integrador crea un plan priorizado y asigna responsables.
- Acordar qué archivos se modifican; evitar ediciones concurrentes.
- Corregir primero errores críticos, luego compatibilidad, rendimiento, accesibilidad y mejoras visuales.
- Mantener la misma aplicación y el mismo package para los perfiles previstos.

### ③ Verificación intermedia
- Ejecutar validadores del proyecto, pruebas unitarias, lint disponible y compilación Debug.
- Ejecutar el Android Automator cloud.
- Revisar logs, capturas y jerarquía de interfaz.
- Corregir fallos y repetir las pruebas afectadas.

### ④ Validación física
- Seleccionar el ID ADB explícitamente cuando haya varios dispositivos.
- Registrar modelo, Android, ABI, resolución, densidad y versión instalada.
- Probar cada perfil real de la matriz.
- No instalar ni actualizar equipos personales sin autorización expresa.

### ⑤ Candidato y Release
- Reunir informe final con PASS/FAIL/BLOCKED/NOT RUN y enlaces a evidencias.
- Verificar package, versionCode/versionName, ABI, firma, SHA-256, OTA y datos existentes.
- Solo después de la aprobación del usuario preparar/publicar una Release etiquetada.
- Nunca publicar ni instalar automáticamente por el simple hecho de que CI esté verde.

## 7. 🧾 Reglas Git para no volver a confundirnos

- Rama permanente de trabajo: \`alerta-ec\`.
- No crear ramas \`test\`, \`testing\`, \`automator\`, \`skills\`, \`agents\` ni \`release\`.
- No mover skills ni agentes a repositorios separados.
- Usar GitHub Actions para pruebas; guardar APK Debug, logs y capturas como artefactos con retención limitada.
- Usar tags versionados para identificar Releases estables.
- Antes de cualquier operación Git, inspeccionar estado y cambios locales. Nunca usar comandos destructivos para “limpiar” sin revisar.

## 8. 💻 Comandos de referencia para Termux/Fish

\`\`\`fish
cd ~/Alerta-EC
git status --short --branch
git branch --show-current
git log -5 --oneline --decorate
\`\`\`

Validación local cuando el entorno tenga las herramientas necesarias:

\`\`\`fish
git diff --check
python scripts/validate_alerta_ec.py
./gradlew :app:testBasicDebugUnitTest --no-daemon
\`\`\`

Para dispositivos ADB, primero ejecutar \`adb devices -l\` y seleccionar el serial exacto. No usar \`adb shell\` sin \`-s SERIAL\` si hay más de un dispositivo.

## 9. 📌 Estado y siguiente punto de partida

- La base oficial del proyecto es \`alerta-ec\`.
- La integración del Android Release Automator se incorpora en esta misma rama.
- El primer workflow cloud debe terminar y sus resultados deben revisarse antes de considerarlo operativo.
- El alcance inicial de Appium/Maestro es emulador móvil; faltan escenarios específicos de Android TV y pruebas físicas ARMv7/ARM64.
- El PR experimental creado por error no debe convertirse en otra línea de desarrollo. La integración canónica debe quedar directamente en \`alerta-ec\`; cerrar el PR experimental después de comprobar que sus cambios están incorporados aquí.

### ▶️ Instrucción para la próxima sesión

**No empieces desde cero.** Lee este archivo, \`AGENTS.md\` y \`COORDINACION_MULTIAGENTE.md\`; comprueba el estado real de la rama \`alerta-ec\`, el workflow Android Automator y los artefactos de su última ejecución. Continúa desde los fallos y pendientes demostrables, coordina los siete agentes y conserva toda la estructura en esta única rama.

### 🛠️ Ajuste de compilación de descargas (17-12-2026)

- El workflow `.github/workflows/alerta-ec-descargas.yml` falló una vez resolviendo el marcador del plugin `org.gradle.kotlin.kotlin-dsl:6.7.3` en Plugin Portal, antes de compilar código. La verificación continua del mismo commit `b25116d024c47ead5a74e9ee719174322f1a78b4` terminó correctamente, lo que apunta a una falla transitoria de resolución externa, no a un error de Kotlin ni de la landing page.
- Se añadió al paso de compilación Release un máximo de tres intentos, con espera progresiva y `--refresh-dependencies` en los reintentos. Solo repite fallos reconocidos como descarga/repositorio; los errores reales de compilación se detienen sin reintentar.
- La publicación de GitHub Pages sigue dependiendo de que compile y verifique la firma. No se publica una página ni APK si el build falla.
- Pendiente: comprobar el nuevo ciclo CI → descargas → deploy y revisar hashes de los cuatro archivos. Los perfiles ARMv7 comparten actualmente el mismo binario por ABI; las páginas son perfiles de instalación, no cuatro variantes compiladas con código distinto.

### 🧰 Corrección adicional del Android Automator y reintentos Gradle (17-12-2026)

- El log de `android-automator.yml` mostró la causa exacta del fallo del emulador: el runner Linux no tiene aceleración KVM disponible y el emulador Android termina con `Software CPU emulation (-accel off) is not supported`.
- Se habilitó explícitamente TCG mediante `ANDROID_I_WANT_MY_TCG=yes` en el paso del emulador para permitir arranque por emulación de software en GitHub-hosted Ubuntu. Esta vía puede ser más lenta; el timeout de arranque se mantiene en 600 s.
- Se corrigió el workflow de descargas: el código de salida de Gradle ahora se captura inmediatamente después de cada pipeline `gradlew | tee` dentro de cada rama. Así el mecanismo de reintento distingue correctamente fallos temporales de errores reales.
- Pendiente de verificación: CI, Android Automator (arranque del emulador, Appium/Maestro) y publicación Pages. No declarar release lista hasta completar estas pruebas.

### Estabilización global de Gradle y CI (17-12-2026)

- El fallo más reciente del Automator ocurrió antes de las pruebas y del emulador: Gradle no resolvió el marcador publicado `org.gradle.kotlin.kotlin-dsl:6.7.3` en `buildSrc`. No era un fallo del Samsung ni de la app.
- Se prioriza Gradle Plugin Portal en `buildSrc/settings.gradle.kts`; Maven Central y Google quedan como respaldo para dependencias transitivas.
- Se añade `scripts/ci/gradle-retry.sh`, con máximo de tres intentos, espera progresiva y `--refresh-dependencies` en reintentos. Solo repite fallos de resolución/descarga; errores reales de compilación o tests se detienen.
- CI, Android Automator, descargas y Release estable usan el mismo envoltorio. Se amplía además el timeout/reintentos del Gradle Wrapper.
- Pendiente: verificar todas las ejecuciones posteriores a este commit y revisar el primer error si vuelve a fallar. No publicar ni instalar APK hasta que compile, firme y pase verificaciones.


### Diagnóstico corregido de CI y descargas (17-12-2026, revisión de logs)

- Corrección de diagnóstico: el error real de Gradle en el commit `c5a09e112700ac7f183bac91a6f66e6b1daaac92` no fue un marcador inexistente. Maven Central respondió HTTP 429 al descargar `org.jetbrains.kotlin:kotlin-gradle-plugin-api:2.4.0` y `kotlin-gradle-plugins-bom:2.4.0`; el Plugin Portal quedó deshabilitado después de ese error.
- Se incorpora el espejo de Maven Central alojado por Google (`maven-central.storage-download.googleapis.com/maven2/`) antes de Maven Central en los repositorios de `buildSrc`, manteniendo Plugin Portal para los marcadores de plugins.
- El workflow de descargas deja de dispararse automáticamente con `workflow_run`. Los registros demostraron que se ejecutaba contra SHA anteriores que no contenían `scripts/ci/gradle-retry.sh`, causando `No such file or directory` (127) y múltiples ejecuciones redundantes. Ahora solo se ejecuta manualmente sobre el SHA elegido, después de CI y Automator verdes.
- Estado observado: CI del commit `c5a09e1` falló por HTTP 429; Automator superó pruebas unitarias y compilación Debug y seguía con el emulador cloud. No declarar éxito hasta revisar su conclusión y el nuevo CI.
- No iniciar descargas/Pages ni Release hasta que la validación continua y el Automator del mismo SHA estén verdes.


---

## 10. 🧾 Bitácora de corrección CI/OTA — 17-12-2026

### Estado confirmado por logs (no por suposiciones)

- Rama de trabajo temporal actual: `feature/ota-automatico-integrado`. **No es la rama canónica**; la documentación del proyecto establece `alerta-ec` como única rama permanente. Antes de integrar, comparar los cambios y llevarlos a `alerta-ec` sin sobrescribir trabajo ajeno.
- Los workflows del commit `bb644b6b73c5f20af5f8bdc4fdd1eda3a8f67f39` terminaron en FAIL:
  - Verificación continua: run `50084226254`.
  - Android Release Automator: run `50084226199`.
- Ambos fallaron en la misma etapa de compilación Kotlin, no en ADB, emulador, firma ni descarga.
- Error raíz observado en `AppUpdateNotifier.kt:98`: referencia `AboutActivity` sin importar su clase. La clase existe en `org.breezyweather.ui.about.AboutActivity` y está declarada en el Manifest; faltaba el import Kotlin.
- El cambio anterior de OTA que leyó `WorkInfo.inputData` también fue corregido, pero esa no era la causa de estos dos FAIL más recientes. No confundir errores de ejecuciones distintas.

### Corrección aplicada

- Archivo: `app/src/main/kotlin/org/breezyweather/background/updater/AppUpdateNotifier.kt`.
- Se añadió el import explícito `org.breezyweather.ui.about.AboutActivity`.
- Commit de corrección: `ec8b340a7137561e4a98643a30d37b4ab730d35c`.
- **Estado de esta corrección: IMPLEMENTADA; compilación y pruebas posteriores todavía PENDIENTES.** No afirmar que está resuelta hasta ver los workflows del nuevo SHA en verde.

### Método obligatorio para cada nuevo RUN FAILED

1. No crear otro commit ni volver a lanzar workflows por intuición.
2. Obtener el SHA exacto del run fallido y comprobar que corresponde a la rama/commit que se está trabajando.
3. Consultar jobs y pasos; identificar el primer paso con `conclusion=failure`.
4. Descargar el log completo de ese job. Extraer el primer error real de compilador/test, no quedarse con el resumen final de Gradle.
5. Clasificar la causa: código Kotlin/API, prueba, recursos/Manifest, configuración Gradle/repositorio, firma/secreto, emulador/ADB o infraestructura externa.
6. Seguir la referencia hasta la clase, símbolo o configuración original. Verificar la clase/import, paquete, Manifest y usos relacionados antes de editar.
7. Consultar las skills aplicables: `systematic-debugging`, `android-autonomous-auditor`, `android-release-automator`, `testing-setup` y `post-patch-validation`. Usar los siete perfiles deterministas de `scripts/alerta-ec-multiagent.fish` como auditoría complementaria, no como sustituto de la compilación real.
8. Aplicar una corrección pequeña y secuencial. No permitir que dos agentes editen el mismo archivo.
9. Ejecutar primero las comprobaciones estáticas y pruebas enfocadas; después volver a ejecutar CI y Automator sobre **el mismo SHA corregido**.
10. Revisar todos los jobs y pasos. Si aparece otro error, repetir el diagnóstico desde el log nuevo. No ocultar fallos ni etiquetar como PASS lo que no se ejecutó.
11. No publicar APK, Release, tag ni instalar en Samsung/TV hasta que la puerta aplicable esté aprobada. Un emulador no sustituye las pruebas físicas.

### Orden de trabajo inmediato

1. Esperar y revisar los workflows disparados por el commit `ec8b340a7137561e4a98643a30d37b4ab730d35c`.
2. Si compilan, comprobar las pruebas JVM y después los siguientes pasos del Automator; si fallan, volver a los logs del primer paso fallido.
3. No abrir más ramas ni lanzar el workflow de descargas/Pages durante esta reparación.
4. Cuando el cambio OTA esté validado, integrar ordenadamente en `alerta-ec` y actualizar esta bitácora con SHA, run IDs, resultados y pendientes.
5. La meta funcional sigue siendo verificar la actualización OTA en Home, descargar en segundo plano, validar APK/firma/hash y solicitar instalación del usuario sin alterar la aplicación instalada ni sus datos.



---

## 11. 🧾 Bitácora de falla ADB/Emulador y endurecimiento del Automator — 17-12-2026

### Evidencia del RUN FAILED

- Run: `50085083518`.
- SHA probado: `ec8b340a7137561e4a98643a30d37b4ab730d35c`.
- Job: `Build + Native ADB/UIAutomator smoke tests`.
- Falló únicamente el paso `Run Android emulator with native ADB and UIAutomator smoke tests`.
- El log confirma que:
  - Las pruebas JVM terminaron correctamente.
  - La APK Basic Release se compiló correctamente.
  - El certificado de producción y el paquete se verificaron correctamente.
  - ADB instaló la APK: `Success`.
  - El paquete `com.clicktvdigital.alertaec` se lanzó y `pidof` encontró un proceso.
  - El fallo ocurrió después, al capturar pantalla: `Error opening file: /sdcard/alertaec-screen.png (Transport endpoint is not connected)`.
- Diagnóstico: pérdida del transporte ADB/emulador durante la captura diagnóstica posterior al arranque. No hay evidencia en este log de fallo de compilación, firma o instalación de la aplicación.

### Corrección aplicada

- Archivo: `scripts/android-automator/run-cloud-smoke.sh`.
- Commit: `cf6e83b288db74bfc6e5677f9ed4b7b29fe3459c`.
- Cambios:
  1. Añadir `ensure_adb()` con tres intentos de reconexión, espera del dispositivo y reinicio del servidor ADB cuando sea necesario.
  2. Captura de pantalla mediante `adb exec-out screencap -p`, en vez de escribir primero en almacenamiento compartido del emulador y luego hacer pull.
  3. La captura de pantalla pasa a ser diagnóstico no bloqueante; una desconexión transitoria no debe invalidar una instalación/arranque que ya pasó.
  4. Reintentar la captura UIAutomator tras recuperar ADB.
  5. Captura de memoria, logcat y actividad pasa a ser best-effort.
  6. Si ADB continúa desconectado y no puede recuperarse, el script falla con un mensaje explícito de transporte, no con un error engañoso de screenshot.
- Estado: **corrección enviada; validación posterior pendiente**.

### Disciplina para continuar

- No cambiar Kotlin ni firma por este fallo: el log confirma que esas etapas pasaron.
- No afirmar que Automator está verde hasta que el workflow termine con `conclusion=success`.
- Revisar la ejecución asociada al commit `cf6e83b...` y su primer paso fallido, si lo hubiera.
- La ejecución `50085152774` pertenece al SHA anterior `8f737a1...`; no valida la corrección ADB del commit `cf6e83b...`.
- No instalar en el Samsung ni integrar el PR hasta que el nuevo SHA complete CI y Automator satisfactoriamente.


---

## 12. 🧾 Cierre de fallos del Automator y preparación de APK instalable — 17-12-2026

### Ejecuciones revisadas y evidencia real

- SHA `cf6e83b288db74bfc6e5677f9ed4b7b29fe3459c`, run Automator `50091199892`: **SUCCESS**. Pasaron pruebas JVM, firma, verificación de paquete/versión/certificado, instalación, arranque, proceso, ADB y UIAutomator.
- SHA `9a8615971914e6ebd604a6ab78dae08697ef3fae`, run Automator `50091260234`: **FAIL** únicamente en smoke de emulador. Se descargó y examinó el artefacto `alerta-ec-android-automator-50091260234`.
- Evidencia de este FAIL: APK instalada correctamente (`Success`), paquete `com.clicktvdigital.alertaec`, versión `0.1.36`, code `138`; el emulador x86_64 Android 14 presentó presión CPU cercana al 90–100%, múltiples ANR en procesos del sistema/Google y el comando Monkey se abortó. `process-id.txt` quedó vacío. **No hay evidencia suficiente para afirmar que el fallo sea un bug de ALERTA EC ni un problema del ADB del Samsung.** La causa más probable es saturación del emulador cloud ejecutado en TCG/software, pero se volverá a medir con KVM.

### Correcciones agrupadas en este commit

1. Workflow `.github/workflows/android-automator.yml`:
   - Añadir habilitación de permisos KVM siguiendo la documentación del runner.
   - Usar aceleración de hardware cuando `/dev/kvm` esté disponible.
   - Activar `ANDROID_I_WANT_MY_TCG=yes` solo como fallback cuando KVM no exista/no sea accesible; ya no forzar TCG en todos los runners.
   - Subir el APK Basic Release firmado y verificado como artefacto independiente `alerta-ec-signed-apk-<run_id>`, incluso si la prueba de emulador posterior falla.
2. Script `scripts/android-automator/run-cloud-smoke.sh`:
   - No interpretar la salida de Monkey como prueba única de éxito/fracaso.
   - Esperar hasta 120 segundos y recuperar ADB antes de comprobar el proceso.
   - Si no aparece el proceso, conservar logcat, actividad, paquete y extracto de excepciones/ANR para diagnóstico.
   - No marcar PASS si el proceso no se confirma.

### Puertas de aceptación para la próxima versión de prueba

- CI del SHA exacto: SUCCESS.
- Automator del mismo SHA: SUCCESS.
- APK artefacto presente, no vacío, versión `0.1.36` / code `138`, paquete y certificado esperados.
- Prueba física Samsung por ADB: instalar como actualización encima de la app existente, sin desinstalar ni borrar datos; verificar mismo package y certificado; abrir Home; comprobar aviso de versión, notas de cambios, descarga en segundo plano y solicitud nativa de instalación.
- Android TV/ARMv7: mantener pendiente hasta prueba física específica; el emulador x86_64 no certifica compatibilidad con esos equipos.
- No crear Release/tag ni mover cambios a la rama canónica `alerta-ec` hasta completar estas puertas. La rama `feature/ota-automatico-integrado` sigue siendo temporal y el PR #11 permanece abierto.

### Orden de continuación obligatorio

1. Validar sintaxis del workflow YAML y del script Bash antes de esperar CI.
2. Crear un único commit atómico con script, workflow y bitácora.
3. Esperar CI y Automator del SHA nuevo; no disparar ejecuciones paralelas manualmente.
4. Descargar y verificar el artefacto APK producido por ese mismo run.
5. Si cloud emulator vuelve a saturarse, usar el artefacto diagnóstico para separar ANR global de crash del paquete. No suprimir el control de proceso ni convertir un fallo real en advertencia.
6. Solo tras ambas validaciones verdes, entregar la APK para instalación de actualización in-place en el Samsung mediante ADB.

---

## 13. Diagnóstico de «No hay actualizaciones» y candidato OTA 0.1.37 — 17-12-2026

### Síntoma comunicado en Samsung

- El usuario instaló la APK firmada de Actions `0.1.36`, `versionCode 138`.
- En «Acerca de → Buscar actualizaciones» el servidor respondió «No hay actualizaciones disponibles».
- El Home tampoco presentó el diálogo esperado.

### Causa raíz confirmada por arquitectura y publicación

1. La APK `0.1.36/code 138` era un artefacto de CI/Automator. Subirla como artefacto no publica una versión OTA en el canal público.
2. `ReleaseService.latest()` consulta primero `https://clicktvdigital.github.io/Alerta-EC/version.json`. Ese manifiesto se genera y publica mediante `.github/workflows/alerta-ec-descargas.yml`, que es `workflow_dispatch` manual y NO se ejecutó para el artefacto 0.1.36.
3. La última GitHub Release estable consultada es `v0.1.31`, inferior a la instalada. Por tanto, `GetApplicationRelease.isNewer()` correctamente devuelve `NoNewUpdate`. El comportamiento del servidor es correcto con los datos publicados; falta publicar el candidato como OTA.
4. La comprobación de Home llamaba `checkForUpdate(forceCheck = false)`, sujeta a un límite de 24 horas. Esto podía impedir una consulta al abrir la app aunque el manifiesto ya se hubiera actualizado.
5. `AppUpdateNotifier.promptUpdate()` enviaba la notificación a `AboutActivity`, no al Home, en contra de la experiencia acordada.

### Correcciones aplicadas en la rama temporal

- `MainActivityViewModel.kt`: la comprobación al volver a primer plano usa `forceCheck = true` y un debounce local de 60 segundos para evitar solicitudes duplicadas por callbacks de `onResume`.
- `AppUpdateNotifier.kt`: la notificación de actualización ahora abre `MainActivity`/Home.
- `HomeFragment.kt`: el texto de novedades se presenta con saltos de línea reales.
- `app/build.gradle.kts`: candidato incrementado de `0.1.36/code 138` a `0.1.37/code 139`, conservando package y firma.
- `docs/descargas/novedades.txt`: añadidas las novedades del flujo OTA integrado en Home.
- Estas correcciones están en `feature/ota-automatico-integrado`; todavía requieren CI, Automator y prueba física.

### Bloqueo de publicación que no debe ocultarse

- El manifiesto público `version.json` NO se actualiza por subir un APK como artefacto de Actions.
- Para que el Samsung con 0.1.36 detecte 0.1.37, primero debe compilarse y validarse el candidato 0.1.37 y luego ejecutarse el workflow manual `Alerta EC - Descargas directas (4 APK firmados)` sobre el SHA validado. Ese workflow publica los APK y el nuevo `version.json` en GitHub Pages.
- Esa publicación actualiza el canal público para todos los usuarios, no solo el Samsung de pruebas. No desplegarla sin confirmar que la candidata debe hacerse visible al público.
- Hasta que Pages sirva `version_code: 139`, el mensaje «No hay actualizaciones» para una instalación code 138 es esperado.

### Próximas puertas obligatorias

1. Terminar CI y Android Release Automator del SHA con 0.1.37/code 139.
2. Verificar APK firmada, package `com.clicktvdigital.alertaec`, certificate SHA-256 esperado, ABI y versionCode 139.
3. Aprobar el despliegue del workflow `alerta-ec-descargas.yml` al canal público; no confundirlo con un artifact privado de Actions.
4. Verificar el contenido publicado de `version.json`: `version=0.1.37`, `version_code=139`, APKs de cuatro perfiles, SHA-256 y certificado.
5. En Samsung, abrir ALERTA EC: Home debe mostrar las novedades y la acción «Descargar actualización». Descargar en segundo plano y solicitar la instalación nativa; no desinstalar ni borrar datos.
6. Verificar que la notificación de actualización abre Home y no About ni la landing.
7. Registrar el resultado físico ADB con el identificador explícito del Samsung.

---

## 14. Diagnóstico Automator 0.1.37: expectativas de versión desactualizadas — 17-12-2026

### Causa raíz confirmada

- Runs afectados: `50103932996`, `50104031191`, `50104064504` (tres ejecuciones del Android Release Automator).
- El workflow `.github/workflows/android-automator.yml` ejecutó correctamente Gradle: `BUILD SUCCESSFUL`.
- Las pruebas unitarias y la generación de `app-basic-universal-release.apk` finalizaron correctamente.
- El paso fallido fue `Verify production package, version and signing certificate`.
- El log muestra que el workflow todavía esperaba `EXPECTED_VERSION=0.1.36` y `EXPECTED_VERSION_CODE=138`, mientras `app/build.gradle.kts` ya define `versionName=0.1.37` y `versionCode=139`.
- Por tanto, el fallo fue una expectativa desactualizada del propio Automator, no un error de Kotlin, compilación, ADB, emulador ni desconexión del Samsung.
- El log confirma que apksigner reconoció una firma v2 y un único firmante. La comparación del certificado no produjo evidencia de mismatch; la detención ocurrió al validar la versión contra los valores antiguos.

### Corrección aplicada

- Actualizar `EXPECTED_VERSION` a `0.1.37` y `EXPECTED_VERSION_CODE` a `139` en `.github/workflows/android-automator.yml`.
- Mantener `EXPECTED_PACKAGE=com.clicktvdigital.alertaec` y el SHA-256 de certificado ya configurado; no relajar ni eliminar validaciones de identidad.
- Repetir CI y Automator sobre el nuevo SHA. No publicar Pages ni crear release hasta que ambos pasen.

### Lección para el proceso

Cada incremento de `versionName/versionCode` debe actualizar en el mismo cambio todos los contratos de validación, manifiestos de prueba, release notes y verificadores de APK. No se deben corregir estas fallas eliminando las comprobaciones.


---

## 15. Auditoría funcional real de 0.1.37 en Samsung/Android TV — 17-12-2026

### Hallazgo principal: se sobreinterpretó el PASS del Automator

Se descargó y examinó el artefacto `alerta-ec-android-automator-50113054806` (run `50113054806`, SHA `8405c6e364224e80a61bf05683d7992c9df2b2b5`).

Evidencia del artefacto:

- `smoke-summary.txt` limita expresamente los checks a boot del emulador, instalación, arranque y proceso vivo; screenshot, memoria y logcat eran best-effort.
- Dispositivo probado: `sdk_gphone64_x86_64`, Android 14, ABI x86_64, 1080x1920. No es Android TV, no es ARMv7 y no es Samsung físico.
- `installed-version.txt` confirma 0.1.37/code 139.
- `window.xml` contiene únicamente controles superiores y el contenedor de la lista; no prueba el recorrido de pantallas ni el funcionamiento de controles.
- `screen.png` muestra la introducción de ALERTA EC a pantalla completa, no Home. El Automator capturó la UI antes de que terminara la introducción.
- Por tanto, `SUCCESS` confirma instalación/arranque del paquete en un emulador cloud, pero NO valida funcionalmente Home, clima, mapas, sonidos, OTA en dispositivo físico, D-pad ni Configuración/Acerca de en Android TV.

### Hallazgo sobre el alcance real de 0.1.37

El compare entre la base `cb7383fa78e3b2180b818057f841b0869d3c4c07` y el commit publicado `8405c6e364224e80a61bf05683d7992c9df2b2b5` confirma que el cambio de versión contiene un solo commit. Sus cambios de aplicación se concentran en:

- comprobación OTA al volver a primer plano;
- diálogo de actualización en Home;
- descarga WorkManager y estado listo para instalar;
- notificación que abre Home;
- versión 0.1.37/code 139.

No modifica en ese commit el código de navegación D-pad, las fuentes meteorológicas, los mapas ni el motor de sonidos. La lista pública de novedades es acumulativa y mezcla capacidades previas con las novedades OTA; no debe presentarse como si todas hubieran sido implementadas en 0.1.37. Corregir el changelog en el siguiente ciclo de publicación para que refleje el diff real.

### Cobertura insuficiente de las pruebas físicas existentes

- `scripts/alerta_ec_tv_navigation.sh` solo envía DPAD_DOWN y DPAD_UP; no prueba LEFT, RIGHT, OK/ENTER ni BACK, ni verifica qué elemento recibió el foco.
- `scripts/alerta_ec_controlled_lab.py` mide secuencias DOWN/UP en MainActivity y confirma que el proceso siga en primer plano; no valida navegación en SettingsActivity/AboutActivity ni compara el foco antes/después.
- Los perfiles deterministas de `scripts/alerta-ec-multiagent.fish` deben ejecutarse en el clon Termux del usuario; no afirmar que se ejecutaron desde GitHub remoto.

### Corrección de calidad aplicada al Automator cloud

- Archivo: `scripts/android-automator/run-cloud-smoke.sh`.
- Commits: `df3fa2102aba31671de06c6c7f3a0da91a5b57e9` y `6a500bee05230b00ab4fc000b8d291a919175895`.
- Se añadió espera para que termine la intro de primer inicio (hasta 30 s de vídeo más las transiciones) antes de capturar pantalla.
- Screenshot pasa a ser evidencia obligatoria; si no se puede capturar, el smoke falla.
- UIAutomator bloqueado o incompleto deja de convertirse en `PASS_WITH_WARN`; ahora es fallo real.
- Se exige que la jerarquía contenga los controles principales `action_settings` y `recycler_view`.
- Este Automator sigue siendo una prueba cloud de arranque/Home en emulador x86_64; NO sustituye la aceptación física TV ARMv7 ni la prueba táctil Samsung.

### Próximo procedimiento obligatorio, sin generar APK a ciegas

1. Ejecutar en Termux `fish scripts/alerta-ec-multiagent.fish`; conservar los siete informes y registrar skills ausentes, Graphify/JCodeMunch WARN o PASS.
2. Ejecutar diagnóstico de solo lectura por separado en Samsung y TV con `fish scripts/alerta_ec_adb.fish --serial <serial> --out <directorio>`.
3. Reproducir el fallo real en el TV dentro de Configuración y Acerca de; capturar screenshot y UIAutomator mientras el foco está detenido, y guardar logcat.
4. Reproducir en Samsung la función que el usuario indica dañada; capturar pantalla, jerarquía, logcat y memoria.
5. Clasificar cada función como PASS/FAIL/BLOCKED/NOT RUN. No usar el PASS de compilación como PASS funcional.
6. Corregir primero el defecto reproducible en código, añadir prueba de regresión y ejecutar CI + Automator en el mismo SHA.
7. Probar físicamente la nueva candidata en ambos seriales con `adb install -r`; no desinstalar, no limpiar datos y no cambiar package/firma.
8. No publicar otra versión hasta que el usuario vea la corrección en ambos equipos y se documenten las pruebas.

### Estado honesto al cierre de esta auditoría

- Instalación 0.1.37 en Samsung y TV: CONFIRMADA por el usuario.
- CI/compilación/firma del commit publicado: PASS.
- Automator cloud de arranque: PASS, pero alcance limitado como se detalla arriba.
- Funcionalidad física Samsung: PENDIENTE de evidencia específica.
- Navegación D-pad física Android TV: PENDIENTE de evidencia específica.
- Corrección funcional de los defectos que el usuario observa: PENDIENTE de reproducir y localizar.
- No generar ni publicar 0.1.38 hasta cerrar estas pruebas.
