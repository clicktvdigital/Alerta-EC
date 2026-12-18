# ALERTA EC — Continuidad y candidato OTA 0.1.38 (140)

**Fecha de registro:** 2026-12-17 16:45 (America/Guayaquil)  
**Repositorio:** clicktvdigital/Alerta-EC  
**Rama de integración/pruebas:** `testing`  
**Rama estable de publicación:** `alerta-ec`  
**Versión instalada confirmada por el usuario:** `0.1.37`, `versionCode 139`  
**Versión candidata solicitada:** `0.1.38`, `versionCode 140`  
**Package:** `com.clicktvdigital.alertaec`

## 1. Punto exacto para continuar

No iniciar el proyecto ni repetir auditorías que ya tengan evidencia. Antes de cualquier cambio:
- Leer `AGENTS.md`, `docs/CONTINUAR_AQUI.md`, `COORDINACION_MULTIAGENTE.md`, este archivo y `docs/PLAN_MAESTRO_ALERTA_EC.md`.
- Revisar rama, HEAD, árbol Git, PR #12, PR abiertos y estado de los workflows asociados al HEAD más reciente.
- Consultar Graphify y JCodeMunch si están disponibles. El fallo previo de Graphify por usar `--no-viz` está documentado; no repetir esa opción.
- Ejecutar los nueve perfiles del orquestador y registrar los skills realmente leídos, los ausentes y los informes generados. No presentar perfiles deterministas como agentes LLM.
- Termux/Fish se usa para Git, Graphify, JCodeMunch, Python de validación ligera, ADB, logs y portapapeles. Android SDK, Gradle, compilación y pruebas JVM se ejecutan en GitHub Actions/cloud. No instalar SDK ni compilar en el teléfono.

## 2. Organización de ramas solicitada

Mantener únicamente dos ramas permanentes:
- `testing`: integración, correcciones y validación antes de publicar.
- `alerta-ec`: rama estable/de publicación. No crear ramas adicionales por agente, skill, función, diagnóstico o release.

Las Releases se publican desde commits aprobados de `alerta-ec` usando tags versionados `vX.Y.Z`; la rama `alerta-ec` es la rama estable de release. No mantener una tercera rama `release/*`.

**Estado al registrar:** GitHub mostraba 22 ramas antes de crear `testing`. Se creó `testing` desde la base `alerta-ec`. El inventario aún contiene ramas históricas y de trabajo. No eliminarlas en bloque: primero comparar commits exclusivos, PR, archivos únicos y evidencia; integrar lo útil en `testing`, promover a `alerta-ec` y retirar ramas obsoletas de forma controlada. No borrar ramas con PR o cambios únicos pendientes.

## 3. Estado Git y Pull Requests

- `alerta-ec` base observada en `304406f6942bdd7725942eb72109576f7ea0120e`.
- `work/continuidad-y-graphify-20261217` tiene 52 commits por delante de `alerta-ec`, 0 por detrás, según comparación realizada el 17-12-2026.
- PR #12 (`work/continuidad-y-graphify-20261217` → `alerta-ec`) está abierto y en borrador. Contiene cambios de meteorología/riesgo, documentación de Amaru, nueve perfiles, automatización OTA, validadores y otras correcciones. No está integrado.
- PR #4 del reproductor NOAA fue fusionado en `alerta-ec` mediante commit `304406f`. No volver a copiar sus cambios.
- Comparación PR #12: revisar los 52 commits y sus archivos antes de integrar. Mantener la integración en `testing` y luego promoverla a `alerta-ec`.

## 4. Versión instalada y objetivo

- El usuario confirma que Samsung SM-G990U2 y Android TV SWTV-20SA ya tienen `0.1.37 (139)`. No volver a instalar esa versión ni presentarla como novedad.
- `app/build.gradle.kts` en el commit de PR #12 consultado declara `versionName = 0.1.37` y `versionCode = 139`.
- Objetivo siguiente: `0.1.38 (140)`. Antes de incrementarlo, implementar y probar los cambios aprobados, comprobar que no exista otro APK/OTA con el mismo código y actualizar Gradle, changelog, notas, manifiesto OTA y validadores en una sola tanda coherente.
- Mantener `applicationId`, certificado, keystore y secretos de producción. Verificar cuatro perfiles: teléfono ARM64, teléfono antiguo ARMv7, Android TV FHD ARMv7 y TV Box HD ARMv7. Verificar package, versionName, versionCode, firma y SHA-256 de cada APK.
- No publicar ni declarar OTA lista por el solo hecho de que CI esté verde. Confirmar que el manifiesto de actualización y las páginas de descarga apuntan a los APK del mismo candidato.

## 5. Nueve perfiles y skills

Perfiles existentes en la rama de integración:
1. Android Architect.
2. UI/UX Design Engineer.
3. Android TV Specialist.
4. Mobile Specialist.
5. QA Android.
6. Weather and Maps Specialist.
7. Security and Release Auditor.
8. Data and Territorial Specialist.
9. Performance and Reliability Specialist.

Hay nueve definiciones Claude y nueve TOML Codex en la línea de trabajo. El script `scripts/alerta_ec_autonomous.py` ejecuta nueve auditorías deterministas y carga los skills disponibles de `.agents/skills/`. No son nueve modelos LLM autónomos: Codex/Claude se podrán usar más adelante, pero deben continuar desde estos documentos, commits y skills sin volver a empezar. En cada ejecución registrar perfiles, skills efectivamente cargados, ausentes, rutas analizadas, hallazgos y evidencias.

## 6. Evidencia CI disponible

- En el commit `d82b666650a2bbc411f21309984a18a1174f48b0`, CI run `50148497285` y Android Automator run `50148497360` quedaron SUCCESS según el registro previo. Son evidencia de ese commit, no sustituyen pruebas del HEAD actual.
- Para el HEAD del PR #12 `d21ba504dc9fe201acea723ed466c2b9e16ecb91`, el 17-12-2026 estaban en curso:
  - Android Release Automator: run `50164284355`.
  - Verificación continua: run `50164284388`.
- En la consulta de jobs, nueve perfiles deterministas y pruebas JVM habían terminado SUCCESS en CI; la compilación Kotlin Release seguía en curso. En Automator, pruebas JVM SUCCESS y compilación del APK firmado seguía en curso.
- Consultar la conclusión final y los artefactos de esos runs antes de repetirlos. No disparar builds redundantes ni cancelar una ejecución útil.

## 7. Requisitos de producto para la próxima OTA

### Paridad móvil / Android TV / TV Box
Una sola aplicación, mismo package, mismas fuentes y funciones meteorológicas. No crear dos productos diferentes. La adaptación se limita a interacción y presentación:
- Teléfono: táctil, gestos, controles compactos y diseño vertical.
- Android TV/TV Box: control remoto D-pad/OK/Back, foco muy visible, targets grandes, lectura a distancia y diseño horizontal.
- Los datos, pronósticos, alertas, mapas, reportes, explicaciones y funciones disponibles deben ser equivalentes entre dispositivos, salvo controles que solo correspondan al método de entrada.

### Bloques de pronóstico
- Corregir el reporte del usuario: en el teléfono se muestra el bloque horizontal de condiciones, pero faltan o no aparecen correctamente los bloques verticales por hora y por día.
- Recuperar y verificar los bloques horarios y diarios en el teléfono y en TV.
- Mostrar al menos 15 días de pronóstico diario. El changelog histórico documenta extensión de Open-Meteo hasta 16 días después de MET Norway; verificar que realmente se reciban y se presenten todos los días disponibles, sin duplicados ni días vacíos.
- Añadir información meteorológica útil: temperatura, sensación térmica, máximas/mínimas, probabilidad y acumulación de lluvia, viento/ráfagas, humedad, presión, UV y otros datos disponibles con fuente, unidad, periodo y hora de actualización.
- Separar claramente observación medida, condición informada por proveedor, pronóstico, probabilidad y alerta oficial. “Sin datos” no equivale a cero, seco o normal.
- Revisar índice de riesgo 0–100, periodos, datos vencidos, estaciones cercanas, pesos, doble conteo y categorías comunitarias. No elevar riesgo con reportes no meteorológicos.

### Alertas, sonidos e iconos
- Rediseñar los sonidos previos a la voz: audios originales, modernos, claros y relacionados con cada fenómeno meteorológico. Evitar tonos básicos, repetitivos o confusos; respetar volumen, prioridad, canales, preferencias y una sola reproducción por evento.
- Mejorar los iconos monocromáticos de notificación/barra de estado para que sean reconocibles a tamaño pequeño y representen el fenómeno correcto. Revisar siluetas, contraste y legibilidad en Android moderno y antiguo. No usar ilustraciones ambiguas que parezcan un árbol o un ave.
- Verificar iconos en notificación y barra superior del sistema, sin confundirlos con iconos de Wi-Fi, señal o batería que controla Android.

### Adaptación Android TV
- Resolver navegación y foco de «Omitir introducción», mapa, capas, reportes, reseñas, adjuntos, aportes, tarjeta de alertas, «Mover abajo» y botón X.
- Verificar DPAD arriba/abajo/izquierda/derecha, OK/Enter y Back en TV real y TV Box; no basta un emulador móvil.

### Amaru: referencia funcional clean-room
- Conservar el benchmark `docs/replica/recon-amaruapp.md`; adaptar patrones de mapa, capas, selección de punto, ficha, zonas seguidas, reportes, gravedad, privacidad, confirmaciones, denuncias y explicación del índice.
- No copiar código, marca, textos, iconos, recursos, fórmula privada ni endpoints privados de Amaru.
- Mantener pendientes las rutas con evaluación de riesgo por segmento, ríos/terreno, mareas/oleaje donde aplique, confianza de reportes y nuevas fuentes oficiales hasta verificar cobertura, licencia, frescura y costo.
- No añadir Gemini API ni IA pagada como dependencia. No integrar pagos ni nuevos permisos sin evaluación y autorización.

## 8. Arquitectura y compatibilidad

- Aplicación Android nativa Kotlin/Java, Views + Jetpack Compose, basada en Breezy Weather; no Flutter.
- Package común: `com.clicktvdigital.alertaec`.
- Mantener un solo producto con recursos/calificadores y detección de TV; validar arm64-v8a y armeabi-v7a.
- Android SDK, Gradle y compilación en nube/GitHub Actions. Termux ligero: Fish, Git, Graphify, JCodeMunch, Python ligero, Termux:API/portapapeles y ADB.
- Dispositivos ADB documentados: Android TV `192.168.100.11:5555`; Samsung `192.168.100.166:5555`. Seleccionar siempre serial explícito.
- Graphify y JCodeMunch ya forman parte del proyecto; no reinstalarlos ni reconstruir desde cero. Claude y Codex podrán retomar el mismo repositorio leyendo primero esta continuidad y la bitácora.

## 9. Condiciones para promover a Release

No promover hasta que:
1. Nueve perfiles y skills aplicables hayan generado informes con evidencia; ausencias y límites registrados.
2. Graphify/JCodeMunch estén consultados o sus fallos estén registrados, sin ocultarlos.
3. CI y Android Release Automator estén SUCCESS en el mismo HEAD candidato.
4. Compilación Release firmada, package, versionName, versionCode, certificado y SHA-256 sean correctos.
5. Cuatro perfiles APK estén disponibles y verificados.
6. OTA/manifest/version.json y páginas de descarga correspondan al candidato 0.1.38 (140).
7. Bloques horarios/diarios, 15+ días, iconos, sonidos y paridad funcional tengan pruebas reproducibles.
8. Android TV y Samsung tengan pruebas físicas registradas. Si falta hardware/acción, marcar BLOCKED, no PASS.
9. No queden fallos P0 abiertos ni fallos P1 del alcance de esta versión.
10. Changelog, notas de release, plan maestro y continuidad estén actualizados con fecha, hora, commit, run IDs, hashes y siguiente paso.

## 10. Siguiente acción exacta

1. Dejar terminar los runs `50164284355` y `50164284388`; revisar logs, artefactos e informes de los nueve perfiles.
2. Revisar el PR #12 y promover su base a `testing` para integrar ahí las 52 commits; no fusionar a `alerta-ec` todavía.
3. Ejecutar el inventario comparativo de las 22 ramas originales y PR; conservar solo `testing` y `alerta-ec` cuando cada cambio único esté integrado y respaldado.
4. Implementar las correcciones P0/P1 de meteorología, bloques de pronóstico, TV y sonidos/iconos; mantener una sola app.
5. Ejecutar CI/Automator y pruebas físicas. Después fijar 0.1.38 (140), construir los cuatro APK y validar OTA.
6. Promover `testing` a `alerta-ec`, publicar Release/OTA y documentar hashes y resultados. No repetir la instalación 0.1.37 (139).

**Regla final:** toda sesión debe continuar desde el último commit, run y pendiente registrado aquí. Nunca reiniciar diagnóstico, duplicar ramas, reconstruir herramientas instaladas ni afirmar que algo está hecho sin evidencia.


---

## 11. Actualización de ejecución y decisión — 2026-12-17 16:58 (Ecuador)

### Resultado final de CI del HEAD del PR #12

HEAD evaluado: `d21ba504dc9fe201acea723ed466c2b9e16ecb91`.

- Android Release Automator run `50164284355`: **SUCCESS**.
- Verificación continua run `50164284388`: **SUCCESS**.
- Nueve perfiles de auditoría determinista: paso del workflow SUCCESS.
- Pruebas unitarias JVM: SUCCESS.
- Compilación Kotlin Release: SUCCESS.
- APK Debug de prueba: SUCCESS.
- APK Release firmado: SUCCESS.
- Verificación de package/certificado: SUCCESS.
- Smoke test en emulador cloud, screenshot y jerarquía UIAutomator: SUCCESS.
- Artefactos Actions disponibles al momento de consulta:
  - APK Release firmado, artifact ID `17168802877`, SHA-256 del ZIP `0d662abde59010f0dc363d003fb962df9c99dc6c6b9dabc85425fee72159ac73`.
  - Evidencia Android Automator, artifact ID `17168397654`, SHA-256 del ZIP `82c1b59c874ad5320d96fccb1c70c981443dc6d41be50ef9dc89c82730e686ed`.
  - APK Debug, artifact ID `17168855748`, SHA-256 del ZIP `e8b551a977b8fb9c2e451badb1d8c90f93e18c46f3ea199a61c689b2a98b765a`.
  - Informe de auditoría, artifact ID `17168925527`, SHA-256 del ZIP `db51e4758eba5a810b1da199b4f837bb0324d8ecd88f54d1057b40eb0622c7e5`.
- El log de Automator muestra `versionCode=139`, `minSdk=24`, `targetSdk=37`. El APK es aún versión instalada 0.1.37 (139), no la OTA candidata 0.1.38 (140).
- La prueba cloud reportó dos intentos ADB fallidos durante el arranque del emulador, pero el flujo se recuperó y el smoke final terminó PASS. No ocultar este detalle en diagnósticos futuros.
- Certificado esperado configurado en el workflow: SHA-256 `06badd26afa4dfe2653209d6d4e9431ef4cffbd535c9d55297aa24f8df7a125e`; el paso de verificación terminó SUCCESS.

### Reorganización de PR y ramas

- Se creó `testing` desde `alerta-ec`; commit inicial de continuidad `73d5a23344145a294c6f0471e80f930733ae6c24`.
- PR #12 fue retargeteado de `alerta-ec` a `testing`; permanece OPEN y DRAFT.
- Título actualizado: “Integrar mejoras ALERTA EC y preparar OTA 0.1.38 (140)”.
- El PR contiene 52 commits y 31 archivos modificados, con base de integración `testing`.
- Inventario actual observado: 23 ramas (incluida `testing`). Todavía no se ha limpiado ninguna rama histórica.
- Comparación `testing` → head del PR: 52 commits adelante y 1 commit detrás, porque `testing` contiene este documento de continuidad. No fusionar ni borrar ramas hasta resolver esa divergencia con una integración controlada.
- PR #12 sigue siendo mergeable en la consulta previa al último cambio de descripción; verificar estado de mergeabilidad y checks actuales antes de cualquier merge.
- No fusionar todavía PR #12: aunque CI del head pasó, la versión del APK es 139 y faltan implementar/validar requisitos de la OTA 140.

### Decisión actual

**Se puede continuar con integración y correcciones en `testing`; no se puede publicar ni instalar OTA 0.1.38 todavía.**

Próximo paso:
1. Integrar el contenido del PR #12 a `testing` mediante una operación controlada que conserve el commit de continuidad y vuelva a ejecutar CI sobre el HEAD resultante.
2. Analizar los 31 archivos y el inventario de ramas para detectar mejoras que siguen aisladas (sonidos, iconos, TV, pronóstico diario, OTA), evitando duplicados o regresiones.
3. Implementar los cambios P0/P1 solicitados con pruebas antes/después y actualizar Graphify/JCodeMunch.
4. Cambiar a 0.1.38/140 al cerrar alcance, luego construir y validar los cuatro APK.
5. Probar físicamente los dispositivos autorizados. No afirmar que el emulador representa la experiencia del Samsung, TV o TV Box.

**Nota de continuidad:** el retarget del PR no integra sus cambios automáticamente. La rama `testing` aún no contiene los 52 commits del PR #12.


## Revisión de lanzamiento OTA — 2026-12-17 18:55 (America/Guayaquil)

### Decisión

**NO PUBLICAR todavía OTA 0.1.38 / versionCode 140.** La revisión directa de GitHub contradice la suposición de que alerta-ec ya contiene el candidato 140 listo:

- testing HEAD observado: `bfe05207ae779b971248900e7ea1af46bee27241`.
- alerta-ec HEAD observado: `304406f6942bdd7725942eb72109576f7ea0120e`.
- Compare GitHub: testing está 81 commits por delante y 0 detrás de alerta-ec, con 45 archivos distintos.
- app/build.gradle.kts en AMBAS ramas declara `versionName = 0.1.37` y `versionCode = 139`. El workflow .github/workflows/android-automator.yml también fija EXPECTED_VERSION 0.1.37 y EXPECTED_VERSION_CODE 139. No hay candidato 140 configurado.
- Las Releases publicadas más recientes consultadas son v0.1.31; no hay Release 0.1.38 publicada.
- En testing, CI run `50186769293` y Android Release Automator run `50186769358` están IN_PROGRESS para el SHA `bfe05207...`; todavía no tienen resultado final ni artefactos de APK verificados.
- En alerta-ec, CI run `50163532768`, Automator run `50163532661` y Graphify/JCode run `50163532733` terminaron SUCCESS para el SHA `304406f...`, pero ese código estable no es el candidato de testing y sigue en versión 139.

### Alcance funcional todavía pendiente según documentación del propio repositorio

La continuidad del proyecto identifica como trabajo pendiente antes de 0.1.38: corregir y verificar bloques horarios/diarios y 15 días, enriquecer datos meteorológicos con fuentes/periodos claros, rediseñar sonidos e iconos de notificación, terminar la paridad móvil/Android TV/TV Box, y validar D-pad/foco en hardware real. La investigación Amaru también deja pendientes la auditoría del índice, terreno/ríos/mareas cuando existan fuentes verificadas, confianza de reportes y rutas; no afirmar esas funciones implementadas sin pruebas.

### Puertas obligatorias antes de publicar

1. Terminar la integración de mejoras útiles en testing; resolver las ocho ramas remotas que aún existen y documentar por qué se integran o descartan. No borrarlas hasta demostrar que no contienen cambios útiles.
2. Implementar los requisitos P0/P1 acordados y actualizar changelog, notas de novedades, manifiesto OTA y documentación de continuidad.
3. Cambiar coherentemente Gradle y todos los validadores/automatizadores a `0.1.38 / 140`; verificar que el code 140 no se haya usado antes.
4. Obtener CI y Android Release Automator SUCCESS en el mismo SHA candidato, con cuatro APK firmados (ARM64 teléfono, ARMv7 teléfono antiguo, Android TV y TV Box), package correcto, certificado SHA-256 esperado y hashes registrados.
5. Comprobar manifiesto OTA, landing de descargas y assets para que apunten exactamente a los APK del mismo SHA y versión.
6. Probar instalación/actualización y funciones esenciales en Samsung, Android TV y TV Box reales por ADB; el emulador no sustituye hardware de TV.
7. Promover el SHA aprobado de testing a alerta-ec y crear/publicar el tag/Release solo después de superar todas las puertas.

### Corrección de estado previo

La afirmación anterior de que alerta-ec ya estaba preparada para recibir la OTA fue prematura. La rama estable es la destino de publicación, pero al momento de esta revisión conserva 0.1.37/code 139 y no contiene los 81 commits posteriores de testing. No promover ni publicar todavía.

## Primera mejora funcional — iconografía de notificaciones — 2026-12-17

- Se identificó una causa concreta del icono poco reconocible en la barra de estado: `AlertaEcNotificationAppearance.icon()` devolvía el mismo recurso de marca para todos los fenómenos, aunque ya existían vectores monocromáticos específicos.
- Cambio preparado en `testing`: asignar iconos de lluvia, tormenta/ciclón, viento, inundación, deslizamiento, sismo, volcán, incendio y tsunami; mantener un icono meteorológico genérico para nieve, niebla y temperaturas extremas; usar la marca solo para eventos genéricos.
- Se actualizó la prueba unitaria para verificar la correspondencia de los 17 fenómenos y que no falte ninguno.
- Alcance deliberadamente acotado: no se cambian sonidos, canales, vibración, severidad, permisos ni reglas de notificación.
- Estado: cambio enviado a validación cloud en el commit que registra esta entrada. No declarar aprobado hasta CI Kotlin/JVM y Android Automator; después revisar visualmente en Samsung y TV. No se ejecutó compilación en Termux.

## Lección aprendida para futuras pruebas Kotlin — 2026-12-17

**No repetir el error de compatibilidad entre JUnit 4 y JUnit 6/Jupiter.**

- La configuración actual de `app` usa el bundle `libs.bundles.test`, cuyo alias `junit` apunta a `org.junit.jupiter:junit-jupiter` (JUnit 6.1.3). No asumir que el proyecto usa JUnit 4.
- No importar `org.junit.Assert.*` ni `org.junit.Assert.assertEquals` en pruebas Kotlin de este proyecto: esa API no está disponible con la dependencia configurada y provoca errores como `Unresolved reference 'Assert'` / `Unresolved reference 'assertEquals'`.
- Usar las API de Jupiter: `org.junit.jupiter.api.Assertions.assertEquals` (o las aserciones de Kotest que ya estén incluidas), junto con `org.junit.jupiter.api.Test`.
- Antes de crear o modificar pruebas, revisar `gradle/libs.versions.toml` y `app/build.gradle.kts` para confirmar el framework y sus versiones. Seguir el estilo de las pruebas existentes.
- La incidencia se corrigió en `testing`, commit `0596c5533ae691ee04ae093aa103ca94dae225a1`, en `OpenMeteoDailyForecastIndicesTest.kt`. La corrección solo se considera validada cuando CI y Android Release Automator terminen correctamente en ese mismo SHA.
- Mantener la política del proyecto: las compilaciones y pruebas se ejecutan en GitHub Actions/nube, no dentro de Termux ni en el almacenamiento del teléfono. No pedir al usuario que compile localmente para comprobar este tipo de error.
- No declarar una versión OTA aprobada por el simple hecho de corregir el test. Esperar los resultados completos, comprobar que correspondan al mismo SHA y realizar después las pruebas físicas requeridas en Samsung, Android TV y TV Box.


- Importación de la anotación: usar `org.junit.jupiter.api.Test`; `org.junit.Test` también es incompatible con el bundle JUnit Jupiter configurado. La primera corrección solo cambió `Assertions.assertEquals` y dejó este segundo import incorrecto; CI lo detectó. Se corrigió en `aa5010ef928890c945fccde56ba6de9c8df4aa98`. En futuras pruebas comprobar ambos imports (`Test` y `Assertions`) en conjunto antes de enviar.

**Lista preventiva antes de enviar nuevas pruebas:** verificar imports JUnit Jupiter, ejecutar CI en nube, revisar logs completos si falla y documentar la causa raíz y la solución en esta bitácora.

## Segunda revisión de fallos y coherencia de OTA — 2026-12-17/18

Se inspeccionaron los logs reales de GitHub Actions para los runs `50196141723` (Android Release Automator) y `50196141542` (Verificación continua). Ambos fallaron en `:app:compileBasicDebugUnitTestKotlin` por un import de prueba no resuelto.

Causa raíz completa:
- El proyecto usa JUnit Jupiter 6.1.3 (`org.junit.jupiter:junit-jupiter`) mediante `libs.bundles.test`.
- La prueba `OpenMeteoDailyForecastIndicesTest.kt` tenía dos imports incompatibles/incompletos: `org.junit.Assert.assertEquals` y `org.junit.Test`.
- Primero se cambió la aserción a `org.junit.jupiter.api.Assertions.assertEquals`, pero se dejó `org.junit.Test`; el siguiente CI detectó `Unresolved reference 'Test'`. La corrección final cambió también a `org.junit.jupiter.api.Test`.
- No basta con corregir una importación: revisar en pareja `Test` y `Assertions`, así como las dependencias reales del módulo.

Segundo fallo de configuración detectado en la misma revisión:
- `app/build.gradle.kts` ya define `versionName = "0.1.38"` y `versionCode = 140`.
- `.github/workflows/android-automator.yml` todavía esperaba `EXPECTED_VERSION = "0.1.37"` y `EXPECTED_VERSION_CODE = "139"`. Esto habría rechazado un APK correctamente compilado para 140 en la validación de metadatos.
- Se alinearon ambas expectativas del Automator a `0.1.38 / 140`.

Commits correctivos:
- `aa5010ef928890c945fccde56ba6de9c8df4aa98`: import de `org.junit.jupiter.api.Test`.
- `8f5318af32d07843c10f6d61c4cd8155d8f8d1df`: expectativas del Android Release Automator alineadas a versión 0.1.38/código 140.

Validación posterior:
- Runs `50204123171` (Verificación continua) y `50204123148` (Android Release Automator) fueron creados para el SHA `8f5318af32d07843c10f6d61c4cd8155d8f8d1df`; al momento de esta nota estaban pendientes/en cola. No afirmar PASS hasta consultar su conclusión y jobs.

Regla obligatoria antes de OTA: verificar que Gradle, Automator, scripts/validadores, manifiesto OTA, nombres/artefactos y notas de versión coincidan exactamente en `versionName` y `versionCode`. Un build verde no sustituye esta comprobación ni las pruebas físicas en Samsung, Android TV y TV Box. Toda compilación continúa en GitHub Actions/nube; no compilar en Termux ni llenar el almacenamiento del teléfono.


## Estado de continuidad actualizado — 2026-12-18 09:13 (America/Guayaquil)

### Evidencia remota verificada
- Rama de pruebas: `testing`, HEAD `90c2f28a1f3b3ce1d04a31c2ab32f31d3e8d133a`.
- Candidato Gradle: `versionName=0.1.38`, `versionCode=140`.
- PR #12 está **fusionado en testing**. Las notas históricas que lo describían como abierto o sin integrar quedan superadas por este registro.
- Verificación continua: run `50226884853`, SUCCESS, SHA `90c2f28a1f3b3ce1d04a31c2ab32f31d3e8d133a`.
- Android Release Automator: run `50226884862`, SUCCESS, mismo SHA. Job de build y pruebas ADB/UIAutomator finalizado correctamente.
- Artefacto firmado universal generado: `alerta-ec-signed-apk-50226884862` (82.9 MB). Es un artefacto de Actions, no una Release publicada ni prueba de despliegue OTA.
- La rama `alerta-ec` todavía está 99 commits detrás de `testing`; no se ha promovido este candidato.
- La Release más reciente consultada sigue siendo `v0.1.31`. No existe Release `v0.1.38` publicada.

### Puertas de lanzamiento que siguen abiertas
1. Ejecutar en la rama de publicación `alerta-ec` el workflow manual `.github/workflows/alerta-ec-release-test.yml`; debe verificar APK universal, splits ABI, certificado, package, versionName/versionCode, pruebas JVM y lint. Este workflow no se ejecutó en los runs citados.
2. Revisar el resultado y hashes de los dos splits Release ARM64 y ARMv7. Los cuatro perfiles de descarga se construyen desde esos dos ABI: ARM64 para teléfono moderno y ARMv7 para teléfono antiguo/Android TV/TV Box. Confirmar que el APK ARMv7 se comporta correctamente en las tres clases de dispositivo; no confundir cuatro nombres de descarga con cuatro binarios distintos.
3. Ejecutar el workflow `alerta-ec-descargas.yml` solo después de aprobar la Release; comprobar `site/version.json`, hashes, URLs y las cuatro páginas en GitHub Pages.
4. Hacer prueba de actualización conservando datos en Samsung, Android TV y TV Box. La prueba ADB/UIAutomator de CI no sustituye las pruebas físicas.
5. Solo después de las puertas anteriores crear/publicar `v0.1.38` y permitir OTA.

### Regla operativa
No compilar en Termux ni en el almacenamiento del Samsung. GitHub Actions/cloud realiza Gradle, SDK, compilaciones y pruebas automatizadas. Termux/Fish se limita a Git, Graphify, JCodeMunch, validación ligera, ADB, logs y portapapeles. No instalar el candidato 140 hasta cerrar las cinco puertas anteriores.

**Decisión a las 09:13 del 2026-12-18:** se puede continuar con validación de publicación; todavía NO está autorizada la instalación OTA. No repetir diagnóstico de versión instalada: el usuario confirmó 0.1.37 / code 139 en Samsung y Android TV.
